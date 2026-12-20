package uas.silumbung;
import java.util.function.Predicate;
public class CircularLinkedList<T>{
    static class Node<T>{
        T data;
        Node<T> next;
        Node(T d){
            data=d;
        }
    }
    Node<T> tail,turn;
    int size;
    public void insert(T d){
        var n=new Node<>(d);
        if(tail==null){
            n.next=n;
            turn=n;
        }
        else{
            n.next=tail.next;
            tail.next=n;
        }
        tail=n;
        size++;
    }
    public T current(){
        return turn==null?null:turn.data;
    }
    public void next(){
        if(turn!=null)turn=turn.next;
    }
    public boolean delete(Predicate<T> f){
        if(tail==null)return false;
        var prev=tail;
        var n=tail.next;
        for(int i=0;i<size;i++){
            if(f.test(n.data)){
                if(size==1){
                    tail=turn=null;
                }
                else{
                    prev.next=n.next;
                    if(n==tail)tail=prev;
                    if(n==turn)turn=n.next;
                }
                size--;
                return true;
            }
            prev=n;
            n=n.next;
        }
        return false;
    }
    public String displayAll(){
        StringBuilder b=new StringBuilder();
        var n=turn;
        for(int i=0;i<size;i++,n=n.next)b.append(i==0?"* ":"  ").append(n.data).append("\n");
        return b.toString();
    }
}
