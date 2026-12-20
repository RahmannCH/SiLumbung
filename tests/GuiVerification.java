package uas.silumbung;
import javax.swing.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.file.Path;
public class GuiVerification {
 static boolean click(java.awt.Container c,String label){for(var x:c.getComponents()){if(x instanceof JButton b&&b.getText().equals(label)){b.doClick();return true;}if(x instanceof java.awt.Container child&&click(child,label))return true;}return false;}
 public static void main(String[] args)throws Exception{
  var service=SiLumbungService.load(Path.of("data"));
  SwingUtilities.invokeAndWait(()->{
   var ui=new SwingUI(service);ui.show();
   try{
    ui.run("Preview FEFO", "");
    if(!ui.output.getText().contains("B004: 5")||service.requests.size!=12)throw new AssertionError("Preview GUI");
    ui.run("Distribusi", "");
    if(service.requests.size!=11||!ui.stats.getText().contains("Antrean: 11"))throw new AssertionError("Commit GUI");
    ui.run("Undo", "");
    if(service.requests.size!=12||!ui.stats.getText().contains("Antrean: 12"))throw new AssertionError("Undo GUI");
    ui.run("Donasi uang","C001,D010,200000,BUKTI1");
    if(service.balance!=200000||!ui.stats.getText().contains("Rp200000"))throw new AssertionError("Cash GUI");
    click(ui.frame,"Kas & pengadaan");
    ui.run("Buku kas", "");
    if(ui.table.getRowCount()!=1)throw new AssertionError("Tabel kas");
    if(!ui.output.getText().contains("C001"))throw new AssertionError("Ledger GUI");
    var screenshot=new BufferedImage(ui.frame.getWidth(),ui.frame.getHeight(),BufferedImage.TYPE_INT_RGB);var sg=screenshot.createGraphics();ui.frame.paintAll(sg);sg.dispose();ImageIO.write(screenshot,"png",Path.of("docs","gui-screenshot.png").toFile());
    click(ui.frame,"Dashboard");if(!ui.metricValues[1].getText().contains("200.000"))throw new AssertionError("Dashboard cash format");
    ui.frame.setSize(1000,680);ui.frame.validate();var ds=new BufferedImage(ui.frame.getWidth(),ui.frame.getHeight(),BufferedImage.TYPE_INT_RGB);var dg=ds.createGraphics();ui.frame.paintAll(dg);dg.dispose();ImageIO.write(ds,"png",Path.of("docs","dashboard-compact.png").toFile());
    ui.frame.setSize(1260,800);ui.frame.validate();var ds2=new BufferedImage(ui.frame.getWidth(),ui.frame.getHeight(),BufferedImage.TYPE_INT_RGB);var dg2=ds2.createGraphics();ui.frame.paintAll(dg2);dg2.dispose();ImageIO.write(ds2,"png",Path.of("docs","dashboard.png").toFile());
    for(String[] group:ui.groups){if(!click(ui.frame,group[0])||!ui.heading.getText().equals(group[0]))throw new AssertionError("Navigation "+group[0]);}
    click(ui.frame,"Penerima & antrean");ui.run("Penerima", "");if(ui.table.getRowCount()!=service.recipients.size)throw new AssertionError("Master recipient view");ui.run("Antrean", "");if(ui.table.getRowCount()!=service.requests.size)throw new AssertionError("Queue view");
    var panel=new GraphPanel(service.graph,service.graph.shortestPath("G","J"));panel.setSize(panel.getPreferredSize());
    var img=new BufferedImage(panel.getWidth(),panel.getHeight(),BufferedImage.TYPE_INT_RGB);var g=img.createGraphics();panel.paint(g);g.dispose();
    ImageIO.write(img,"png",Path.of("docs","graph-screenshot.png").toFile());
    System.out.println("PASS | Swing EDT: preview, distribusi, undo, pembaruan statistik, donasi uang, buku kas, navigasi dan tabel kas, render graf; 9 navigasi; dashboard 1000x680/1260x800; tabel master penerima dan antrean");
   }catch(Exception e){throw new RuntimeException(e);}finally{ui.frame.dispose();}
  });
 }
}
