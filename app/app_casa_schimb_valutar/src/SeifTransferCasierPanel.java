import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SeifTransferCasierPanel extends JPanel
{
    private static final Color BG_MAIN=new Color(24,26,32);
    private static final Color BG_CARD=new Color(34,37,46);
    private static final Color BG_INPUT=new Color(45,49,60);
    private static final Color TEXT_PRIMARY=new Color(240,242,245);
    private static final Color TEXT_MUTED=new Color(160,166,180);
    private static final Color ACCENT_BLUE=new Color(59,130,246);
    private static final Color ACCENT_GREEN=new Color(16,185,129);
    private static final Color ACCENT_AMBER=new Color(245,158,11);
    private static final Color ACCENT_RED=new Color(239,68,68);

    private int idAngajat;
    private int idGhiseu;
    private int idSucursalaDestinatie;
    private String numeSucursalaDestinatie="";
    private int numarGhiseu;

    private JLabel lblLocatieGhiseu;
    private JLabel lblSucursalaDest;
    private DefaultTableModel modelSolduri;

    private JComboBox<ComboItem> cmbSucursalaSursa;
    private JComboBox<ComboItem> cmbValutaCerere;
    private JTextField txtSumaCerere;
    private DefaultTableModel modelCereri;

    private JComboBox<String> cmbTipOperatieSeif;
    private JComboBox<ComboItem> cmbValutaSeif;
    private JTextField txtSumaSeif;
    private DefaultTableModel modelIstoricSeif;

    private static class ComboItem
    {
        private int id;
        private String label;

        public ComboItem(int id,String label)
        {
            this.id=id;
            this.label=label;
        }

        public int getId()
        {
            return id;
        }

        @Override
        public String toString()
        {
            return label;
        }
    }

    public SeifTransferCasierPanel(int idAngajat)
    {
        this(idAngajat,0);
    }

    public SeifTransferCasierPanel(int idAngajat,int idGhiseuParam)
    {
        this.idAngajat=idAngajat;
        this.idGhiseu=idGhiseuParam;

        setLayout(new BorderLayout(12,12));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(15,15,15,15));

        incarcaDateGhiseu();

        add(createTopSoldPanel(),BorderLayout.NORTH);

        JTabbedPane tabs=new JTabbedPane();
        tabs.setBackground(BG_CARD);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.setFont(new Font("Segoe UI",Font.BOLD,13));

        tabs.addTab("Cerere Transfer Bani (Seif / Sucursale)",createCerereTransferTab());
        tabs.addTab("Alimentare / Predare Seif Ghișeu",createOperatiuniSeifTab());

        add(tabs,BorderLayout.CENTER);

        incarcaTot();
    }

    public void incarcaTot()
    {
        incarcaDateGhiseu();
        incarcaSolduriGhiseu();
        incarcaSucursaleSursa();
        incarcaValute();
        incarcaCereriTransfer();
        incarcaIstoricSeif();
    }

    private void incarcaDateGhiseu()
    {
        String sql;
        if(idGhiseu>0)
        {
            sql="SELECT g.Id_Ghiseu,g.Numar_Ghiseu,s.Id_Sucursala,s.Nume_Sucursala "+
                    "FROM GHISEU g JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                    "WHERE g.Id_Ghiseu=?";
        }
        else
        {
            sql="SELECT a.Id_Ghiseu,g.Numar_Ghiseu,s.Id_Sucursala,s.Nume_Sucursala "+
                    "FROM ANGAJAT a "+
                    "LEFT JOIN GHISEU g ON a.Id_Ghiseu=g.Id_Ghiseu "+
                    "LEFT JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                    "WHERE a.Id_Angajat=?";
        }

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idGhiseu>0?idGhiseu:idAngajat);
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    idGhiseu=rs.getInt("Id_Ghiseu");
                    numarGhiseu=rs.getInt("Numar_Ghiseu");
                    idSucursalaDestinatie=rs.getInt("Id_Sucursala");
                    numeSucursalaDestinatie=rs.getString("Nume_Sucursala");
                }
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la identificarea ghișeului: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }

        if(lblLocatieGhiseu!=null)
        {
            if(idGhiseu>0&&numeSucursalaDestinatie!=null)
            {
                lblLocatieGhiseu.setText("Sold Curent — "+numeSucursalaDestinatie+" | Ghișeu "+numarGhiseu);
            }
            else
            {
                lblLocatieGhiseu.setText("Sold Curent — Ghișeu nealocat");
            }
        }
        if(lblSucursalaDest!=null)
        {
            lblSucursalaDest.setText(numeSucursalaDestinatie!=null?numeSucursalaDestinatie:"Nealocată");
        }
    }

    private JPanel createTopSoldPanel()
    {
        JPanel panel=new JPanel(new BorderLayout(8,8));
        panel.setBackground(BG_CARD);
        panel.setBorder(new EmptyBorder(10,12,10,12));

        JPanel header=new JPanel(new BorderLayout());
        header.setOpaque(false);

        lblLocatieGhiseu=new JLabel("Sold Curent Ghișeu");
        lblLocatieGhiseu.setForeground(TEXT_PRIMARY);
        lblLocatieGhiseu.setFont(new Font("Segoe UI",Font.BOLD,14));

        JButton btnRefresh=createButton("Actualizează Datele",ACCENT_BLUE);
        btnRefresh.addActionListener(e->incarcaTot());

        header.add(lblLocatieGhiseu,BorderLayout.WEST);
        header.add(btnRefresh,BorderLayout.EAST);

        modelSolduri=new DefaultTableModel(
                new String[]{"Simbol","Denumire Valută","Suma Disponibilă în Ghișeu","Ultima Actualizare"},0
        )
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblSolduri=new JTable(modelSolduri);
        styleTable(tblSolduri);

        JScrollPane scroll=new JScrollPane(tblSolduri);
        scroll.setPreferredSize(new Dimension(0,115));

        panel.add(header,BorderLayout.NORTH);
        panel.add(scroll,BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCerereTransferTab()
    {
        JPanel container=new JPanel(new BorderLayout(10,10));
        container.setBackground(BG_MAIN);
        container.setBorder(new EmptyBorder(10,5,5,5));

        JPanel formPanel=new JPanel(new GridBagLayout());
        formPanel.setBackground(BG_CARD);
        formPanel.setBorder(new EmptyBorder(12,14,12,14));

        GridBagConstraints gbc=new GridBagConstraints();
        gbc.insets=new Insets(6,8,6,8);
        gbc.fill=GridBagConstraints.HORIZONTAL;

        lblSucursalaDest=new JLabel(numeSucursalaDestinatie!=null?numeSucursalaDestinatie:"");
        lblSucursalaDest.setForeground(ACCENT_GREEN);
        lblSucursalaDest.setFont(new Font("Segoe UI",Font.BOLD,13));

        cmbSucursalaSursa=new JComboBox<>();
        styleCombo(cmbSucursalaSursa);

        cmbValutaCerere=new JComboBox<>();
        styleCombo(cmbValutaCerere);

        txtSumaCerere=createTextField(12);

        JButton btnTrimiteCerere=createButton("Trimite Cerere Transfer",ACCENT_AMBER);
        btnTrimiteCerere.setForeground(Color.BLACK);
        btnTrimiteCerere.addActionListener(e->trimiteCerereTransfer());

        gbc.gridx=0;
        gbc.gridy=0;
        formPanel.add(createLabel("Sucursală Destinație:"),gbc);

        gbc.gridx=1;
        formPanel.add(lblSucursalaDest,gbc);

        gbc.gridx=2;
        formPanel.add(createLabel("Sucursală Sursă:"),gbc);

        gbc.gridx=3;
        formPanel.add(cmbSucursalaSursa,gbc);

        gbc.gridx=0;
        gbc.gridy=1;
        formPanel.add(createLabel("Valută Solicitată:"),gbc);

        gbc.gridx=1;
        formPanel.add(cmbValutaCerere,gbc);

        gbc.gridx=2;
        formPanel.add(createLabel("Sumă Solicitată:"),gbc);

        gbc.gridx=3;
        formPanel.add(txtSumaCerere,gbc);

        gbc.gridx=4;
        formPanel.add(btnTrimiteCerere,gbc);

        container.add(formPanel,BorderLayout.NORTH);

        modelCereri=new DefaultTableModel(
                new String[]{"ID Cerere","Data și Ora","Sucursală Sursă","Sucursală Destinație","Valută","Sumă Solicitată","Status","Solicitant"},0
        )
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblCereri=new JTable(modelCereri);
        styleTable(tblCereri);
        tblCereri.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

        JPanel tablePanel=new JPanel(new BorderLayout(6,6));
        tablePanel.setBackground(BG_MAIN);
        tablePanel.add(createSectionTitle("Cererile de Transfer ale Sucursalei"),BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(tblCereri),BorderLayout.CENTER);

        container.add(tablePanel,BorderLayout.CENTER);
        return container;
    }

    private JPanel createOperatiuniSeifTab()
    {
        JPanel container=new JPanel(new BorderLayout(10,10));
        container.setBackground(BG_MAIN);
        container.setBorder(new EmptyBorder(10,5,5,5));

        JPanel formPanel=new JPanel(new FlowLayout(FlowLayout.LEFT,12,10));
        formPanel.setBackground(BG_CARD);

        cmbTipOperatieSeif=new JComboBox<>(new String[]{"ALIMENTARE","PREDARE"});
        styleCombo(cmbTipOperatieSeif);

        cmbValutaSeif=new JComboBox<>();
        styleCombo(cmbValutaSeif);

        txtSumaSeif=createTextField(12);

        JButton btnExecutaSeif=createButton("Înregistrează Operațiune Seif",ACCENT_GREEN);
        btnExecutaSeif.addActionListener(e->executaOperatiuneSeif());

        formPanel.add(createLabel("Tip Operațiune:"));
        formPanel.add(cmbTipOperatieSeif);
        formPanel.add(createLabel("Valută:"));
        formPanel.add(cmbValutaSeif);
        formPanel.add(createLabel("Sumă:"));
        formPanel.add(txtSumaSeif);
        formPanel.add(btnExecutaSeif);

        container.add(formPanel,BorderLayout.NORTH);

        modelIstoricSeif=new DefaultTableModel(
                new String[]{"ID","Data și Ora","Tip Transfer","Valută","Sumă Transferată","Casier"},0
        )
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblSeif=new JTable(modelIstoricSeif);
        styleTable(tblSeif);

        JPanel tablePanel=new JPanel(new BorderLayout(6,6));
        tablePanel.setBackground(BG_MAIN);
        tablePanel.add(createSectionTitle("Istoric Alimentări și Predări Seif pentru Ghișeul Curent"),BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(tblSeif),BorderLayout.CENTER);

        container.add(tablePanel,BorderLayout.CENTER);
        return container;
    }

    private void incarcaSolduriGhiseu()
    {
        modelSolduri.setRowCount(0);
        if(idGhiseu<=0)
        {
            return;
        }
        String sql="SELECT v.Simbol,v.Denumire_Valuta,sg.Suma_Disponibila,"+
                "DATE_FORMAT(sg.Data_Ultima_Actualizare,'%Y-%m-%d %H:%i') AS DataAct "+
                "FROM SOLD_GHISEU sg "+
                "JOIN VALUTA v ON sg.Id_Valuta=v.Id_Valuta "+
                "WHERE sg.Id_Ghiseu=? "+
                "ORDER BY v.Id_Valuta ASC";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idGhiseu);
            try(ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    modelSolduri.addRow(new Object[]{
                            rs.getString("Simbol"),
                            rs.getString("Denumire_Valuta"),
                            String.format("%.2f",rs.getDouble("Suma_Disponibila")),
                            rs.getString("DataAct")
                    });
                }
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la încărcarea soldului ghișeului: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaSucursaleSursa()
    {
        cmbSucursalaSursa.removeAllItems();
        String sql="SELECT Id_Sucursala,Nume_Sucursala FROM SUCURSALA ORDER BY Id_Sucursala ASC";
        try(Connection conn=DatabaseConnection.getConnection();
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery(sql))
        {
            while(rs.next())
            {
                int idSuc=rs.getInt("Id_Sucursala");
                String nume=rs.getString("Nume_Sucursala");
                if(idSuc==idSucursalaDestinatie)
                {
                    cmbSucursalaSursa.addItem(new ComboItem(idSuc,nume+" (Seif Propriu)"));
                }
                else
                {
                    cmbSucursalaSursa.addItem(new ComboItem(idSuc,nume));
                }
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la încărcarea sucursalelor: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaValute()
    {
        cmbValutaCerere.removeAllItems();
        cmbValutaSeif.removeAllItems();
        String sql="SELECT Id_Valuta,Simbol,Denumire_Valuta FROM VALUTA ORDER BY Id_Valuta ASC";
        try(Connection conn=DatabaseConnection.getConnection();
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery(sql))
        {
            while(rs.next())
            {
                int idVal=rs.getInt("Id_Valuta");
                String label=rs.getString("Simbol")+" - "+rs.getString("Denumire_Valuta");
                cmbValutaCerere.addItem(new ComboItem(idVal,label));
                cmbValutaSeif.addItem(new ComboItem(idVal,label));
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la încărcarea valutelor: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaCereriTransfer()
    {
        modelCereri.setRowCount(0);
        String sql="SELECT c.Id_Cerere,DATE_FORMAT(c.Data_Ora_Cerere,'%Y-%m-%d %H:%i') AS DataCerere,"+
                "ss.Nume_Sucursala AS Sursa,sd.Nume_Sucursala AS Destinatie,"+
                "v.Simbol,c.Suma_Solicitata,c.Status,"+
                "CONCAT(a.Nume,' ',a.Prenume) AS Solicitant "+
                "FROM CERERE_TRANSFER_BANI_SUCURSALE c "+
                "JOIN SUCURSALA ss ON c.Id_Sucursala_Sursa=ss.Id_Sucursala "+
                "JOIN SUCURSALA sd ON c.Id_Sucursala_Destinatie=sd.Id_Sucursala "+
                "JOIN VALUTA v ON c.Id_Valuta=v.Id_Valuta "+
                "JOIN ANGAJAT a ON c.Id_Angajat_Solicitant=a.Id_Angajat "+
                "WHERE c.Id_Sucursala_Destinatie=? OR c.Id_Angajat_Solicitant=? "+
                "ORDER BY c.Data_Ora_Cerere DESC";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idSucursalaDestinatie);
            ps.setInt(2,idAngajat);
            try(ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    modelCereri.addRow(new Object[]{
                            rs.getInt("Id_Cerere"),
                            rs.getString("DataCerere"),
                            rs.getString("Sursa"),
                            rs.getString("Destinatie"),
                            rs.getString("Simbol"),
                            String.format("%.2f",rs.getDouble("Suma_Solicitata")),
                            rs.getString("Status"),
                            rs.getString("Solicitant")
                    });
                }
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la încărcarea cererilor de transfer: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaIstoricSeif()
    {
        modelIstoricSeif.setRowCount(0);
        if(idGhiseu<=0)
        {
            return;
        }
        String sql="SELECT als.Id_Alimentare,DATE_FORMAT(als.Data_Ora,'%Y-%m-%d %H:%i') AS DataOp,"+
                "als.Tip_Transfer,v.Simbol,als.Suma_Transferata,"+
                "CONCAT(a.Nume,' ',a.Prenume) AS Casier "+
                "FROM ALIMENTARE_SEIF als "+
                "JOIN VALUTA v ON als.Id_Valuta=v.Id_Valuta "+
                "JOIN ANGAJAT a ON als.Id_Angajat=a.Id_Angajat "+
                "WHERE als.Id_Ghiseu=? "+
                "ORDER BY als.Data_Ora DESC";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idGhiseu);
            try(ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    modelIstoricSeif.addRow(new Object[]{
                            rs.getInt("Id_Alimentare"),
                            rs.getString("DataOp"),
                            rs.getString("Tip_Transfer"),
                            rs.getString("Simbol"),
                            String.format("%.2f",rs.getDouble("Suma_Transferata")),
                            rs.getString("Casier")
                    });
                }
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la încărcarea istoricului seif: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void trimiteCerereTransfer()
    {
        if(idSucursalaDestinatie<=0)
        {
            JOptionPane.showMessageDialog(this,"Nu aveți un ghișeu/sucursală alocată!","Atenție",JOptionPane.WARNING_MESSAGE);
            return;
        }

        ComboItem sucursalaSursa=(ComboItem)cmbSucursalaSursa.getSelectedItem();
        ComboItem valuta=(ComboItem)cmbValutaCerere.getSelectedItem();
        if(sucursalaSursa==null||valuta==null)
        {
            return;
        }

        double suma;
        try
        {
            suma=Double.parseDouble(txtSumaCerere.getText().trim().replace(",","."));
            if(suma<=0)
            {
                throw new NumberFormatException();
            }
        }
        catch(NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this,"Introduceți o sumă validă mai mare decât 0!","Date invalide",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql="INSERT INTO CERERE_TRANSFER_BANI_SUCURSALE"+
                "(Status,Suma_Solicitata,Id_Sucursala_Sursa,Id_Sucursala_Destinatie,Id_Valuta,Id_Angajat_Solicitant) "+
                "VALUES('IN_ASTEPTARE',?,?,?,?,?)";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setDouble(1,suma);
            ps.setInt(2,sucursalaSursa.getId());
            ps.setInt(3,idSucursalaDestinatie);
            ps.setInt(4,valuta.getId());
            ps.setInt(5,idAngajat);
            ps.executeUpdate();

            txtSumaCerere.setText("");
            incarcaCereriTransfer();
            JOptionPane.showMessageDialog(this,"Cererea de transfer a fost trimisă cu statusul IN_ASTEPTARE către manager!","Succes",JOptionPane.INFORMATION_MESSAGE);
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la trimiterea cererii: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void executaOperatiuneSeif()
    {
        if(idGhiseu<=0)
        {
            JOptionPane.showMessageDialog(this,"Nu aveți un ghișeu alocat!","Atenție",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tip=cmbTipOperatieSeif.getSelectedItem().toString();
        ComboItem valuta=(ComboItem)cmbValutaSeif.getSelectedItem();
        if(valuta==null)
        {
            return;
        }

        double suma;
        try
        {
            suma=Double.parseDouble(txtSumaSeif.getText().trim().replace(",","."));
            if(suma<=0)
            {
                throw new NumberFormatException();
            }
        }
        catch(NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this,"Introduceți o sumă validă mai mare decât 0!","Date invalide",JOptionPane.WARNING_MESSAGE);
            return;
        }

        try(Connection conn=DatabaseConnection.getConnection())
        {
            conn.setAutoCommit(false);
            try
            {
                double soldCurent=0;
                boolean existaSold=false;

                String sqlCheck="SELECT Suma_Disponibila FROM SOLD_GHISEU WHERE Id_Ghiseu=? AND Id_Valuta=?";
                try(PreparedStatement psCheck=conn.prepareStatement(sqlCheck))
                {
                    psCheck.setInt(1,idGhiseu);
                    psCheck.setInt(2,valuta.getId());
                    try(ResultSet rs=psCheck.executeQuery())
                    {
                        if(rs.next())
                        {
                            existaSold=true;
                            soldCurent=rs.getDouble("Suma_Disponibila");
                        }
                    }
                }

                if("PREDARE".equals(tip))
                {
                    if(!existaSold||soldCurent<suma)
                    {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this,"Fonduri insuficiente în ghișeu pentru predarea către seif!","Sold insuficient",JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    String sqlUpdate="UPDATE SOLD_GHISEU SET Suma_Disponibila=Suma_Disponibila-?,Data_Ultima_Actualizare=NOW() WHERE Id_Ghiseu=? AND Id_Valuta=?";
                    try(PreparedStatement psUpd=conn.prepareStatement(sqlUpdate))
                    {
                        psUpd.setDouble(1,suma);
                        psUpd.setInt(2,idGhiseu);
                        psUpd.setInt(3,valuta.getId());
                        psUpd.executeUpdate();
                    }
                }
                else
                {
                    if(existaSold)
                    {
                        String sqlUpdate="UPDATE SOLD_GHISEU SET Suma_Disponibila=Suma_Disponibila+?,Data_Ultima_Actualizare=NOW() WHERE Id_Ghiseu=? AND Id_Valuta=?";
                        try(PreparedStatement psUpd=conn.prepareStatement(sqlUpdate))
                        {
                            psUpd.setDouble(1,suma);
                            psUpd.setInt(2,idGhiseu);
                            psUpd.setInt(3,valuta.getId());
                            psUpd.executeUpdate();
                        }
                    }
                    else
                    {
                        String sqlInsertSold="INSERT INTO SOLD_GHISEU(Suma_Disponibila,Data_Ultima_Actualizare,Id_Ghiseu,Id_Valuta) VALUES(?,NOW(),?,?)";
                        try(PreparedStatement psInsSold=conn.prepareStatement(sqlInsertSold))
                        {
                            psInsSold.setDouble(1,suma);
                            psInsSold.setInt(2,idGhiseu);
                            psInsSold.setInt(3,valuta.getId());
                            psInsSold.executeUpdate();
                        }
                    }
                }

                String sqlInsertSeif="INSERT INTO ALIMENTARE_SEIF(Tip_Transfer,Suma_Transferata,Id_Ghiseu,Id_Valuta,Id_Angajat) VALUES(?,?,?,?,?)";
                try(PreparedStatement psSeif=conn.prepareStatement(sqlInsertSeif))
                {
                    psSeif.setString(1,tip);
                    psSeif.setDouble(2,suma);
                    psSeif.setInt(3,idGhiseu);
                    psSeif.setInt(4,valuta.getId());
                    psSeif.setInt(5,idAngajat);
                    psSeif.executeUpdate();
                }

                conn.commit();
                txtSumaSeif.setText("");
                incarcaSolduriGhiseu();
                incarcaIstoricSeif();
                JOptionPane.showMessageDialog(this,"Operațiunea de "+tip+" a fost înregistrată și soldul a fost actualizat!","Succes",JOptionPane.INFORMATION_MESSAGE);
            }
            catch(SQLException ex)
            {
                conn.rollback();
                throw ex;
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la operațiunea de seif: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer
    {
        @Override
        public Component getTableCellRendererComponent(JTable table,Object value,boolean isSelected,boolean hasFocus,int row,int column)
        {
            Component c=super.getTableCellRendererComponent(table,value,isSelected,hasFocus,row,column);
            if(!isSelected&&value!=null)
            {
                String status=value.toString();
                if("IN_ASTEPTARE".equals(status))
                {
                    c.setForeground(ACCENT_AMBER);
                }
                else if("APROBAT".equals(status))
                {
                    c.setForeground(ACCENT_GREEN);
                }
                else if("RESPINS".equals(status))
                {
                    c.setForeground(ACCENT_RED);
                }
                else
                {
                    c.setForeground(TEXT_PRIMARY);
                }
            }
            setFont(getFont().deriveFont(Font.BOLD));
            return c;
        }
    }

    private JLabel createLabel(String text)
    {
        JLabel lbl=new JLabel(text);
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setFont(new Font("Segoe UI",Font.PLAIN,13));
        return lbl;
    }

    private JLabel createSectionTitle(String text)
    {
        JLabel lbl=new JLabel(text);
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("Segoe UI",Font.BOLD,13));
        return lbl;
    }

    private JTextField createTextField(int cols)
    {
        JTextField txt=new JTextField(cols);
        txt.setBackground(BG_INPUT);
        txt.setForeground(TEXT_PRIMARY);
        txt.setCaretColor(TEXT_PRIMARY);
        txt.setBorder(BorderFactory.createEmptyBorder(5,8,5,8));
        txt.setFont(new Font("Segoe UI",Font.PLAIN,13));
        return txt;
    }

    private void styleCombo(JComboBox<?> cmb)
    {
        cmb.setBackground(BG_INPUT);
        cmb.setForeground(TEXT_PRIMARY);
        cmb.setFont(new Font("Segoe UI",Font.PLAIN,13));
    }

    private JButton createButton(String text,Color bg)
    {
        JButton btn=new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI",Font.BOLD,12));
        btn.setBorder(new EmptyBorder(7,14,7,14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table)
    {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(55,60,75));
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI",Font.PLAIN,13));
        table.setSelectionBackground(ACCENT_BLUE);
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setBackground(BG_INPUT);
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
    }
}