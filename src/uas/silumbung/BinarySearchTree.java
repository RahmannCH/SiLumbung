package uas.silumbung;
public class BinarySearchTree<T>{
    static class Node<T>{
        String key;
        T data;
        Node<T> left,right;
        Node(String k,T d){
            key=k;
            data=d;
        }
    }
    Node<T> root;
    public T search(String k){
        var n=root;
        while(n!=null){
            int c=k.compareTo(n.key);
            if(c==0)return n.data;
            n=c<0?n.left:n.right;
        }
        return null;
    }
    public void replace(String k,T d){
        var n=root;while(n!=null){int c=k.compareTo(n.key);if(c==0){n.data=d;return;}n=c<0?n.left:n.right;}throw new IllegalArgumentException("ID tidak ditemukan");
    }
    public void insert(String k,T d){
        root=insert(root,k,d);
    }
    private Node<T> insert(Node<T> n,String k,T d){
        if(n==null)return new Node<>(k,d);
        int c=k.compareTo(n.key);
        if(c==0)throw new IllegalArgumentException("ID duplikat");
        if(c<0)n.left=insert(n.left,k,d);
        else n.right=insert(n.right,k,d);
        return n;
    }
    private Node<T> minNode(Node<T> n){
        if(n==null)return null;
        while(n.left!=null)n=n.left;
        return n;
    }
    public T min(){
        var n=minNode(root);
        return n==null?null:n.data;
    }
    public T max(){
        var n=root;
        if(n==null)return null;
        while(n.right!=null)n=n.right;
        return n.data;
    }
    public void delete(String k){
        root=delete(root,k);
    }
    private Node<T> delete(Node<T> n,String k){
        if(n==null)return null;
        int c=k.compareTo(n.key);
        if(c<0)n.left=delete(n.left,k);
        else if(c>0)n.right=delete(n.right,k);
        else{
            if(n.left==null)return n.right;
            if(n.right==null)return n.left;
            var s=minNode(n.right);
            n.key=s.key;
            n.data=s.data;
            n.right=delete(n.right,s.key);
        }
        return n;
    }
    public String traversal(String order){
        var b=new StringBuilder();
        walk(root,order,b);
        return b.toString();
    }
    private void walk(Node<T> n,String o,StringBuilder b){
        if(n==null)return;
        if(o.equals("pre"))b.append(n.data).append("\n");
        walk(n.left,o,b);
        if(o.equals("in"))b.append(n.data).append("\n");
        walk(n.right,o,b);
        if(o.equals("post"))b.append(n.data).append("\n");
    }
}
