package uas.silumbung;
public class FoodMinHeap{
    private final FoodBatch[] a;
    int size;
    FoodMinHeap(int cap){
        a=new FoodBatch[cap];
    }
    static int compare(FoodBatch x,FoodBatch y){
        int c=x.expiry.compareTo(y.expiry);
        if(c==0)c=Integer.compare(x.seq,y.seq);
        return c==0?x.id.compareTo(y.id):c;
    }
    void swap(int i,int j){
        var t=a[i];
        a[i]=a[j];
        a[j]=t;
    }
    void buildHeap(FoodBatch[] input,int n){
        if(input==null||n<0||n>a.length||n>input.length)throw new IllegalArgumentException("Ukuran heap salah");
        for(int i=0;i<n;i++)if(input[i]==null)throw new IllegalArgumentException("Batch null");
        java.util.Arrays.fill(a,0,size,null);
        size=n;
        System.arraycopy(input,0,a,0,n);
        for(int i=n/2-1;i>=0;i--)heapifyDown(i);
    }
    void insert(FoodBatch x){
        if(x==null)throw new IllegalArgumentException("Batch null");
        if(size==a.length)throw new IllegalStateException("Heap penuh");
        a[size]=x;
        heapifyUp(size++);
    }
    void heapifyUp(int i){
        while(i>0){
            int p=(i-1)/2;
            if(compare(a[p],a[i])<=0)break;
            swap(p,i);
            i=p;
        }
    }
    void heapifyDown(int i){
        while(2*i+1<size){
            int c=2*i+1;
            if(c+1<size&&compare(a[c+1],a[c])<0)c++;
            if(compare(a[i],a[c])<=0)break;
            swap(i,c);
            i=c;
        }
    }
    FoodBatch peekMin(){
        return size==0?null:a[0];
    }
    FoodBatch extractMin(){
        var x=peekMin();
        if(size>0){
            a[0]=a[--size];
            a[size]=null;
            if(size>0)heapifyDown(0);
        }
        return x;
    }
}
