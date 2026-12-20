package uas.silumbung;
import javax.swing.*;
import java.awt.*;
public class GraphPanel extends JPanel {
    final WeightedGraph graph;
    final WeightedGraph.Route route;
    final int[] x={
        35,135,135,250,365,250,385,35,385,510
    }
    ,y={
        155,55,220,130,45,310,175,315,315,240
    }
    ;
    GraphPanel(WeightedGraph g,WeightedGraph.Route r){
        graph=g;
        route=r;
        setPreferredSize(new Dimension(620,420));
        setBackground(Color.WHITE);
    }
    boolean selected(String a,String b){
        if(route==null)return false;
        String[] p=route.path().split(" -> ");
        for(int i=1;i<p.length;i++)if((p[i-1].equals(a)&&p[i].equals(b))||(p[i-1].equals(b)&&p[i].equals(a)))return true;
        return false;
    }
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D a=(Graphics2D)g.create();
        a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        double scale=Math.min(getWidth()/560.0,(getHeight()-42)/365.0);a.translate((getWidth()-560*scale)/2,5);a.scale(scale,scale);
        for(int i=0;i<graph.names.length;i++)for(var e:graph.adj[i]){
            int j=e.to();
            if(j<=i)continue;
            boolean hit=selected(graph.names[i],graph.names[j]);
            a.setColor(!e.active()?Color.RED:hit?new Color(35,115,76):Color.GRAY);
            a.setStroke(!e.active()?new BasicStroke(2,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10,new float[]{5,5},0):new BasicStroke(hit?4:1));
            a.drawLine(x[i],y[i],x[j],y[j]);
            int mx=(x[i]+x[j])/2,my=(y[i]+y[j])/2;
            a.setColor(Color.WHITE);
            a.fillOval(mx-10,my-10,20,20);
            a.setColor(Color.BLACK);
            a.drawString(""+e.minutes(),mx-4,my+4);
        }
        for(int i=0;i<graph.names.length;i++){
            a.setColor(new Color(23,61,50));
            a.fillOval(x[i]-15,y[i]-15,30,30);
            a.setColor(Color.WHITE);
            a.drawString(graph.names[i],x[i]-4,y[i]+4);
        }
        a.dispose();
        Graphics2D legend=(Graphics2D)g.create();legend.setColor(new Color(35,115,76));legend.setStroke(new BasicStroke(4));legend.drawLine(18,getHeight()-22,42,getHeight()-22);legend.setColor(Color.DARK_GRAY);legend.drawString("Rute minimum",50,getHeight()-18);legend.setColor(Color.RED);legend.setStroke(new BasicStroke(2,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10,new float[]{4,4},0));legend.drawLine(150,getHeight()-22,174,getHeight()-22);legend.setColor(Color.DARK_GRAY);legend.drawString("Jalan ditutup",182,getHeight()-18);legend.drawString("Bobot: menit | G = gudang",Math.max(280,getWidth()-210),getHeight()-18);legend.dispose();
    }
}
