package uas.silumbung;
import java.util.ArrayList;
import java.util.PriorityQueue;
public class WeightedGraph{
    record Edge(int to,int minutes,boolean active){
    }
    record State(int v,long distance){
    }
    record Route(String path,long minutes){
    }
    final String[] names;
    final ArrayList<Edge>[] adj;
    @SuppressWarnings("unchecked") WeightedGraph(String[] n){
        names=n.clone();
        adj=(ArrayList<Edge>[])new ArrayList<?>[n.length];
        for(int i=0;i<n.length;i++)adj[i]=new ArrayList<>();
    }
    int index(String id){
        for(int i=0;i<names.length;i++)if(names[i].equals(id))return i;
        throw new IllegalArgumentException("Lokasi tidak dikenal: "+id);
    }
    void addEdge(String a,String b,int w){
        if(w<0)throw new IllegalArgumentException("Bobot negatif");
        int u=index(a),v=index(b);
        if(u==v||adj[u].stream().anyMatch(e->e.to==v))throw new IllegalArgumentException("Sisi duplikat/loop");
        adj[u].add(new Edge(v,w,true));
        adj[v].add(new Edge(u,w,true));
    }
    void close(String a,String b){setActive(a,b,false);}
    void setActive(String a,String b,boolean active){
        int u=index(a),v=index(b),i=-1,j=-1;
        for(int k=0;k<adj[u].size();k++)if(adj[u].get(k).to==v)i=k;
        for(int k=0;k<adj[v].size();k++)if(adj[v].get(k).to==u)j=k;
        if(i<0||j<0)throw new IllegalArgumentException("Sisi tidak ada");
        if(adj[u].get(i).active==active)throw new IllegalArgumentException("Status jalan sudah sama");
        int w=adj[u].get(i).minutes;
        adj[u].set(i,new Edge(v,w,active));adj[v].set(j,new Edge(u,w,active));
    }
    boolean reachable(String a,String b){
        int u=index(a),v=index(b);
        boolean[] seen=new boolean[names.length];
        var q=new CustomQueue<Integer>(names.length);
        seen[u]=true;
        q.enqueue(u);
        while(!q.isEmpty()){
            int x=q.dequeue();
            if(x==v)return true;
            for(var e:adj[x])if(e.active&&!seen[e.to]){
                seen[e.to]=true;
                q.enqueue(e.to);
            }
        }
        return false;
    }
    Route shortestPath(String a,String b){
        int u=index(a),v=index(b),n=names.length;
        long[] d=new long[n];
        int[] prev=new int[n];
        java.util.Arrays.fill(d,Long.MAX_VALUE);
        java.util.Arrays.fill(prev,-1);
        d[u]=0;
        var pq=new PriorityQueue<State>((x,y)->{
            int c=Long.compare(x.distance,y.distance);return c==0?Integer.compare(x.v,y.v):c;
        }
        );
        pq.add(new State(u,0));
        while(!pq.isEmpty()){
            var x=pq.poll();
            if(x.distance!=d[x.v])continue;
            if(x.v==v)break;
            for(var e:adj[x.v]){
                if(!e.active)continue;
                long nd=x.distance+e.minutes;
                if(nd<d[e.to]){
                    d[e.to]=nd;
                    prev[e.to]=x.v;
                    pq.add(new State(e.to,nd));
                }
            }
        }
        if(d[v]==Long.MAX_VALUE)return null;
        String[] path=new String[n];
        int k=0;
        for(int x=v;x!=-1;x=prev[x])path[k++]=names[x];
        StringBuilder s=new StringBuilder();
        while(k>0){
            if(s.length()>0)s.append(" -> ");
            s.append(path[--k]);
        }
        return new Route(s.toString(),d[v]);
    }
    String display(){
        StringBuilder b=new StringBuilder();
        for(int i=0;i<names.length;i++){
            b.append(names[i]).append(": ");
            for(var e:adj[i])b.append(names[e.to]).append("(").append(e.minutes).append(e.active?" aktif) ":" tutup) ");
            b.append("\n");
        }
        return b.toString();
    }
}
