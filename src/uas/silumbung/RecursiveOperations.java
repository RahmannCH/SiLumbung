package uas.silumbung;
import java.time.LocalDate;
public class RecursiveOperations{
    static long total(SinglyLinkedList.Node<FoodBatch> n,LocalDate d,String product){
        if(n==null)return 0;
        return (n.data.eligible(d)&&(product==null||n.data.product.equals(product))?n.data.qty:0)+total(n.next,d,product);
    }
    static int expiring(SinglyLinkedList.Node<FoodBatch> n,LocalDate d,int days){
        if(n==null)return 0;
        return (n.data.eligible(d)&&!n.data.expiry.isAfter(d.plusDays(days))?1:0)+expiring(n.next,d,days);
    }
}
