package uas.silumbung;
import java.time.LocalDate;
public class FoodBatch {
    final String id, donor, product, sourceType, sourceId;
    final int receivedQty, seq;
    int qty, disposed;
    final LocalDate received, expiry;
    String inspection;
    FoodBatch(String id,String donor,String product,int qty,LocalDate received,LocalDate expiry,boolean pass,int seq){
        this(id,donor,product,qty,received,expiry,pass?"PASS":"FAIL",seq,"DONATION","DP-"+id);
    }
    FoodBatch(String id,String donor,String product,int qty,LocalDate received,LocalDate expiry,String inspection,int seq,String sourceType,String sourceId){
        if(id.isBlank()||product.isBlank()||qty<=0||received.isAfter(expiry)||seq<1||!java.util.Arrays.asList("PASS","FAIL","PENDING").contains(inspection))throw new IllegalArgumentException("Batch tidak valid");
        this.id=id;this.donor=donor;this.product=product;this.qty=qty;this.receivedQty=qty;this.received=received;this.expiry=expiry;this.inspection=inspection;this.seq=seq;this.sourceType=sourceType;this.sourceId=sourceId;
    }
    boolean eligible(LocalDate date){return inspection.equals("PASS")&&qty>0&&!received.isAfter(date)&&expiry.isAfter(date);}
    String status(LocalDate d){return qty==0?"HABIS":!expiry.isAfter(d)?"KEDALUWARSA":inspection;}
    public String toString(){return id+" | "+sourceType+":"+sourceId+" | "+product+" | "+qty+"/"+receivedQty+" | "+received+" | "+expiry+" | "+inspection;}
}
