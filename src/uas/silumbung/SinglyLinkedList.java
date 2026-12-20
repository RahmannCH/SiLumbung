package uas.silumbung;
import java.util.function.Predicate;
public class SinglyLinkedList<T> {
    static class Node<T>{
        T data;
        Node<T> next;
        Node(T d){
            data=d;
        }
    }
    Node<T> head,tail;
    int size;
    public void insertFirst(T d){
        Node<T> n=new Node<>(d);
        n.next=head;
        head=n;
        if(tail==null)tail=n;
        size++;
    }
    public void insertLast(T d){
        Node<T> n=new Node<>(d);
        if(tail==null)head=n;
        else tail.next=n;
        tail=n;
        size++;
    }
    public T search(Predicate<T> f){
        for(var n=head;n!=null;n=n.next)if(f.test(n.data))return n.data;
        return null;
    }
    public boolean delete(Predicate<T> f){
        Node<T> prev=null;
        for(var n=head;n!=null;prev=n,n=n.next)if(f.test(n.data)){
            if(prev==null)head=n.next;
            else prev.next=n.next;
            if(n==tail)tail=prev;
            size--;
            return true;
        }
        return false;
    }
    public String displayAll(){
        StringBuilder b=new StringBuilder();
        for(var n=head;n!=null;n=n.next)b.append(n.data).append("\n");
        return b.toString();
    }
}
