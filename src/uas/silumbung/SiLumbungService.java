package uas.silumbung;
import java.time.LocalDate;
import java.nio.file.*;
import java.io.IOException;
import java.util.Arrays;
/** Single-threaded in-memory reference engine. All UI writes go through action(). */
public class SiLumbungService {
    record Donor(String id,String name,String type,boolean active) {public String toString(){return id+" | "+name+" | "+type+" | "+(active?"Aktif":"Nonaktif");}}
    record Volunteer(String id,String name) {public String toString(){return id+" | "+name;}}
    record Recipient(String id,String name,String location) {}
    static final class Request {
        final String id,recipient,product,location; final int qty; final LocalDate date; String status="WAITING";
        Request(String id,String recipient,String product,int qty,String location,LocalDate date){this.id=id;this.recipient=recipient;this.product=product;this.qty=qty;this.location=location;this.date=date;}
        public String toString(){return id+" | "+recipient+" | "+product+" | "+qty+" | "+location+" | "+status;}
    }
    record Allocation(String batchId,int qty) {}
    record CashEntry(String id,LocalDate date,String type,String donor,long amount,String reference) {public String toString(){return id+" | "+date+" | "+type+" | "+(donor.isEmpty()?"-":donor)+" | "+(type.equals("PURCHASE")?"-":"+")+"Rp"+amount+" | "+reference;}}
    record Purchase(String id,String supplier,String receipt,String batchId,String sku,int qty,long price,LocalDate date) {}
    static final class Distribution {
        final String id,requestId,volunteerId,route; final long minutes;final LocalDate date;final Allocation[] allocations;boolean reversed;
        Distribution(String id,Request r,Volunteer v,WeightedGraph.Route route,LocalDate date,Allocation[] a){this.id=id;requestId=r.id;volunteerId=v.id;this.route=route.path();minutes=route.minutes();this.date=date;allocations=a.clone();}
        public String toString(){return id+" | "+requestId+" | "+volunteerId+" | "+route+" | "+minutes+" menit | "+date+" | "+Arrays.toString(allocations)+" | "+(reversed?"REVERSED":"ACTIVE");}
    }
    record Action(Request request,FoodBatch[] batches,int[] before,int[] take,int count,CircularLinkedList.Node<Volunteer> turn,Distribution distribution) {public String toString(){return distribution.toString();}}
    static final String[] SKUS={"BERAS_1KG","MI_KERING","SUSU_UHT","BISKUIT"};
    static final int LIMIT=500;
    final SinglyLinkedList<FoodBatch> stock=new SinglyLinkedList<>(), archived=new SinglyLinkedList<>();
    final BinarySearchTree<Donor> donors=new BinarySearchTree<>();
    final CircularLinkedList<Volunteer> volunteers=new CircularLinkedList<>();
    final CustomQueue<Request> requests=new CustomQueue<>(100);
    final CustomStack<Action> undo=new CustomStack<>(100);
    final WeightedGraph graph=new WeightedGraph(new String[]{"G","A","B","C","D","E","F","H","I","J"});
    final SinglyLinkedList<Recipient> recipients=new SinglyLinkedList<>();
    final SinglyLinkedList<Request> registry=new SinglyLinkedList<>();
    final SinglyLinkedList<CashEntry> cash=new SinglyLinkedList<>();
    final SinglyLinkedList<Purchase> purchases=new SinglyLinkedList<>();
    final SinglyLinkedList<Distribution> history=new SinglyLinkedList<>();
    final SinglyLinkedList<String> events=new SinglyLinkedList<>(), donorIds=new SinglyLinkedList<>(), volunteerIds=new SinglyLinkedList<>();
    LocalDate date=LocalDate.parse("2026-12-15"); long balance; int sequence,txSeq; boolean loading;
    static void require(boolean b,String msg){if(!b)throw new IllegalArgumentException(msg);}
    static String[] fields(String line,int n){var a=line.split(",",-1);require(a.length==n,"Jumlah kolom harus "+n);for(int i=0;i<a.length;i++){a[i]=a[i].trim();require(!a[i].isEmpty(),"Kolom kosong");require(a[i].length()<=160&&!a[i].chars().anyMatch(Character::isISOControl),"Kolom terlalu panjang atau memuat karakter kontrol");}return a;}
    static String id(String s){require(s.matches("[A-Z][A-Z0-9_-]{0,39}"),"ID harus huruf kapital/angka/_/-");return s;}
    static int positive(String s){int v=Integer.parseInt(s);require(v>0,"Jumlah harus positif");return v;}
    static long money(String s){long v=Long.parseLong(s);require(v>0,"Nominal harus positif");return v;}
    static String sku(String s){require(Arrays.asList(SKUS).contains(s),"SKU tidak dikenal");return s;}
    static String[] rows(Path p,String f,String header)throws IOException{var a=Files.readAllLines(p.resolve(f));require(!a.isEmpty()&&a.get(0).equals(header),"Header salah: "+f);return a.subList(1,a.size()).toArray(String[]::new);}
    static SiLumbungService load(Path path)throws IOException{
        var s=new SiLumbungService();s.loading=true;
        for(String l:rows(path,"donors.csv","id,name"))s.registerDonor(l+",ORG");
        for(String l:rows(path,"donations.csv","id,donor,product,qty,received,expiry,status,seq")){var a=fields(l,8);require(Integer.parseInt(a[7])==s.sequence+1,"Urutan seed salah");s.receiveFood(String.join(",",Arrays.copyOf(a,7)),false);}
        for(String l:rows(path,"volunteers.csv","id,name"))s.addVolunteer(l);
        for(String l:rows(path,"routes.csv","from,to,minutes")){var a=fields(l,3);s.graph.addEdge(a[0],a[1],Integer.parseInt(a[2]));}
        for(String l:rows(path,"recipients.csv","id,name,location"))s.registerRecipient(l);
        for(String l:rows(path,"requests.csv","id,recipient,product,qty"))s.addRequest(l);
        s.loading=false;return s;
    }
    void changed(String event){events.insertLast(date+" | "+event);undo.clear();}
    Donor donor(String id){var d=donors.search(id);require(d!=null&&d.active,"Donatur tidak ditemukan/nonaktif");return d;}
    void registerDonor(String line){var a=fields(line,3);id(a[0]);require(a[2].equals("PERSON")||a[2].equals("ORG"),"Jenis PERSON/ORG");require(donorIds.size<LIMIT&&donorIds.search(a[0]::equals)==null,"ID donatur sudah dipakai/kapasitas");donors.insert(a[0],new Donor(a[0],a[1],a[2],true));donorIds.insertLast(a[0]);changed("Registrasi donor "+a[0]);}
    void deactivateDonor(String key){var d=donor(key);donors.replace(key,new Donor(key,d.name,d.type,false));changed("Nonaktif donor "+key);}
    void deleteDonor(String key){require(donors.search(key)!=null,"Donatur tidak ditemukan");require(stock.search(b->b.donor.equals(key))==null&&archived.search(b->b.donor.equals(key))==null&&cash.search(c->c.donor.equals(key))==null,"Donatur dirujuk riwayat; gunakan nonaktif");donors.delete(key);changed("Hapus donor "+key);}
    FoodBatch batch(String key){var b=stock.search(x->x.id.equals(key));require(b!=null,"Batch tidak ditemukan");return b;}
    void checkBatchId(String key){id(key);require(stock.size+archived.size<LIMIT&&stock.search(b->b.id.equals(key))==null&&archived.search(b->b.id.equals(key))==null,"ID batch sudah dipakai/kapasitas");}
    void receiveFood(String line,boolean first){var a=fields(line,7);checkBatchId(a[0]);donor(a[1]);var received=LocalDate.parse(a[4]);require(!received.isAfter(date),"Tanggal masuk di masa depan");var b=new FoodBatch(a[0],a[1],sku(a[2]),positive(a[3]),received,LocalDate.parse(a[5]),a[6],sequence+1,"DONATION","DP-"+a[0]);require(loading||!b.inspection.equals("PASS")||b.expiry.isAfter(date),"Batch kedaluwarsa tidak dapat diterima sebagai PASS");if(first)stock.insertFirst(b);else stock.insertLast(b);sequence++;changed("Pangan "+b);}
    void inspect(String line){var a=fields(line,2);var b=batch(a[0]);require(b.qty>0&&!b.inspection.equals("FAIL"),"Batch habis atau sudah ditolak");require(b.inspection.equals("PENDING")||a[1].equals("FAIL"),"PASS hanya untuk batch PENDING; batch PASS dapat dikarantina dengan FAIL");require(a[1].equals("PASS")||a[1].equals("FAIL"),"PASS/FAIL");require(!a[1].equals("PASS")||b.expiry.isAfter(date),"Batch kedaluwarsa tidak dapat dinyatakan PASS");b.inspection=a[1];changed("Inspeksi "+b.id+" "+a[1]);}
    void dispose(String line){var a=fields(line,3);var b=batch(a[0]);int q=positive(a[1]);require(q<=b.qty,"Jumlah melebihi sisa");b.qty-=q;b.disposed+=q;changed("Penyesuaian keluar "+b.id+" "+q+" alasan: "+a[2]);}
    void archiveBatch(String key){var b=batch(key);require(b.qty==0,"Habiskan atau sesuaikan seluruh stok sebelum arsip");stock.delete(x->x.id.equals(key));archived.insertLast(b);changed("Arsip batch "+key);}
    void receiveCash(String line){var a=fields(line,4);id(a[0]);donor(a[1]);long amount=money(a[2]);require(cash.search(c->c.id.equals(a[0])||c.reference.equals(a[3]))==null,"ID/bukti kas duplikat");long next=Math.addExact(balance,amount);cash.insertLast(new CashEntry(a[0],date,"DONATION",a[1],amount,a[3]));balance=next;changed("Donasi uang "+a[0]+" Rp"+amount);}
    void purchase(String line){purchase(line,"PASS");}
    void purchase(String line,String inspection){require(inspection.equals("PASS")||inspection.equals("PENDING"),"Status pengadaan salah");var a=fields(line,8);id(a[0]);checkBatchId(a[3]);String product=sku(a[4]);int qty=positive(a[5]);long price=money(a[6]),cost=Math.multiplyExact((long)qty,price);var expiry=LocalDate.parse(a[7]);require(expiry.isAfter(date),"Kedaluwarsa harus setelah hari ini");require(cost<=balance,"Dana kurang");require(purchases.search(p->p.id.equals(a[0]))==null&&cash.search(c->c.id.equals("OUT-"+a[0])||c.reference.equals(a[2]))==null,"ID/bukti duplikat");var b=new FoodBatch(a[3],"",product,qty,date,expiry,inspection,sequence+1,"PURCHASE",a[0]);var p=new Purchase(a[0],a[1],a[2],b.id,product,qty,price,date);var c=new CashEntry("OUT-"+p.id,date,"PURCHASE","",cost,p.receipt);stock.insertLast(b);sequence++;purchases.insertLast(p);cash.insertLast(c);balance-=cost;changed("Pengadaan "+p.id+" Rp"+cost+" (inspeksi "+inspection+")");}
    void registerRecipient(String line){var a=fields(line,3);id(a[0]);graph.index(a[2]);require(recipients.size<LIMIT&&recipients.search(r->r.id.equals(a[0]))==null,"ID penerima duplikat/kapasitas");recipients.insertLast(new Recipient(a[0],a[1],a[2]));changed("Penerima "+a[0]);}
    void addVolunteer(String line){var a=fields(line,2);id(a[0]);require(volunteerIds.size<LIMIT&&volunteerIds.search(a[0]::equals)==null,"ID relawan sudah dipakai/kapasitas");volunteers.insert(new Volunteer(a[0],a[1]));volunteerIds.insertLast(a[0]);changed("Relawan "+a[0]);}
    void addRequest(String line){var a=fields(line,4);id(a[0]);require(!requests.isFull(),"Antrean penuh");require(registry.size<LIMIT&&registry.search(r->r.id.equals(a[0]))==null,"ID permintaan sudah dipakai/kapasitas");var p=recipients.search(r->r.id.equals(a[1]));require(p!=null,"Penerima tidak ditemukan");var r=new Request(a[0],p.id,sku(a[2]),positive(a[3]),p.location,date);requests.enqueue(r);registry.insertLast(r);changed("Permintaan "+r.id);}
    void cancel(String reason,boolean all){require(!reason.isBlank()&&reason.length()<=160&&!reason.chars().anyMatch(Character::isISOControl),"Alasan wajib, maksimal 160 karakter tanpa kontrol");require(!requests.isEmpty(),"Antrean kosong");do{var r=requests.dequeue();r.status="CANCELLED";events.insertLast(date+" | Batal "+r.id+": "+reason);}while(all&&!requests.isEmpty());undo.clear();}
    String process(boolean commit){
        var r=requests.peek();require(r!=null,"Antrean kosong");if(commit)require(!undo.isFull(),"Stack penuh; undo atau tutup sesi");require(volunteers.current()!=null,"Relawan kosong");require(r.status.equals("WAITING"),"Status request salah");require(graph.reachable("G",r.location),"Tujuan tidak terjangkau");var route=graph.shortestPath("G",r.location);
        require(RecursiveOperations.total(stock.head,date,r.product)>=r.qty,"Stok layak tidak cukup");
        FoodBatch[] candidates=new FoodBatch[stock.size];int m=0;for(var n=stock.head;n!=null;n=n.next)if(n.data.eligible(date)&&n.data.product.equals(r.product))candidates[m++]=n.data;
        var heap=new FoodMinHeap(m);heap.buildHeap(candidates,m);var used=new FoodBatch[m];int[] before=new int[m],take=new int[m];Allocation[] alloc=new Allocation[m];int remain=r.qty,k=0;
        var b=new StringBuilder(r.id+" | "+volunteers.current()+" | "+route.path()+" ("+route.minutes()+" menit)\n");
        while(remain>0){var x=heap.extractMin();int t=Math.min(remain,x.qty);used[k]=x;before[k]=x.qty;take[k]=t;alloc[k]=new Allocation(x.id,t);k++;remain-=t;b.append(x.id).append(": ").append(t).append(" paket\n");}
        if(commit){int next=Math.incrementExact(txSeq);var tr=new Distribution("TR"+next,r,volunteers.current(),route,date,Arrays.copyOf(alloc,k));var a=new Action(r,used,before,take,k,volunteers.turn,tr);for(int i=0;i<k;i++)used[i].qty-=take[i];requests.dequeue();r.status="DISTRIBUTED";volunteers.next();history.insertLast(tr);undo.push(a);txSeq=next;events.insertLast(date+" | Distribusi "+tr.id);b.append("Commit "+tr.id);}
        return b.toString();
    }
    String undo(){var a=undo.peek();require(a!=null,"Stack kosong");require(!requests.isFull()&&!a.distribution.reversed&&a.request.status.equals("DISTRIBUTED"),"Undo tidak kompatibel");for(int i=0;i<a.count;i++)require(a.batches[i].qty==a.before[i]-a.take[i],"Stok berubah");for(int i=0;i<a.count;i++)a.batches[i].qty=a.before[i];requests.restoreFront(a.request);a.request.status="WAITING";volunteers.turn=a.turn;a.distribution.reversed=true;undo.pop();events.insertLast(date+" | Reversal "+a.distribution.id);return "Dipulihkan: "+a.request.id;}
    String stats(){var b=new StringBuilder("Tanggal: "+date+"\nSaldo simulasi: Rp"+balance+"\nBatch: "+stock.size+"\nArsip: "+archived.size+"\n");for(String s:SKUS)b.append(s).append(": ").append(RecursiveOperations.total(stock.head,date,s)).append(" paket layak\n");return b+"Batch layak <=3 hari: "+RecursiveOperations.expiring(stock.head,date,3)+"\nAntrean: "+requests.size+"\nRelawan: "+volunteers.current()+"\nStack: "+undo.size+"\nRiwayat distribusi: "+history.size;}
    String donorReport(String key){var d=donors.search(key);require(d!=null,"Donatur tidak ditemukan");var b=new StringBuilder(d+"\nDonasi pangan langsung:\n");for(var n=stock.head;n!=null;n=n.next)if(n.data.donor.equals(key))b.append(n.data.id+" "+n.data.product+" diterima "+n.data.receivedQty+"\n");for(var n=archived.head;n!=null;n=n.next)if(n.data.donor.equals(key))b.append(n.data.id+" "+n.data.product+" diterima "+n.data.receivedQty+" (arsip)\n");b.append("Donasi uang:\n");for(var n=cash.head;n!=null;n=n.next)if(n.data.donor.equals(key))b.append(n.data+"\n");return b.toString();}
    String inventory(){var b=new StringBuilder();for(var n=stock.head;n!=null;n=n.next)b.append(n.data).append(" | ").append(n.data.status(date)).append("\n");return b.toString();}
    String evaluate(){return PolicyEvaluation.demo(date);}
    String action(String cmd,String arg){return switch(cmd){
        case "Statistik"->stats();case "Inventaris"->inventory();case "Tambah depan","Tambah belakang"->{receiveFood(arg,cmd.equals("Tambah depan"));yield "Batch tercatat";}case "Cari batch"->batch(arg).toString()+" | "+batch(arg).status(date);case "Arsip batch"->{archiveBatch(arg);yield "Batch dipindah ke arsip; ID dan riwayat tetap";}case "Arsip inventaris"->archived.displayAll();case "Inspeksi batch"->{inspect(arg);yield "Inspeksi tercatat";}case "Penyesuaian stok"->{dispose(arg);yield "Penyesuaian tercatat";}
        case "Donatur inorder"->donors.traversal("in");case "Donatur preorder"->donors.traversal("pre");case "Donatur postorder"->donors.traversal("post");case "Donatur min/max"->donors.min()+"\n"+donors.max();case "Cari donatur"->donorReport(arg);case "Tambah donatur"->{registerDonor(arg);yield "Donatur tercatat";}case "Nonaktif donatur"->{deactivateDonor(arg);yield "Donatur nonaktif";}case "Hapus donatur"->{deleteDonor(arg);yield "Donatur dihapus";}
        case "Donasi uang"->{receiveCash(arg);yield "Donasi uang tercatat; saldo Rp"+balance;}case "Pengadaan PENDING"->{purchase(arg,"PENDING");yield "Pengadaan menunggu inspeksi; saldo Rp"+balance;}case "Pengadaan PASS"->{purchase(arg);yield "Pengadaan tercatat; saldo Rp"+balance;}case "Buku kas"->"Saldo Rp"+balance+"\n"+cash.displayAll();case "Riwayat pengadaan"->purchases.displayAll();
        case "Relawan"->volunteers.displayAll();case "Tambah relawan"->{addVolunteer(arg);yield "Relawan tercatat";}case "Hapus relawan"->{require(volunteers.delete(v->v.id.equals(arg)),"Relawan tidak ditemukan");changed("Hapus relawan "+arg);yield "Relawan dihapus";}
        case "Penerima"->recipients.displayAll();case "Tambah penerima"->{registerRecipient(arg);yield "Penerima tercatat";}case "Antrean"->requests.print();case "Tambah permintaan"->{addRequest(arg);yield "Permintaan masuk";}case "Batal permintaan depan","Clear antrean"->{cancel(arg,cmd.equals("Clear antrean"));yield "Pembatalan tercatat";}
        case "Preview FEFO"->process(false);case "Distribusi"->process(true);case "Undo"->undo();case "Riwayat undo"->undo.print();case "Peek undo"->String.valueOf(undo.peek());case "Clear undo"->{changed("Tutup sesi undo");yield "Sesi ditutup; riwayat tetap";}case "Riwayat distribusi"->history.displayAll();case "Riwayat permintaan"->registry.displayAll();case "Audit aktivitas"->events.displayAll();case "Status kapasitas"->"Queue empty="+requests.isEmpty()+", full="+requests.isFull()+"; stack empty="+undo.isEmpty()+", full="+undo.isFull();
        case "Graf"->graph.display();case "Rute"->{var route=graph.shortestPath("G",arg);yield route==null?"Tujuan tidak terjangkau":route.path()+" | "+route.minutes()+" menit";}case "BFS"->"Terjangkau: "+graph.reachable("G",arg);case "Tutup jalan","Buka jalan"->{var a=fields(arg,2);graph.setActive(a[0],a[1],cmd.equals("Buka jalan"));changed(cmd+" "+arg);yield "Status jalan berubah";}case "Tanggal"->{var d=LocalDate.parse(arg);require(d.isAfter(date)&&d.getYear()<=2100,"Tanggal harus maju, maksimal tahun 2100");date=d;changed("Tanggal maju");yield stats();}case "Evaluasi"->evaluate();default->throw new IllegalArgumentException("Menu tidak dikenal");};}
}
