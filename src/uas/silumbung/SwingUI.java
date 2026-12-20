package uas.silumbung;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.EmptyBorder;
import java.text.NumberFormat;
import java.util.Locale;
import java.awt.*;

/** Operator interface. Business rules remain in SiLumbungService. */
public class SwingUI {
    private static final Color FOREST=new Color(23,61,50), GREEN=new Color(43,108,76), BG=new Color(242,246,242), INK=new Color(36,54,44);
    final SiLumbungService s;
    final JFrame frame=new JFrame("SiLumbung | Bank Pangan v3");
    final JTextArea output=new JTextArea(),stats=new JTextArea();
    final JComboBox<String> menu=new JComboBox<>();
    final JLabel hint=new JLabel(), heading=new JLabel("Dashboard"), status=new JLabel("Simulasi • data sesi tidak disimpan");
    final JTable table=new JTable();
    final JButton[] navButtons=new JButton[9];
    final JLabel[] metricValues=new JLabel[4];
    static final class DashboardPanel extends JPanel implements Scrollable {
        DashboardPanel(){super(new BorderLayout(12,12));}
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle visible,int orientation,int direction){return 16;}
        public int getScrollableBlockIncrement(Rectangle visible,int orientation,int direction){return Math.max(16,visible.height-16);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return false;}
    }
    final JPanel dashboard=new DashboardPanel();
    final JPanel cards=new JPanel(new CardLayout());
    final CardLayout cardLayout=(CardLayout)cards.getLayout();
    String section="Dashboard", viewOperation="";
    final String[][] groups={
        {"Dashboard","Statistik","Status kapasitas"},
        {"Donatur","Cari donatur","Tambah donatur","Nonaktif donatur","Hapus donatur","Donatur inorder","Donatur preorder","Donatur postorder","Donatur min/max"},
        {"Donasi & inventaris","Inventaris","Tambah depan","Tambah belakang","Cari batch","Inspeksi batch","Penyesuaian stok","Arsip batch","Arsip inventaris"},
        {"Kas & pengadaan","Buku kas","Donasi uang","Pengadaan PASS","Pengadaan PENDING","Riwayat pengadaan"},
        {"Penerima & antrean","Penerima","Tambah penerima","Antrean","Tambah permintaan","Batal permintaan depan","Clear antrean","Riwayat permintaan"},
        {"Relawan","Relawan","Tambah relawan","Hapus relawan"},
        {"Distribusi","Preview FEFO","Distribusi","Undo","Riwayat distribusi","Riwayat undo","Peek undo","Clear undo"},
        {"Jaringan jalan","Graf","Rute","BFS","Tutup jalan","Buka jalan"},
        {"Evaluasi & audit","Evaluasi","Audit aktivitas","Tanggal"}
    };
    SwingUI(SiLumbungService s){this.s=s;}
    private JButton button(String label){JButton b=new JButton(label);b.setFocusPainted(true);b.setFont(new Font("SansSerif",Font.PLAIN,14));b.setMargin(new Insets(8,12,8,12));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    void show(){
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter(){public void windowClosing(java.awt.event.WindowEvent e){if(JOptionPane.showConfirmDialog(frame,"Perubahan sesi tidak disimpan. Keluar?","Keluar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)frame.dispose();}});
        var screen=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();frame.setSize(Math.min(1260,screen.width),Math.min(800,screen.height));frame.setMinimumSize(new Dimension(850,600));frame.setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout(0,0));root.setBackground(BG);
        JPanel header=new JPanel(new BorderLayout());header.setBackground(FOREST);header.setBorder(BorderFactory.createEmptyBorder(16,22,16,22));
        JLabel title=new JLabel("SiLumbung");title.setFont(new Font("SansSerif",Font.BOLD,29));title.setForeground(Color.WHITE);header.add(title,BorderLayout.WEST);
        JLabel subtitle=new JLabel("BANK PANGAN  /  SIMULASI SDG 2 & 12");subtitle.setForeground(new Color(208,231,213));subtitle.setFont(new Font("SansSerif",Font.BOLD,12));header.add(subtitle,BorderLayout.EAST);root.add(header,BorderLayout.NORTH);
        JPanel nav=new JPanel();nav.setLayout(new BoxLayout(nav,BoxLayout.Y_AXIS));nav.setBackground(FOREST);nav.setBorder(BorderFactory.createEmptyBorder(14,12,12,12));nav.setPreferredSize(new Dimension(222,100));
        JLabel nl=new JLabel("MODUL OPERASIONAL");nl.setForeground(new Color(188,216,196));nl.setFont(new Font("SansSerif",Font.BOLD,11));nav.add(nl);nav.add(Box.createVerticalStrut(12));
        for(int idx=0;idx<groups.length;idx++){String[] group=groups[idx];var b=button(group[0]);navButtons[idx]=b;b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setHorizontalAlignment(SwingConstants.LEFT);b.setForeground(Color.WHITE);b.setBackground(GREEN);b.setBorder(BorderFactory.createEmptyBorder(10,11,10,8));b.setMaximumSize(new Dimension(198,42));b.setOpaque(true);b.setContentAreaFilled(true);b.addActionListener(e->selectGroup(group));nav.add(b);nav.add(Box.createVerticalStrut(5));}
        nav.add(Box.createVerticalGlue());JLabel note=new JLabel("Java 17 | v3.0");note.setForeground(Color.WHITE);nav.add(note);var navScroll=new JScrollPane(nav);navScroll.setBorder(null);navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);navScroll.setPreferredSize(new Dimension(222,100));root.add(navScroll,BorderLayout.WEST);
        JPanel center=new JPanel(new BorderLayout(10,10));center.setBackground(BG);center.setBorder(BorderFactory.createEmptyBorder(22,24,18,24));
        JPanel top=new JPanel(new BorderLayout(8,8));top.setOpaque(false);heading.setFont(new Font("SansSerif",Font.BOLD,26));heading.setForeground(INK);top.add(heading,BorderLayout.NORTH);
        JPanel controls=new JPanel(new BorderLayout(8,4));controls.setOpaque(false);controls.add(menu,BorderLayout.CENTER);menu.setFont(new Font("SansSerif",Font.PLAIN,14));menu.setPreferredSize(new Dimension(300,40));var go=button("Jalankan");go.setBackground(GREEN);go.setForeground(Color.WHITE);controls.add(go,BorderLayout.EAST);top.add(controls,BorderLayout.CENTER);hint.setForeground(INK);hint.setFont(new Font("SansSerif",Font.PLAIN,12));top.add(hint,BorderLayout.SOUTH);center.add(top,BorderLayout.NORTH);
        output.setEditable(false);output.setLineWrap(true);output.setWrapStyleWord(true);output.setFont(new Font("Monospaced",Font.PLAIN,13));output.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        stats.setEditable(false);stats.setFont(new Font("SansSerif",Font.PLAIN,13));stats.setLineWrap(true);stats.setWrapStyleWord(true);stats.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        table.setRowHeight(32);table.setIntercellSpacing(new Dimension(12,3));table.setShowVerticalLines(false);table.setGridColor(new Color(224,230,225));table.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));table.getTableHeader().setPreferredSize(new Dimension(0,34));table.getTableHeader().setBackground(new Color(227,236,229));table.setAutoCreateRowSorter(true);table.setFillsViewportHeight(true);table.getTableHeader().setReorderingAllowed(false);table.setFont(new Font("SansSerif",Font.PLAIN,13));table.setSelectionBackground(new Color(211,234,215));table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        DefaultTableCellRenderer renderer=new DefaultTableCellRenderer(){public Component getTableCellRendererComponent(JTable t,Object value,boolean sel,boolean focus,int row,int col){super.getTableCellRendererComponent(t,value,sel,focus,row,col);if(!sel)setBackground(row%2==0?Color.WHITE:new Color(245,248,245));setBorder(new EmptyBorder(0,8,0,8));setToolTipText(value==null?null:value.toString());return this;}};table.setDefaultRenderer(Object.class,renderer);table.setDefaultRenderer(Number.class,renderer);
        dashboard.setOpaque(false);JPanel metrics=new JPanel(new GridLayout(2,2,12,12));metrics.setOpaque(false);String[] metricLabels={"Stok layak (paket)","Saldo dana simulasi","Permintaan menunggu","Batch mendekati kedaluwarsa"};for(int i=0;i<4;i++){JPanel tile=new JPanel(new BorderLayout(0,8));tile.setBackground(Color.WHITE);tile.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(218,228,220)),new EmptyBorder(10,14,10,14)));JLabel caption=new JLabel(metricLabels[i]);caption.setForeground(INK);metricValues[i]=new JLabel();metricValues[i].setFont(new Font("SansSerif",Font.BOLD,24));metricValues[i].setForeground(FOREST);tile.add(caption,BorderLayout.NORTH);tile.add(metricValues[i]);metrics.add(tile);}dashboard.add(metrics,BorderLayout.NORTH);stats.setRows(8);stats.setColumns(32);dashboard.add(stats,BorderLayout.CENTER);
        JPanel quick=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));quick.setOpaque(false);for(String action:new String[]{"Preview FEFO","Tambah belakang","Donasi uang"}){JButton b=button(action.equals("Tambah belakang")?"Terima pangan":action);b.addActionListener(e->input(action));quick.add(b);}dashboard.add(quick,BorderLayout.SOUTH);
        cards.add(new JScrollPane(table),"table");JScrollPane dashScroll=new JScrollPane(dashboard);dashScroll.setBorder(null);dashScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);dashScroll.getVerticalScrollBar().setUnitIncrement(16);cards.add(dashScroll,"stats");
        JPanel view=new JPanel(new BorderLayout(5,5));view.setOpaque(false);JLabel dataLabel=new JLabel("DATA OPERASIONAL AKTUAL");dataLabel.setFont(new Font("SansSerif",Font.BOLD,12));view.add(dataLabel,BorderLayout.NORTH);view.add(cards,BorderLayout.CENTER);
        JPanel result=new JPanel(new BorderLayout(4,4));result.setOpaque(false);JLabel resultLabel=new JLabel("HASIL OPERASI / INFORMASI");resultLabel.setFont(new Font("SansSerif",Font.BOLD,12));result.add(resultLabel,BorderLayout.NORTH);result.add(new JScrollPane(output),BorderLayout.CENTER);
        JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,view,result);split.setResizeWeight(.68);split.setContinuousLayout(true);split.setDividerSize(9);split.setBorder(null);center.add(split,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout(8,0));bottom.setOpaque(false);status.setForeground(INK);bottom.add(status,BorderLayout.CENTER);var map=button("Visualisasi rute");map.addActionListener(e->showMap());bottom.add(map,BorderLayout.EAST);center.add(bottom,BorderLayout.SOUTH);root.add(center,BorderLayout.CENTER);
        menu.addActionListener(e->{Object cmd=menu.getSelectedItem();hint.setText(cmd==null?"":Main.mutates(cmd.toString())?"Tindakan perubahan data • periksa sebelum konfirmasi":"Tindakan baca saja • tidak mengubah data");go.setText(cmd!=null&&Main.mutates(cmd.toString())?"Lanjutkan…":"Tampilkan");});go.addActionListener(e->input((String)menu.getSelectedItem()));
        frame.setContentPane(root);selectGroup(groups[0]);frame.setVisible(true);split.setDividerLocation(.68);
    }
    private void selectGroup(String[] group){section=group[0];viewOperation="";heading.setText(section);for(int i=0;i<groups.length;i++){navButtons[i].setBackground(groups[i]==group?new Color(67,125,90):FOREST);navButtons[i].setFont(new Font("SansSerif",groups[i]==group?Font.BOLD:Font.PLAIN,14));}menu.removeAllItems();for(int i=1;i<group.length;i++)menu.addItem(group[i]);output.setText("Pilih operasi pada menu di atas. Semua perubahan memakai service yang sama.");refresh();}
    private void input(String cmd){
        if(cmd==null)return;
        String spec=Main.prompt(cmd),arg="";
        if(!spec.isEmpty()){
            String[] labels=spec.split(",");JComponent[] fields=new JComponent[labels.length];JPanel form=new JPanel(new GridBagLayout());GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(5,8,5,8);g.anchor=GridBagConstraints.WEST;g.fill=GridBagConstraints.HORIZONTAL;
            for(int i=0;i<labels.length;i++){String label=labels[i];g.gridy=i;g.gridx=0;g.weightx=0;JLabel l=new JLabel(label.replace('_',' '));form.add(l,g);g.gridx=1;g.weightx=1;String[] options=switch(label){case "SKU"->SiLumbungService.SKUS;case "PERSON/ORG"->new String[]{"PERSON","ORG"};case "PASS/FAIL/PENDING"->new String[]{"PENDING","PASS","FAIL"};case "PASS/FAIL"->new String[]{"PASS","FAIL"};case "lokasi","asal","tujuan","Simpul tujuan"->s.graph.names;default->null;};if(options!=null){fields[i]=new JComboBox<>(options);}else{JTextField t=new JTextField(24);if(label.contains("YYYY-MM-DD"))t.setText(label.endsWith("exp")?s.date.plusDays(7).toString():s.date.toString());fields[i]=t;}l.setLabelFor(fields[i]);form.add(fields[i],g);}
            if(JOptionPane.showConfirmDialog(frame,form,cmd,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;
            String[] values=new String[labels.length];for(int i=0;i<labels.length;i++){values[i]=(fields[i] instanceof JTextField t?t.getText():String.valueOf(((JComboBox<?>)fields[i]).getSelectedItem())).trim();if(values[i].isEmpty()||values[i].contains(",")){output.setText("Gagal: semua field wajib diisi tanpa koma.");return;}}arg=String.join(",",values);
        }
        if(cmd.equals("Distribusi")){try{String plan=s.process(false);if(JOptionPane.showConfirmDialog(frame,"Periksa rencana distribusi:\n"+plan,"Konfirmasi distribusi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;}catch(RuntimeException ex){output.setText("Gagal: "+ex.getMessage());return;}}
        if(Main.destructive(cmd)&&JOptionPane.showConfirmDialog(frame,"Konfirmasi tindakan: "+cmd+"?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        run(cmd,arg);
    }
    private void showMap(){String d=(String)JOptionPane.showInputDialog(frame,"Tujuan distribusi","Visualisasi rute",JOptionPane.PLAIN_MESSAGE,null,s.graph.names,"J");if(d!=null)try{var route=s.graph.shortestPath("G",d.trim().toUpperCase());JOptionPane.showMessageDialog(frame,new GraphPanel(s.graph,route),route==null?"Tidak terjangkau":route.path()+" | "+route.minutes()+" menit",JOptionPane.PLAIN_MESSAGE);}catch(RuntimeException ex){output.setText(ex.getMessage());}}
    private DefaultTableModel model(String... columns){return new DefaultTableModel(columns,0){@Override public boolean isCellEditable(int row,int col){return false;}@Override public Class<?> getColumnClass(int c){for(int r=0;r<getRowCount();r++){Object v=getValueAt(r,c);if(v!=null)return v.getClass();}return Object.class;}};}
    void refresh(){
        stats.setText(s.stats());stats.setCaretPosition(0);metricValues[0].setText(""+RecursiveOperations.total(s.stock.head,s.date,null));metricValues[1].setText("Rp "+NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(s.balance));metricValues[2].setText(""+s.requests.size);metricValues[3].setText(""+RecursiveOperations.expiring(s.stock.head,s.date,3));DefaultTableModel m;
        switch(section){
            case "Donasi & inventaris"->{m=model("Batch","SKU","Sumber","Sisa","Masuk","Kedaluwarsa","Status");for(var n=(viewOperation.equals("Arsip inventaris")?s.archived.head:s.stock.head);n!=null;n=n.next){var b=n.data;m.addRow(new Object[]{b.id,b.product,b.sourceType,b.qty,b.received,b.expiry,b.status(s.date)});}}
            case "Kas & pengadaan"->{m=model("ID kas","Tanggal","Jenis","Donatur","Rupiah","Bukti");for(var n=s.cash.head;n!=null;n=n.next){var c=n.data;m.addRow(new Object[]{c.id(),c.date(),c.type(),c.donor().isEmpty()?"-":c.donor(),c.type().equals("PURCHASE")?-c.amount():c.amount(),c.reference()});}}
            case "Penerima & antrean"->{if(viewOperation.equals("Penerima")){m=model("ID","Nama","Lokasi");for(var n=s.recipients.head;n!=null;n=n.next){var r=n.data;m.addRow(new Object[]{r.id(),r.name(),r.location()});}}else{m=model("Request","Penerima","SKU","Jumlah","Lokasi","Status");for(var n=s.registry.head;n!=null;n=n.next){var r=n.data;if(!viewOperation.equals("Antrean")||r.status.equals("WAITING"))m.addRow(new Object[]{r.id,r.recipient,r.product,r.qty,r.location,r.status});}}}
            case "Relawan"->{m=model("Giliran","ID","Nama");var n=s.volunteers.turn;for(int i=0;i<s.volunteers.size;i++,n=n.next)m.addRow(new Object[]{i+1,n.data.id(),n.data.name()});}
            case "Donatur"->{m=model("ID","Nama","Jenis","Status");fillDonors(m,s.donors.root);}
            case "Distribusi"->{m=model("Transaksi","Request","Relawan","Menit","Status");for(var n=s.history.head;n!=null;n=n.next){var t=n.data;m.addRow(new Object[]{t.id,t.requestId,t.volunteerId,t.minutes,t.reversed?"REVERSED":"ACTIVE"});}}
            case "Jaringan jalan"->{m=model("Asal","Tujuan","Menit","Status");for(int i=0;i<s.graph.names.length;i++)for(var e:s.graph.adj[i])if(e.to()>i)m.addRow(new Object[]{s.graph.names[i],s.graph.names[e.to()],e.minutes(),e.active()?"Aktif":"Tutup"});}
            case "Evaluasi & audit"->{m=model("Aktivitas");for(var n=s.events.head;n!=null;n=n.next)m.addRow(new Object[]{n.data});}
            default->{cardLayout.show(cards,"stats");status.setText("Simulasi "+s.date+" | Saldo Rp"+s.balance+" | Antrean "+s.requests.size+" | Tidak disimpan lintas sesi");return;}
        }
        table.setModel(m);for(int c=0;c<m.getColumnCount();c++){int w=Math.max(92,table.getFontMetrics(table.getFont()).stringWidth(m.getColumnName(c))+34);for(int r=0;r<m.getRowCount();r++)w=Math.max(w,table.getFontMetrics(table.getFont()).stringWidth(String.valueOf(m.getValueAt(r,c)))+30);table.getColumnModel().getColumn(c).setPreferredWidth(Math.min(w,520));}int total=0;for(int c=0;c<m.getColumnCount();c++)total+=table.getColumnModel().getColumn(c).getPreferredWidth();int viewport=cards.getWidth();if(viewport>total&&m.getColumnCount()>0){int extra=(viewport-total)/m.getColumnCount();for(int c=0;c<m.getColumnCount();c++){var col=table.getColumnModel().getColumn(c);col.setPreferredWidth(col.getPreferredWidth()+extra);}}cardLayout.show(cards,"table");status.setText("Simulasi "+s.date+" | Saldo Rp"+s.balance+" | Antrean "+s.requests.size+" | Tidak disimpan lintas sesi");
    }
    private void fillDonors(DefaultTableModel m,BinarySearchTree.Node<SiLumbungService.Donor> n){if(n==null)return;fillDonors(m,n.left);var d=n.data;m.addRow(new Object[]{d.id(),d.name(),d.type(),d.active()?"Aktif":"Nonaktif"});fillDonors(m,n.right);}
    void run(String c,String a){try{if(Main.resets(c)&&!s.undo.isEmpty()&&JOptionPane.showConfirmDialog(frame,"Aksi menutup sesi undo jika berhasil. Lanjut?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;if(c.equals("Pengadaan PASS")&&JOptionPane.showConfirmDialog(frame,"Pangan sudah diterima dan lulus inspeksi?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;output.setText(s.action(c,a));viewOperation=c;output.setCaretPosition(0);}catch(RuntimeException e){output.setText("Gagal: "+e.getMessage());output.setCaretPosition(0);}refresh();}
}
