package uas.silumbung;
public class CustomQueue<T>{
    private final Object[] a;
    int front,size;
    public CustomQueue(int cap){
        if(cap<1)throw new IllegalArgumentException();
        a=new Object[cap];
    }
    public boolean isEmpty(){
        return size==0;
    }
    public boolean isFull(){
        return size==a.length;
    }
    public void enqueue(T x){
        if(x==null)throw new IllegalArgumentException("Elemen null");
        if(isFull())throw new IllegalStateException("Queue penuh");
        a[(front+size++)%a.length]=x;
    }
    @SuppressWarnings("unchecked") public T peek(){
        return isEmpty()?null:(T)a[front];
    }
    public T dequeue(){
        T x=peek();
        if(!isEmpty()){
            a[front]=null;
            front=(front+1)%a.length;
            size--;
        }
        return x;
    }
    public void restoreFront(T x){
        if(x==null)throw new IllegalArgumentException("Elemen null");
        if(isFull())throw new IllegalStateException("Queue penuh");
        front=(front+a.length-1)%a.length;
        a[front]=x;
        size++;
    }
    public void clear(){
        while(!isEmpty())dequeue();
    }
    public String print(){
        StringBuilder b=new StringBuilder();
        for(int i=0;i<size;i++)b.append(a[(front+i)%a.length]).append("\n");
        return b.toString();
    }
}
