package uas.silumbung;
public class CustomStack<T>{
    private final Object[] a;
    int size;
    public CustomStack(int cap){
        if(cap<1)throw new IllegalArgumentException();
        a=new Object[cap];
    }
    public boolean isEmpty(){
        return size==0;
    }
    public boolean isFull(){
        return size==a.length;
    }
    public void push(T x){
        if(x==null)throw new IllegalArgumentException("Elemen null");
        if(isFull())throw new IllegalStateException("Stack penuh");
        a[size++]=x;
    }
    @SuppressWarnings("unchecked") public T peek(){
        return isEmpty()?null:(T)a[size-1];
    }
    public T pop(){
        T x=peek();
        if(!isEmpty())a[--size]=null;
        return x;
    }
    public void clear(){
        while(!isEmpty())pop();
    }
    public String print(){
        StringBuilder b=new StringBuilder();
        for(int i=size-1;i>=0;i--)b.append(a[i]).append("\n");
        return b.toString();
    }
}
