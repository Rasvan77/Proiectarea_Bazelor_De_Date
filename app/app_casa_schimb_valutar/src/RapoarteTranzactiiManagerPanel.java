import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RapoarteTranzactiiManagerPanel extends JPanel
{
    private static final Color BG_MAIN=new Color(24,26,32);
    private static final Color BG_CARD=new Color(34,37,46);
    private static final Color BG_INPUT=new Color(45,49,60);
    private static final Color TEXT_PRIMARY=new Color(240,242,245);
    private static final Color TEXT_MUTED=new Color(160,166,180);
    private static final Color ACCENT_BLUE=new Color(59,130,246);
    private static final Color ACCENT_GREEN=new Color(16,185,129);
    private static final Color ACCENT_AMBER=new Color(245,158,11);

    private JLabel lblNrTranzactii;
    private JLabel lblTotalCumparari;
    private JLabel lblTotalVanzari;
    private JLabel lblSoldRon;

    private JComboBox<String> cmbSucursala;
    private JComboBox<String> cmbTipOperatie;
    private JTextField txtCautare;

    private DefaultTableModel modelTranzactii;
    private JTable tblTranzactii;
    private DefaultTableModel modelDetalii;
    private DefaultTableModel modelRaportValute;
    private DefaultTableModel modelRaportCasieri;

    public RapoarteTranzactiiManagerPanel()
    {
        setLayout(new BorderLayout(12,12));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(15,15,15,15));

        add(createKpiPanel(),BorderLayout.NORTH);

        JTabbedPane tabs=new JTabbedPane();
        tabs.setBackground(BG_CARD);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.setFont(new Font("Segoe UI",Font.BOLD,13));

        tabs.addTab("Istoric Tranzacții",createTranzactiiTab());
        tabs.addTab("Rapoarte",createRapoarteTab());

        add(tabs,BorderLayout.CENTER);

        incarcaSucursale();
        reincarcaTot();
    }

    public void incarcaTot()
    {
        reincarcaTot();
    }

    public RapoarteTranzactiiManagerPanel(int idManager)
    {
        this();
    }

    private JPanel createKpiPanel()
    {
        JPanel panel=new JPanel(new GridLayout(1,4,12,0));
        panel.setBackground(BG_MAIN);

        lblNrTranzactii=new JLabel("0");
        lblTotalCumparari=new JLabel("0.00 RON");
        lblTotalVanzari=new JLabel("0.00 RON");
        lblSoldRon=new JLabel("0.00 RON");

        panel.add(buildCard("Total Tranzacții",lblNrTranzactii,ACCENT_BLUE));
        panel.add(buildCard("Total Cumpărări",lblTotalCumparari,ACCENT_GREEN));
        panel.add(buildCard("Total Vânzări",lblTotalVanzari,ACCENT_AMBER));
        panel.add(buildCard("Disponibil Total RON",lblSoldRon,TEXT_PRIMARY));

        return panel;
    }

    private JPanel buildCard(String titlu,JLabel valLabel,Color accent)
    {
        JPanel card=new JPanel(new BorderLayout(4,6));
        card.setBackground(BG_CARD);
        card.setBorder(new EmptyBorder(12,14,12,14));

        JLabel lblTitlu=new JLabel(titlu);
        lblTitlu.setForeground(TEXT_MUTED);
        lblTitlu.setFont(new Font("Segoe UI",Font.PLAIN,12));

        valLabel.setForeground(accent);
        valLabel.setFont(new Font("Segoe UI",Font.BOLD,18));

        card.add(lblTitlu,BorderLayout.NORTH);
        card.add(valLabel,BorderLayout.CENTER);
        return card;
    }

    private JPanel createTranzactiiTab()
    {
        JPanel container=new JPanel(new BorderLayout(10,10));
        container.setBackground(BG_MAIN);
        container.setBorder(new EmptyBorder(10,5,5,5));

        JPanel filterBar=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8));
        filterBar.setBackground(BG_CARD);

        cmbSucursala=new JComboBox<>();
        styleCombo(cmbSucursala);

        cmbTipOperatie=new JComboBox<>(new String[]{"TOATE","CUMPARARE","VANZARE"});
        styleCombo(cmbTipOperatie);

        txtCautare=new JTextField(16);
        txtCautare.setBackground(BG_INPUT);
        txtCautare.setForeground(TEXT_PRIMARY);
        txtCautare.setCaretColor(TEXT_PRIMARY);
        txtCautare.setBorder(BorderFactory.createEmptyBorder(5,8,5,8));

        JButton btnFiltreaza=createButton("Filtrează",ACCENT_BLUE);
        JButton btnReset=createButton("Reîncarcă",BG_INPUT);

        btnFiltreaza.addActionListener(e->incarcaTranzactii());
        btnReset.addActionListener(e->
        {
            cmbSucursala.setSelectedIndex(0);
            cmbTipOperatie.setSelectedIndex(0);
            txtCautare.setText("");
            reincarcaTot();
        });

        filterBar.add(createLabel("Sucursală:"));
        filterBar.add(cmbSucursala);
        filterBar.add(createLabel("Tip:"));
        filterBar.add(cmbTipOperatie);
        filterBar.add(createLabel("Client / Casier:"));
        filterBar.add(txtCautare);
        filterBar.add(btnFiltreaza);
        filterBar.add(btnReset);

        container.add(filterBar,BorderLayout.NORTH);

        modelTranzactii=new DefaultTableModel(
                new String[]{"ID","Data și Ora","Sucursală","Ghișeu","Operație","Client","Casier","Total (RON)"},0
        )
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        tblTranzactii=new JTable(modelTranzactii);
        styleTable(tblTranzactii);

        tblTranzactii.getSelectionModel().addListSelectionListener(e->
        {
            if(!e.getValueIsAdjusting()&&tblTranzactii.getSelectedRow()!=-1)
            {
                int idTranzactie=Integer.parseInt(modelTranzactii.getValueAt(tblTranzactii.getSelectedRow(),0).toString());
                incarcaDetaliiTranzactie(idTranzactie);
            }
        });

        modelDetalii=new DefaultTableModel(
                new String[]{"Simbol","Denumire Valută","Sumă Valută","Curs Aplicat","Valoare Calculată (RON)"},0
        )
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblDetalii=new JTable(modelDetalii);
        styleTable(tblDetalii);

        JPanel panelSus=new JPanel(new BorderLayout(4,4));
        panelSus.setBackground(BG_MAIN);
        panelSus.add(createSectionTitle("Lista Tranzacțiilor"),BorderLayout.NORTH);
        panelSus.add(new JScrollPane(tblTranzactii),BorderLayout.CENTER);

        JPanel panelJos=new JPanel(new BorderLayout(4,4));
        panelJos.setBackground(BG_MAIN);
        panelJos.add(createSectionTitle("Detalii Valute pentru Tranzacția Selectată"),BorderLayout.NORTH);
        panelJos.add(new JScrollPane(tblDetalii),BorderLayout.CENTER);

        JSplitPane splitPane=new JSplitPane(JSplitPane.VERTICAL_SPLIT,panelSus,panelJos);
        splitPane.setDividerLocation(260);
        splitPane.setBackground(BG_MAIN);
        splitPane.setBorder(null);

        container.add(splitPane,BorderLayout.CENTER);
        return container;
    }

    private JPanel createRapoarteTab()
    {
        JPanel container=new JPanel(new GridLayout(2,1,10,12));
        container.setBackground(BG_MAIN);
        container.setBorder(new EmptyBorder(10,5,5,5));

        modelRaportValute=new DefaultTableModel(
                new String[]{"Valută","Denumire","Nr. Operațiuni","Total Cumpărat","Total Vândut","Rulaj Total (RON)"},0
        )
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblValute=new JTable(modelRaportValute);
        styleTable(tblValute);

        JPanel panelValute=new JPanel(new BorderLayout(6,6));
        panelValute.setBackground(BG_MAIN);
        panelValute.add(createSectionTitle("Situație Rulaj pe Valute"),BorderLayout.NORTH);
        panelValute.add(new JScrollPane(tblValute),BorderLayout.CENTER);

        modelRaportCasieri=new DefaultTableModel(
                new String[]{"Sucursală","Casier","Nr. Tranzacții","Total Procesat (RON)","Medie / Tranzacție (RON)"},0
        )
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblCasieri=new JTable(modelRaportCasieri);
        styleTable(tblCasieri);

        JPanel panelCasieri=new JPanel(new BorderLayout(6,6));
        panelCasieri.setBackground(BG_MAIN);
        panelCasieri.add(createSectionTitle("Raport Activitate pe Sucursale și Casieri"),BorderLayout.NORTH);
        panelCasieri.add(new JScrollPane(tblCasieri),BorderLayout.CENTER);

        container.add(panelValute);
        container.add(panelCasieri);
        return container;
    }

    private void reincarcaTot()
    {
        incarcaTranzactii();
        incarcaSoldRon();
        incarcaRaportValute();
        incarcaRaportCasieri();
    }

    private void incarcaSucursale()
    {
        cmbSucursala.removeAllItems();
        cmbSucursala.addItem("Toate sucursalele");
        String sql="SELECT Nume_Sucursala FROM SUCURSALA ORDER BY Nume_Sucursala ASC";
        try(Connection conn=DatabaseConnection.getConnection();
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery(sql))
        {
            while(rs.next())
            {
                cmbSucursala.addItem(rs.getString("Nume_Sucursala"));
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la încărcarea sucursalelor: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaTranzactii()
    {
        modelTranzactii.setRowCount(0);
        modelDetalii.setRowCount(0);

        StringBuilder sql=new StringBuilder(
                "SELECT t.Id_Tranzactie,DATE_FORMAT(t.Data_Ora,'%Y-%m-%d %H:%i') AS DataOra,"+
                        "s.Nume_Sucursala,CONCAT('Ghișeu ',g.Numar_Ghiseu) AS Ghiseu,t.Tip_Operatie,"+
                        "CONCAT(c.Nume,' ',c.Prenume) AS Client,CONCAT(a.Nume,' ',a.Prenume) AS Casier,t.Suma_Totala "+
                        "FROM TRANZACTIE t "+
                        "JOIN GHISEU g ON t.Id_Ghiseu=g.Id_Ghiseu "+
                        "JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                        "JOIN CLIENT c ON t.Id_Client=c.Id_Client "+
                        "JOIN ANGAJAT a ON t.Id_Angajat=a.Id_Angajat "+
                        "WHERE 1=1 "
        );

        List<Object> params=new ArrayList<>();

        if(cmbSucursala.getSelectedIndex()>0)
        {
            sql.append("AND s.Nume_Sucursala=? ");
            params.add(cmbSucursala.getSelectedItem().toString());
        }
        if(cmbTipOperatie.getSelectedIndex()>0)
        {
            sql.append("AND t.Tip_Operatie=? ");
            params.add(cmbTipOperatie.getSelectedItem().toString());
        }
        String cautare=txtCautare.getText().trim();
        if(!cautare.isEmpty())
        {
            sql.append("AND (CONCAT(c.Nume,' ',c.Prenume) LIKE ? OR CONCAT(a.Nume,' ',a.Prenume) LIKE ?) ");
            params.add("%"+cautare+"%");
            params.add("%"+cautare+"%");
        }

        sql.append("ORDER BY t.Data_Ora DESC");

        int nr=0;
        double totalCump=0;
        double totalVanz=0;

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql.toString()))
        {
            for(int i=0; i<params.size(); i++)
            {
                ps.setObject(i+1,params.get(i));
            }
            try(ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    String tip=rs.getString("Tip_Operatie");
                    double suma=rs.getDouble("Suma_Totala");
                    nr++;
                    if("CUMPARARE".equals(tip))
                    {
                        totalCump+=suma;
                    }
                    else
                    {
                        totalVanz+=suma;
                    }
                    modelTranzactii.addRow(new Object[]{
                            rs.getInt("Id_Tranzactie"),
                            rs.getString("DataOra"),
                            rs.getString("Nume_Sucursala"),
                            rs.getString("Ghiseu"),
                            tip,
                            rs.getString("Client"),
                            rs.getString("Casier"),
                            String.format("%.2f",suma)
                    });
                }
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la încărcarea tranzacțiilor: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }

        lblNrTranzactii.setText(String.valueOf(nr));
        lblTotalCumparari.setText(String.format("%.2f RON",totalCump));
        lblTotalVanzari.setText(String.format("%.2f RON",totalVanz));
    }

    private void incarcaDetaliiTranzactie(int idTranzactie)
    {
        modelDetalii.setRowCount(0);
        String sql="SELECT v.Simbol,v.Denumire_Valuta,dt.Suma_Valuta,dt.Curs_Aplicant,dt.Valoare_Calculata "+
                "FROM DETALII_TRANZACTIE dt "+
                "JOIN VALUTA v ON dt.Id_Valuta=v.Id_Valuta "+
                "WHERE dt.Id_Tranzactie=?";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idTranzactie);
            try(ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    modelDetalii.addRow(new Object[]{
                            rs.getString("Simbol"),
                            rs.getString("Denumire_Valuta"),
                            String.format("%.2f",rs.getDouble("Suma_Valuta")),
                            String.format("%.4f",rs.getDouble("Curs_Aplicant")),
                            String.format("%.2f",rs.getDouble("Valoare_Calculata"))
                    });
                }
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la detalii tranzacție: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaSoldRon()
    {
        String sql="SELECT COALESCE(SUM(sg.Suma_Disponibila),0) AS TotalRon "+
                "FROM SOLD_GHISEU sg JOIN VALUTA v ON sg.Id_Valuta=v.Id_Valuta "+
                "WHERE v.Simbol='RON'";
        try(Connection conn=DatabaseConnection.getConnection();
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery(sql))
        {
            if(rs.next())
            {
                lblSoldRon.setText(String.format("%.2f RON",rs.getDouble("TotalRon")));
            }
        }
        catch(SQLException e)
        {
            lblSoldRon.setText("N/A");
        }
    }

    private void incarcaRaportValute()
    {
        modelRaportValute.setRowCount(0);
        String sql="SELECT v.Simbol,v.Denumire_Valuta,COUNT(dt.Id_Detalii) AS NrOp,"+
                "COALESCE(SUM(CASE WHEN t.Tip_Operatie='CUMPARARE' THEN dt.Suma_Valuta ELSE 0 END),0) AS TotCump,"+
                "COALESCE(SUM(CASE WHEN t.Tip_Operatie='VANZARE' THEN dt.Suma_Valuta ELSE 0 END),0) AS TotVanz,"+
                "COALESCE(SUM(dt.Valoare_Calculata),0) AS RulajRon "+
                "FROM VALUTA v "+
                "LEFT JOIN DETALII_TRANZACTIE dt ON v.Id_Valuta=dt.Id_Valuta "+
                "LEFT JOIN TRANZACTIE t ON dt.Id_Tranzactie=t.Id_Tranzactie "+
                "WHERE v.Simbol<>'RON' "+
                "GROUP BY v.Id_Valuta,v.Simbol,v.Denumire_Valuta "+
                "ORDER BY RulajRon DESC";
        try(Connection conn=DatabaseConnection.getConnection();
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery(sql))
        {
            while(rs.next())
            {
                modelRaportValute.addRow(new Object[]{
                        rs.getString("Simbol"),
                        rs.getString("Denumire_Valuta"),
                        rs.getInt("NrOp"),
                        String.format("%.2f",rs.getDouble("TotCump")),
                        String.format("%.2f",rs.getDouble("TotVanz")),
                        String.format("%.2f",rs.getDouble("RulajRon"))
                });
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la raportul pe valute: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaRaportCasieri()
    {
        modelRaportCasieri.setRowCount(0);
        String sql="SELECT s.Nume_Sucursala,CONCAT(a.Nume,' ',a.Prenume) AS Casier,"+
                "COUNT(t.Id_Tranzactie) AS NrTr,"+
                "COALESCE(SUM(t.Suma_Totala),0) AS TotalRon,"+
                "COALESCE(ROUND(AVG(t.Suma_Totala),2),0) AS MedieRon "+
                "FROM ANGAJAT a "+
                "JOIN GHISEU g ON a.Id_Ghiseu=g.Id_Ghiseu "+
                "JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                "LEFT JOIN TRANZACTIE t ON a.Id_Angajat=t.Id_Angajat "+
                "WHERE a.Functie='Casier' "+
                "GROUP BY s.Nume_Sucursala,a.Id_Angajat,a.Nume,a.Prenume "+
                "ORDER BY TotalRon DESC";
        try(Connection conn=DatabaseConnection.getConnection();
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery(sql))
        {
            while(rs.next())
            {
                modelRaportCasieri.addRow(new Object[]{
                        rs.getString("Nume_Sucursala"),
                        rs.getString("Casier"),
                        rs.getInt("NrTr"),
                        String.format("%.2f",rs.getDouble("TotalRon")),
                        String.format("%.2f",rs.getDouble("MedieRon"))
                });
            }
        }
        catch(SQLException e)
        {
            JOptionPane.showMessageDialog(this,"Eroare la raportul pe casieri: "+e.getMessage(),"Eroare",JOptionPane.ERROR_MESSAGE);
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

    private void styleCombo(JComboBox<String> cmb)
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
        btn.setBorder(new EmptyBorder(6,14,6,14));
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