package uas.silumbung;
import java.nio.file.Path;
import java.util.Scanner;
import javax.swing.*;
import java.awt.*;
public class Main{
    static final String[] MENU={"Statistik","Inventaris","Tambah depan","Tambah belakang","Cari batch","Inspeksi batch","Penyesuaian stok","Donatur inorder","Donatur preorder","Donatur postorder","Donatur min/max","Cari donatur","Tambah donatur","Nonaktif donatur","Hapus donatur","Donasi uang","Pengadaan PASS","Buku kas","Riwayat pengadaan","Penerima","Tambah penerima","Relawan","Tambah relawan","Hapus relawan","Antrean","Tambah permintaan","Batal permintaan depan","Clear antrean","Preview FEFO","Distribusi","Undo","Riwayat undo","Peek undo","Clear undo","Riwayat distribusi","Riwayat permintaan","Audit aktivitas","Status kapasitas","Graf","Rute","BFS","Tutup jalan","Buka jalan","Tanggal","Evaluasi","Arsip batch","Arsip inventaris","Pengadaan PENDING"};
    static String prompt(String c){return switch(c){
        case "Tambah depan","Tambah belakang"->"batch_id,donor_id,SKU,jumlah,YYYY-MM-DD masuk,YYYY-MM-DD exp,PASS/FAIL/PENDING";
        case "Inspeksi batch"->"batch_id,PASS/FAIL";case "Penyesuaian stok"->"batch_id,jumlah,alasan";
        case "Tambah permintaan"->"request_id,recipient_id,SKU,jumlah";
        case "Tambah donatur"->"id,nama,PERSON/ORG";case "Tambah relawan"->"id,nama";case "Tambah penerima"->"id,nama,lokasi";
        case "Donasi uang"->"id,donor_id,rupiah,bukti";case "Pengadaan PASS","Pengadaan PENDING"->"id,pemasok,bukti,batch_id,SKU,jumlah,harga_satuan,YYYY-MM-DD exp";
        case "Arsip batch","Cari batch","Cari donatur","Nonaktif donatur","Hapus donatur","Hapus relawan"->"ID";
        case "Batal permintaan depan","Clear antrean"->"Alasan pembatalan";
        case "Rute","BFS"->"Simpul tujuan";case "Tutup jalan","Buka jalan"->"asal,tujuan";case "Tanggal"->"YYYY-MM-DD";default->"";};}
    static boolean resets(String c){return c.startsWith("Tambah")||c.startsWith("Hapus")||c.startsWith("Clear")||c.equals("Tanggal")||c.endsWith("jalan")||c.equals("Batal permintaan depan")||c.equals("Donasi uang")||c.startsWith("Pengadaan")||c.equals("Arsip batch")||c.equals("Inspeksi batch")||c.equals("Penyesuaian stok")||c.equals("Nonaktif donatur");}
    static boolean destructive(String c){return c.startsWith("Hapus")||c.startsWith("Clear")||c.equals("Arsip batch")||c.equals("Penyesuaian stok")||c.equals("Batal permintaan depan")||c.equals("Undo")||c.equals("Tanggal")||c.equals("Nonaktif donatur");}
    static boolean mutates(String c){return resets(c)||c.equals("Distribusi")||c.equals("Undo");}
    public static void main(String[] args)throws Exception{
        SiLumbungService s;
        try{s=SiLumbungService.load(Path.of("data"));}catch(Exception ex){System.err.println("Gagal memuat data: "+ex.getMessage()+". Jalankan dari folder project yang berisi data/.");return;}
        if(args.length>0&&args[0].equals("--gui")){
            SwingUtilities.invokeLater(()->new SwingUI(s).show());
            return;
        }
        try(var sc=new Scanner(System.in)){
            while(true){
                System.out.println("\nSiLumbung | "+s.date);
                for(int i=0;i<MENU.length;i++)System.out.printf("%2d. %s%n",i+1,MENU[i]);
                System.out.print("0. Keluar > ");
                if(!sc.hasNextLine())break;
                try{
                    int i=Integer.parseInt(sc.nextLine().trim());
                    if(i==0){System.out.println("Perubahan sesi tidak disimpan.");break;}
                    if(i<1||i>MENU.length)throw new IllegalArgumentException("Nomor menu tidak valid");
                    String c=MENU[i-1],a="";
                    if(!prompt(c).isEmpty()){
                        System.out.println(prompt(c));
                        if(!sc.hasNextLine())break; a=sc.nextLine();
                    }
                    if(resets(c)&&!s.undo.isEmpty()){
                        System.out.print("Aksi menutup sesi undo. Lanjut? (y/n) ");
                        if(!sc.hasNextLine())break; if(!sc.nextLine().trim().equalsIgnoreCase("y"))continue;
                    }
                    if(c.equals("Pengadaan PASS")){System.out.print("Konfirmasi pangan diterima dan lulus inspeksi? (y/n) ");if(!sc.hasNextLine())break; if(!sc.nextLine().trim().equalsIgnoreCase("y"))continue;}
                    System.out.println(s.action(c,a.trim()));
                }
                catch(RuntimeException ex){
                    System.out.println("Gagal: "+ex.getMessage());
                }
            }
        }
    }
}
