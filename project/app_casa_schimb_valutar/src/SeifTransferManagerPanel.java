import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class SeifTransferManagerPanel extends JPanel
{
    private int idManager;

    private DefaultTableModel modelCereri;
    private JTable tblCereri;
    private JComboBox<String> cmbFiltruStatus;
    private JComboBox<String> cmbGhiseu;
    private JComboBox<String> cmbTipOperatieSeif;
    private JComboBox<String> cmbValutaSeif;
    private JTextField txtSumaSeif;
    private JLabel lblSoldDisponibilSeif;
    private JButton btnPreiaTotSoldul;
    private double soldCurentSelectat=0.0;

    private DefaultTableModel modelSolduriGhisee;
    private DefaultTableModel modelIstoricSeif;

    private Map<String,Integer> mapIdGhiseu=new HashMap<>();
    private Map<String,Integer> mapIdValuta=new HashMap<>();

    public SeifTransferManagerPanel(int idManager)
    {
        this.idManager=idManager;

        setLayout(new BorderLayout(15,15));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JPanel mainGrid=new JPanel(new GridLayout(2,1,15,15));

        JPanel topPanel=new JPanel(new BorderLayout(10,10));
        topPanel.setBorder(BorderFactory.createTitledBorder("Cereri Transfer Bani intre Sucursale"));

        JPanel filterBar=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        filterBar.add(new JLabel("Filtru Status:"));
        cmbFiltruStatus=new JComboBox<>(new String[]{"TOATE","IN_ASTEPTARE","APROBAT","RESPINS"});
        filterBar.add(cmbFiltruStatus);
        topPanel.add(filterBar,BorderLayout.NORTH);

        String[] colCereri={"ID","Data Cerere","Sucursala Sursa","Sucursala Destinatie","Valuta","Suma","Solicitant","Status"};
        modelCereri=new DefaultTableModel(colCereri,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        tblCereri=new JTable(modelCereri);
        tblCereri.setRowHeight(28);
        tblCereri.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCereri.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblCereri.getColumnModel().getColumn(1).setPreferredWidth(140);
        tblCereri.getColumnModel().getColumn(4).setPreferredWidth(65);
        tblCereri.getColumnModel().getColumn(5).setPreferredWidth(95);
        tblCereri.getColumnModel().getColumn(7).setPreferredWidth(110);

        topPanel.add(new JScrollPane(tblCereri),BorderLayout.CENTER);

        JPanel cereriActions=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        JButton btnReincarcaCereri=new JButton("Actualizeaza");
        JButton btnRespinge=new JButton("Respinge Cererea");
        btnRespinge.setBackground(new Color(220,38,38));
        JButton btnAproba=new JButton("Aproba Cererea");
        btnAproba.setBackground(new Color(16,185,129));

        cereriActions.add(btnReincarcaCereri);
        cereriActions.add(btnRespinge);
        cereriActions.add(btnAproba);
        topPanel.add(cereriActions,BorderLayout.SOUTH);

        JPanel bottomPanel=new JPanel(new GridLayout(1,2,15,15));

        JPanel seifFormPanel=new JPanel(new GridBagLayout());
        seifFormPanel.setBorder(BorderFactory.createTitledBorder("Operatiuni Seif - Buget per Ghiseu"));
        GridBagConstraints gbc=new GridBagConstraints();
        gbc.insets=new Insets(8,8,8,8);
        gbc.fill=GridBagConstraints.HORIZONTAL;

        gbc.gridx=0;
        gbc.gridy=0;
        seifFormPanel.add(new JLabel("Ghiseu / Sucursala:"),gbc);

        cmbGhiseu=new JComboBox<>();
        gbc.gridx=1;
        seifFormPanel.add(cmbGhiseu,gbc);

        gbc.gridx=0;
        gbc.gridy=1;
        seifFormPanel.add(new JLabel("Tip Operatie:"),gbc);

        cmbTipOperatieSeif=new JComboBox<>(new String[]{"ALIMENTARE","PREDARE"});
        gbc.gridx=1;
        seifFormPanel.add(cmbTipOperatieSeif,gbc);

        gbc.gridx=0;
        gbc.gridy=2;
        seifFormPanel.add(new JLabel("Valuta:"),gbc);

        cmbValutaSeif=new JComboBox<>();
        gbc.gridx=1;
        seifFormPanel.add(cmbValutaSeif,gbc);

        gbc.gridx=0;
        gbc.gridy=3;
        seifFormPanel.add(new JLabel("Disponibil la Ghiseu:"),gbc);

        lblSoldDisponibilSeif=new JLabel("0.00");
        lblSoldDisponibilSeif.setFont(new Font("Segoe UI",Font.BOLD,15));
        lblSoldDisponibilSeif.setForeground(new Color(52,211,153));
        gbc.gridx=1;
        seifFormPanel.add(lblSoldDisponibilSeif,gbc);

        gbc.gridx=0;
        gbc.gridy=4;
        seifFormPanel.add(new JLabel("Suma:"),gbc);

        JPanel sumaRow=new JPanel(new BorderLayout(6,0));
        txtSumaSeif=new JTextField(12);
        btnPreiaTotSoldul=new JButton("Tot soldul");
        btnPreiaTotSoldul.setEnabled(false);
        sumaRow.add(txtSumaSeif,BorderLayout.CENTER);
        sumaRow.add(btnPreiaTotSoldul,BorderLayout.EAST);
        gbc.gridx=1;
        seifFormPanel.add(sumaRow,gbc);

        JButton btnExecutaSeif=new JButton("Executa Operatiune Seif");
        btnExecutaSeif.setBackground(new Color(37,99,235));
        gbc.gridx=1;
        gbc.gridy=5;
        seifFormPanel.add(btnExecutaSeif,gbc);

        JPanel rightWrapper=new JPanel(new BorderLayout(0,8));
        JTabbedPane tabsDreapta=new JTabbedPane();
        JLabel lblDetaliiSelectie=new JLabel("Selecteaza un rand din tabel pentru a vedea detaliile complete.");
        lblDetaliiSelectie.setForeground(new Color(148,163,184));

        String[] colSolduri={"Sucursala","Ghiseu","Valuta","Suma Disponibila","Actualizat la"};
        modelSolduriGhisee=new DefaultTableModel(colSolduri,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblSolduri=new JTable(modelSolduriGhisee)
        {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e)
            {
                int row=rowAtPoint(e.getPoint());
                int col=columnAtPoint(e.getPoint());
                if(row>=0&&col>=0)
                {
                    Object val=getValueAt(row,col);
                    return val!=null?val.toString():null;
                }
                return super.getToolTipText(e);
            }
        };
        tblSolduri.setRowHeight(26);
        tblSolduri.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblSolduri.getColumnModel().getColumn(0).setPreferredWidth(210);
        tblSolduri.getColumnModel().getColumn(1).setPreferredWidth(95);
        tblSolduri.getColumnModel().getColumn(2).setPreferredWidth(80);
        tblSolduri.getColumnModel().getColumn(3).setPreferredWidth(150);
        tblSolduri.getColumnModel().getColumn(4).setPreferredWidth(130);
        tblSolduri.getSelectionModel().addListSelectionListener(e->{
            int row=tblSolduri.getSelectedRow();
            if(!e.getValueIsAdjusting()&&row>=0)
            {
                lblDetaliiSelectie.setText(
                        tblSolduri.getValueAt(row,0)+" | "+
                                tblSolduri.getValueAt(row,1)+" | "+
                                tblSolduri.getValueAt(row,3)+" "+tblSolduri.getValueAt(row,2)+" | Actualizat: "+
                                tblSolduri.getValueAt(row,4)
                );
            }
        });
        tabsDreapta.addTab("Solduri Ghisee",new JScrollPane(tblSolduri));

        String[] colIstoric={"ID","Data Ora","Tip","Sucursala","Ghiseu","Valuta","Suma","Angajat"};
        modelIstoricSeif=new DefaultTableModel(colIstoric,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblIstoric=new JTable(modelIstoricSeif)
        {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e)
            {
                int row=rowAtPoint(e.getPoint());
                int col=columnAtPoint(e.getPoint());
                if(row>=0&&col>=0)
                {
                    Object val=getValueAt(row,col);
                    return val!=null?val.toString():null;
                }
                return super.getToolTipText(e);
            }
        };
        tblIstoric.setRowHeight(26);
        tblIstoric.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblIstoric.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblIstoric.getColumnModel().getColumn(1).setPreferredWidth(175);
        tblIstoric.getColumnModel().getColumn(2).setPreferredWidth(120);
        tblIstoric.getColumnModel().getColumn(3).setPreferredWidth(210);
        tblIstoric.getColumnModel().getColumn(4).setPreferredWidth(95);
        tblIstoric.getColumnModel().getColumn(5).setPreferredWidth(75);
        tblIstoric.getColumnModel().getColumn(6).setPreferredWidth(115);
        tblIstoric.getColumnModel().getColumn(7).setPreferredWidth(160);
        tblIstoric.getSelectionModel().addListSelectionListener(e->{
            int row=tblIstoric.getSelectedRow();
            if(!e.getValueIsAdjusting()&&row>=0)
            {
                lblDetaliiSelectie.setText(
                        "#"+tblIstoric.getValueAt(row,0)+" | "+
                                tblIstoric.getValueAt(row,2)+" | "+
                                tblIstoric.getValueAt(row,3)+" ("+tblIstoric.getValueAt(row,4)+") | "+
                                tblIstoric.getValueAt(row,6)+" "+tblIstoric.getValueAt(row,5)+" | "+
                                tblIstoric.getValueAt(row,1)+" | "+tblIstoric.getValueAt(row,7)
                );
            }
        });
        tabsDreapta.addTab("Istoric Seif",new JScrollPane(tblIstoric));

        rightWrapper.add(tabsDreapta,BorderLayout.CENTER);
        rightWrapper.add(lblDetaliiSelectie,BorderLayout.SOUTH);

        bottomPanel.add(seifFormPanel);
        bottomPanel.add(rightWrapper);

        mainGrid.add(topPanel);
        mainGrid.add(bottomPanel);
        add(mainGrid,BorderLayout.CENTER);

        cmbFiltruStatus.addActionListener(e->incarcaCereriTransfer());
        btnReincarcaCereri.addActionListener(e->incarcaTot());
        btnAproba.addActionListener(e->proceseazaCerere(true));
        btnRespinge.addActionListener(e->proceseazaCerere(false));
        btnExecutaSeif.addActionListener(e->executaOperatiuneSeif());
        cmbGhiseu.addActionListener(e->actualizeazaSoldAfisatSeif());
        cmbValutaSeif.addActionListener(e->actualizeazaSoldAfisatSeif());
        cmbTipOperatieSeif.addActionListener(e->actualizeazaStareButonTotSoldul());
        btnPreiaTotSoldul.addActionListener(e->{
            if(soldCurentSelectat>0)
            {
                txtSumaSeif.setText(String.format(java.util.Locale.US,"%.2f",soldCurentSelectat));
            }
        });

        incarcaTot();
    }

    public void incarcaTot()
    {
        incarcaComboBoxuri();
        incarcaCereriTransfer();
        incarcaSolduriGhisee();
        incarcaIstoricSeif();
        actualizeazaSoldAfisatSeif();
    }

    private void actualizeazaSoldAfisatSeif()
    {
        String ghiseuLabel=(String)cmbGhiseu.getSelectedItem();
        String simbolValuta=(String)cmbValutaSeif.getSelectedItem();

        if(ghiseuLabel==null||simbolValuta==null||!mapIdGhiseu.containsKey(ghiseuLabel)||!mapIdValuta.containsKey(simbolValuta))
        {
            soldCurentSelectat=0.0;
            lblSoldDisponibilSeif.setText("0.00");
            actualizeazaStareButonTotSoldul();
            return;
        }

        int idGhiseu=mapIdGhiseu.get(ghiseuLabel);
        int idValuta=mapIdValuta.get(simbolValuta);

        try(Connection conn=DatabaseConnection.getConnection())
        {
            soldCurentSelectat=obtineSoldGhiseu(conn,idGhiseu,idValuta);
            lblSoldDisponibilSeif.setText(String.format("%.2f %s",soldCurentSelectat,simbolValuta));
        }
        catch(SQLException ex)
        {
            soldCurentSelectat=0.0;
            lblSoldDisponibilSeif.setText("Eroare citire sold");
        }
        actualizeazaStareButonTotSoldul();
    }

    private void actualizeazaStareButonTotSoldul()
    {
        String tip=(String)cmbTipOperatieSeif.getSelectedItem();
        boolean estePredare="PREDARE".equals(tip);
        btnPreiaTotSoldul.setEnabled(estePredare&&soldCurentSelectat>0);
    }

    private void incarcaComboBoxuri()
    {
        String ghiseuSelectat=(String)cmbGhiseu.getSelectedItem();
        String valutaSelectata=(String)cmbValutaSeif.getSelectedItem();

        mapIdGhiseu.clear();
        mapIdValuta.clear();
        cmbGhiseu.removeAllItems();
        cmbValutaSeif.removeAllItems();

        String sqlGhisee="SELECT g.Id_Ghiseu,g.Numar_Ghiseu,g.Stare_Ghiseu,s.Nume_Sucursala "+
                "FROM GHISEU g "+
                "JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                "ORDER BY s.Nume_Sucursala,g.Numar_Ghiseu";

        String sqlValute="SELECT Id_Valuta,Simbol,Denumire_Valuta FROM VALUTA ORDER BY Id_Valuta";

        try(Connection conn=DatabaseConnection.getConnection())
        {
            try(PreparedStatement ps=conn.prepareStatement(sqlGhisee);
                ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    int id=rs.getInt("Id_Ghiseu");
                    String label="Ghiseu "+rs.getInt("Numar_Ghiseu")+" - "+rs.getString("Nume_Sucursala")+" ("+rs.getString("Stare_Ghiseu")+")";
                    mapIdGhiseu.put(label,id);
                    cmbGhiseu.addItem(label);
                }
            }

            try(PreparedStatement ps=conn.prepareStatement(sqlValute);
                ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    String simbol=rs.getString("Simbol");
                    mapIdValuta.put(simbol,rs.getInt("Id_Valuta"));
                    cmbValutaSeif.addItem(simbol);
                }
            }

            if(ghiseuSelectat!=null)
            {
                cmbGhiseu.setSelectedItem(ghiseuSelectat);
            }
            if(valutaSelectata!=null)
            {
                cmbValutaSeif.setSelectedItem(valutaSelectata);
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea listelor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaCereriTransfer()
    {
        modelCereri.setRowCount(0);
        String filtru=(String)cmbFiltruStatus.getSelectedItem();

        StringBuilder sql=new StringBuilder(
                "SELECT ct.Id_Cerere,ct.Data_Ora_Cerere,s1.Nume_Sucursala AS Sursa,s2.Nume_Sucursala AS Destinatie,"+
                        "v.Simbol,ct.Suma_Solicitata,a.Nume||' '||a.Prenume AS Solicitant,ct.Status "+
                        "FROM CERERE_TRANSFER_BANI_SUCURSALE ct "+
                        "JOIN SUCURSALA s1 ON ct.Id_Sucursala_Sursa=s1.Id_Sucursala "+
                        "JOIN SUCURSALA s2 ON ct.Id_Sucursala_Destinatie=s2.Id_Sucursala "+
                        "JOIN VALUTA v ON ct.Id_Valuta=v.Id_Valuta "+
                        "JOIN ANGAJAT a ON ct.Id_Angajat_Solicitant=a.Id_Angajat "
        );

        if(filtru!=null&&!"TOATE".equals(filtru))
        {
            sql.append("WHERE ct.Status=? ");
        }
        sql.append("ORDER BY CASE ct.Status WHEN 'IN_ASTEPTARE' THEN 1 ELSE 2 END,ct.Data_Ora_Cerere DESC");

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql.toString()))
        {
            if(filtru!=null&&!"TOATE".equals(filtru))
            {
                ps.setString(1,filtru);
            }

            try(ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    modelCereri.addRow(new Object[]{
                            rs.getInt("Id_Cerere"),
                            rs.getString("Data_Ora_Cerere"),
                            rs.getString("Sursa"),
                            rs.getString("Destinatie"),
                            rs.getString("Simbol"),
                            String.format("%.2f",rs.getDouble("Suma_Solicitata")),
                            rs.getString("Solicitant"),
                            rs.getString("Status")
                    });
                }
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea cererilor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void proceseazaCerere(boolean aproba)
    {
        int randSelectat=tblCereri.getSelectedRow();
        if(randSelectat==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza o cerere din tabel!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idCerere=(int)modelCereri.getValueAt(randSelectat,0);
        String statusCurent=(String)modelCereri.getValueAt(randSelectat,7);

        if(!"IN_ASTEPTARE".equals(statusCurent))
        {
            JOptionPane.showMessageDialog(this,"Aceasta cerere a fost deja procesata ("+statusCurent+").","Cerere inchisa",JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try(Connection conn=DatabaseConnection.getConnection())
        {
            conn.setAutoCommit(false);
            try
            {
                if(!aproba)
                {
                    String sqlRespinge="UPDATE CERERE_TRANSFER_BANI_SUCURSALE SET Status='RESPINS' WHERE Id_Cerere=?";
                    try(PreparedStatement ps=conn.prepareStatement(sqlRespinge))
                    {
                        ps.setInt(1,idCerere);
                        ps.executeUpdate();
                    }
                    conn.commit();
                    JOptionPane.showMessageDialog(this,"Cererea #"+idCerere+" a fost respinsa.");
                    incarcaTot();
                    return;
                }

                String sqlDetalii="SELECT Suma_Solicitata,Id_Sucursala_Sursa,Id_Sucursala_Destinatie,Id_Valuta,Id_Angajat_Solicitant "+
                        "FROM CERERE_TRANSFER_BANI_SUCURSALE WHERE Id_Cerere=? AND Status='IN_ASTEPTARE'";
                double sumaSolicitata;
                int idSucursalaSursa;
                int idSucursalaDest;
                int idValuta;
                int idSolicitant;

                try(PreparedStatement ps=conn.prepareStatement(sqlDetalii))
                {
                    ps.setInt(1,idCerere);
                    try(ResultSet rs=ps.executeQuery())
                    {
                        if(!rs.next())
                        {
                            conn.rollback();
                            return;
                        }
                        sumaSolicitata=rs.getDouble("Suma_Solicitata");
                        idSucursalaSursa=rs.getInt("Id_Sucursala_Sursa");
                        idSucursalaDest=rs.getInt("Id_Sucursala_Destinatie");
                        idValuta=rs.getInt("Id_Valuta");
                        idSolicitant=rs.getInt("Id_Angajat_Solicitant");
                    }
                }

                String sqlDisponibil="SELECT SUM(sg.Suma_Disponibila) AS Total "+
                        "FROM SOLD_GHISEU sg "+
                        "JOIN GHISEU g ON sg.Id_Ghiseu=g.Id_Ghiseu "+
                        "WHERE g.Id_Sucursala=? AND sg.Id_Valuta=?";
                double totalDisponibilSursa=0.0;
                try(PreparedStatement ps=conn.prepareStatement(sqlDisponibil))
                {
                    ps.setInt(1,idSucursalaSursa);
                    ps.setInt(2,idValuta);
                    try(ResultSet rs=ps.executeQuery())
                    {
                        if(rs.next())
                        {
                            totalDisponibilSursa=rs.getDouble("Total");
                        }
                    }
                }

                if(totalDisponibilSursa<sumaSolicitata)
                {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this,"Sucursala sursa nu are fonduri suficiente pentru acest transfer!\nDisponibil: "+String.format("%.2f",totalDisponibilSursa),"Fonduri insuficiente",JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double ramasDeScazut=sumaSolicitata;
                String sqlGhiseeSursa="SELECT sg.Id_Sold,sg.Suma_Disponibila "+
                        "FROM SOLD_GHISEU sg "+
                        "JOIN GHISEU g ON sg.Id_Ghiseu=g.Id_Ghiseu "+
                        "WHERE g.Id_Sucursala=? AND sg.Id_Valuta=? AND sg.Suma_Disponibila>0 "+
                        "ORDER BY sg.Suma_Disponibila DESC";
                try(PreparedStatement ps=conn.prepareStatement(sqlGhiseeSursa))
                {
                    ps.setInt(1,idSucursalaSursa);
                    ps.setInt(2,idValuta);
                    try(ResultSet rs=ps.executeQuery())
                    {
                        while(rs.next()&&ramasDeScazut>0)
                        {
                            int idSold=rs.getInt("Id_Sold");
                            double disp=rs.getDouble("Suma_Disponibila");
                            double deScazut=Math.min(disp,ramasDeScazut);

                            String sqlScade="UPDATE SOLD_GHISEU SET Suma_Disponibila=Suma_Disponibila-?,Data_Ultima_Actualizare=datetime('now','localtime') WHERE Id_Sold=?";
                            try(PreparedStatement psUp=conn.prepareStatement(sqlScade))
                            {
                                psUp.setDouble(1,deScazut);
                                psUp.setInt(2,idSold);
                                psUp.executeUpdate();
                            }
                            ramasDeScazut-=deScazut;
                        }
                    }
                }

                int idGhiseuDest=gasesteGhiseuDestinatie(conn,idSolicitant,idSucursalaDest);
                actualizeazaSoldGhiseu(conn,idGhiseuDest,idValuta,sumaSolicitata);

                String sqlAproba="UPDATE CERERE_TRANSFER_BANI_SUCURSALE SET Status='APROBAT' WHERE Id_Cerere=?";
                try(PreparedStatement ps=conn.prepareStatement(sqlAproba))
                {
                    ps.setInt(1,idCerere);
                    ps.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this,"Cererea #"+idCerere+" a fost aprobata si soldurile au fost actualizate!");
                incarcaTot();
            }
            catch(SQLException ex)
            {
                conn.rollback();
                throw ex;
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la procesarea cererii: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private int gasesteGhiseuDestinatie(Connection conn,int idSolicitant,int idSucursalaDest) throws SQLException
    {
        String sqlAngajat="SELECT g.Id_Ghiseu FROM ANGAJAT a JOIN GHISEU g ON a.Id_Ghiseu=g.Id_Ghiseu WHERE a.Id_Angajat=? AND g.Id_Sucursala=?";
        try(PreparedStatement ps=conn.prepareStatement(sqlAngajat))
        {
            ps.setInt(1,idSolicitant);
            ps.setInt(2,idSucursalaDest);
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    return rs.getInt("Id_Ghiseu");
                }
            }
        }

        String sqlPrimulGhiseu="SELECT Id_Ghiseu FROM GHISEU WHERE Id_Sucursala=? ORDER BY CASE Stare_Ghiseu WHEN 'ACTIV' THEN 1 ELSE 2 END,Numar_Ghiseu LIMIT 1";
        try(PreparedStatement ps=conn.prepareStatement(sqlPrimulGhiseu))
        {
            ps.setInt(1,idSucursalaDest);
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    return rs.getInt("Id_Ghiseu");
                }
            }
        }
        throw new SQLException("Sucursala destinatie nu are niciun ghiseu configurat.");
    }

    private void executaOperatiuneSeif()
    {
        String ghiseuLabel=(String)cmbGhiseu.getSelectedItem();
        String tipOperatie=(String)cmbTipOperatieSeif.getSelectedItem();
        String simbolValuta=(String)cmbValutaSeif.getSelectedItem();
        String textSuma=txtSumaSeif.getText().trim().replace(",",".");

        if(ghiseuLabel==null||simbolValuta==null||textSuma.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Completeaza toate campurile pentru operatiunea de seif!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        double suma;
        try
        {
            suma=Double.parseDouble(textSuma);
            if(suma<=0)
            {
                throw new NumberFormatException();
            }
        }
        catch(NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,"Introdu o suma valida mai mare ca 0!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idGhiseu=mapIdGhiseu.get(ghiseuLabel);
        int idValuta=mapIdValuta.get(simbolValuta);

        try(Connection conn=DatabaseConnection.getConnection())
        {
            conn.setAutoCommit(false);
            try
            {
                if("PREDARE".equals(tipOperatie))
                {
                    double soldCurent=obtineSoldGhiseu(conn,idGhiseu,idValuta);
                    if(soldCurent<suma)
                    {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this,"Sold insuficient la ghiseu pentru predare in seif!\nDisponibil: "+String.format("%.2f",soldCurent)+" "+simbolValuta,"Sold insuficient",JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    actualizeazaSoldGhiseu(conn,idGhiseu,idValuta,-suma);
                }
                else
                {
                    actualizeazaSoldGhiseu(conn,idGhiseu,idValuta,suma);
                }

                String sqlInsert="INSERT INTO ALIMENTARE_SEIF(Tip_Transfer,Suma_Transferata,Data_Ora,Id_Ghiseu,Id_Valuta,Id_Angajat) "+
                        "VALUES(?,?,datetime('now','localtime'),?,?,?)";
                try(PreparedStatement ps=conn.prepareStatement(sqlInsert))
                {
                    ps.setString(1,tipOperatie);
                    ps.setDouble(2,suma);
                    ps.setInt(3,idGhiseu);
                    ps.setInt(4,idValuta);
                    ps.setInt(5,idManager);
                    ps.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this,"Operatiunea de "+tipOperatie+" ("+String.format("%.2f",suma)+" "+simbolValuta+") a fost inregistrata!");
                txtSumaSeif.setText("");
                incarcaSolduriGhisee();
                incarcaIstoricSeif();
                actualizeazaSoldAfisatSeif();
            }
            catch(SQLException ex)
            {
                conn.rollback();
                throw ex;
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la operatiunea de seif: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private double obtineSoldGhiseu(Connection conn,int idGhiseuCautat,int idValutaCautata) throws SQLException
    {
        String sql="SELECT Suma_Disponibila FROM SOLD_GHISEU WHERE Id_Ghiseu=? AND Id_Valuta=?";
        try(PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idGhiseuCautat);
            ps.setInt(2,idValutaCautata);
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    return rs.getDouble("Suma_Disponibila");
                }
            }
        }
        return 0.0;
    }

    private void actualizeazaSoldGhiseu(Connection conn,int idGhiseuTarget,int idValutaTarget,double diferenta) throws SQLException
    {
        String sqlCheck="SELECT Id_Sold FROM SOLD_GHISEU WHERE Id_Ghiseu=? AND Id_Valuta=?";
        try(PreparedStatement psCheck=conn.prepareStatement(sqlCheck))
        {
            psCheck.setInt(1,idGhiseuTarget);
            psCheck.setInt(2,idValutaTarget);
            try(ResultSet rs=psCheck.executeQuery())
            {
                if(rs.next())
                {
                    String sqlUpdate="UPDATE SOLD_GHISEU SET Suma_Disponibila=Suma_Disponibila+?,Data_Ultima_Actualizare=datetime('now','localtime') WHERE Id_Ghiseu=? AND Id_Valuta=?";
                    try(PreparedStatement psUp=conn.prepareStatement(sqlUpdate))
                    {
                        psUp.setDouble(1,diferenta);
                        psUp.setInt(2,idGhiseuTarget);
                        psUp.setInt(3,idValutaTarget);
                        psUp.executeUpdate();
                    }
                }
                else
                {
                    String sqlInsert="INSERT INTO SOLD_GHISEU(Suma_Disponibila,Data_Ultima_Actualizare,Id_Ghiseu,Id_Valuta) VALUES(?,datetime('now','localtime'),?,?)";
                    try(PreparedStatement psIn=conn.prepareStatement(sqlInsert))
                    {
                        psIn.setDouble(1,diferenta);
                        psIn.setInt(2,idGhiseuTarget);
                        psIn.setInt(3,idValutaTarget);
                        psIn.executeUpdate();
                    }
                }
            }
        }
    }

    private void incarcaSolduriGhisee()
    {
        modelSolduriGhisee.setRowCount(0);
        String sql="SELECT s.Nume_Sucursala,g.Numar_Ghiseu,v.Simbol,sg.Suma_Disponibila,sg.Data_Ultima_Actualizare "+
                "FROM SOLD_GHISEU sg "+
                "JOIN GHISEU g ON sg.Id_Ghiseu=g.Id_Ghiseu "+
                "JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                "JOIN VALUTA v ON sg.Id_Valuta=v.Id_Valuta "+
                "ORDER BY s.Nume_Sucursala,g.Numar_Ghiseu,v.Id_Valuta";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())
        {
            while(rs.next())
            {
                String data=rs.getString("Data_Ultima_Actualizare");
                if(data!=null&&data.contains(" "))
                {
                    data=data.split(" ")[0];
                }
                modelSolduriGhisee.addRow(new Object[]{
                        rs.getString("Nume_Sucursala"),
                        "Ghiseu "+rs.getInt("Numar_Ghiseu"),
                        rs.getString("Simbol"),
                        String.format("%.2f",rs.getDouble("Suma_Disponibila")),
                        data
                });
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea soldurilor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaIstoricSeif()
    {
        modelIstoricSeif.setRowCount(0);
        String sql="SELECT als.Id_Alimentare,als.Data_Ora,als.Tip_Transfer,s.Nume_Sucursala,g.Numar_Ghiseu,"+
                "v.Simbol,als.Suma_Transferata,a.Nume||' '||a.Prenume AS Angajat "+
                "FROM ALIMENTARE_SEIF als "+
                "JOIN GHISEU g ON als.Id_Ghiseu=g.Id_Ghiseu "+
                "JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                "JOIN VALUTA v ON als.Id_Valuta=v.Id_Valuta "+
                "JOIN ANGAJAT a ON als.Id_Angajat=a.Id_Angajat "+
                "ORDER BY als.Data_Ora DESC";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())
        {
            while(rs.next())
            {
                modelIstoricSeif.addRow(new Object[]{
                        rs.getInt("Id_Alimentare"),
                        rs.getString("Data_Ora"),
                        rs.getString("Tip_Transfer"),
                        rs.getString("Nume_Sucursala"),
                        "Ghiseu "+rs.getInt("Numar_Ghiseu"),
                        rs.getString("Simbol"),
                        String.format("%.2f",rs.getDouble("Suma_Transferata")),
                        rs.getString("Angajat")
                });
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea istoricului de seif: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }
}