import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class CursuriManagerPanel extends JPanel
{
    private int idManager;

    private JComboBox<String> cmbValutaCurs;
    private JTextField txtCursCumparare;
    private JTextField txtCursVanzare;
    private JTextField txtCursBnr;
    private JComboBox<String> cmbFiltruCursuri;
    private DefaultTableModel modelCursuri;
    private JTable tblCursuri;

    private JTextField txtSimbolValuta;
    private JTextField txtDenumireValuta;
    private JTextField txtTaraOrigine;
    private DefaultTableModel modelValute;
    private JTable tblValute;

    private JComboBox<String> cmbValutaDiscount;
    private JTextField txtSumaMinima;
    private JTextField txtSumaMaxima;
    private JTextField txtProcentDiscount;
    private JCheckBox chkAprobareManager;
    private DefaultTableModel modelDiscount;
    private JTable tblDiscount;

    private Map<String,Integer> mapValuteFaraRon=new HashMap<>();
    private Map<String,Integer> mapToateValutele=new HashMap<>();

    public CursuriManagerPanel(int idManager)
    {
        this.idManager=idManager;

        setLayout(new BorderLayout(15,15));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JTabbedPane tabbedPane=new JTabbedPane();
        tabbedPane.addTab("Cursuri Valutare",creeazaTabCursuri());
        tabbedPane.addTab("Valute & Praguri Discount",creeazaTabValuteDiscount());

        add(tabbedPane,BorderLayout.CENTER);
        incarcaTot();
    }

    private JPanel creeazaTabCursuri()
    {
        JPanel panel=new JPanel(new BorderLayout(15,15));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel splitPanel=new JPanel(new GridBagLayout());
        GridBagConstraints mainGbc=new GridBagConstraints();
        mainGbc.fill=GridBagConstraints.BOTH;
        mainGbc.weighty=1.0;

        JPanel formPanel=new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Administrare Curs Valutar"));
        GridBagConstraints gbc=new GridBagConstraints();
        gbc.insets=new Insets(8,8,8,8);
        gbc.fill=GridBagConstraints.HORIZONTAL;

        gbc.gridx=0;
        gbc.gridy=0;
        formPanel.add(new JLabel("Valuta:"),gbc);

        cmbValutaCurs=new JComboBox<>();
        gbc.gridx=1;
        formPanel.add(cmbValutaCurs,gbc);

        gbc.gridx=0;
        gbc.gridy=1;
        formPanel.add(new JLabel("Curs Cumparare (RON):"),gbc);

        txtCursCumparare=new JTextField(14);
        gbc.gridx=1;
        formPanel.add(txtCursCumparare,gbc);

        gbc.gridx=0;
        gbc.gridy=2;
        formPanel.add(new JLabel("Curs Vanzare (RON):"),gbc);

        txtCursVanzare=new JTextField(14);
        gbc.gridx=1;
        formPanel.add(txtCursVanzare,gbc);

        gbc.gridx=0;
        gbc.gridy=3;
        formPanel.add(new JLabel("Curs BNR (optional):"),gbc);

        txtCursBnr=new JTextField(14);
        gbc.gridx=1;
        formPanel.add(txtCursBnr,gbc);

        JButton btnAdauga=new JButton("Adauga Curs Nou");
        btnAdauga.setBackground(new Color(16,185,129));
        gbc.gridx=1;
        gbc.gridy=4;
        formPanel.add(btnAdauga,gbc);

        JButton btnModifica=new JButton("Modifica Curs Selectat");
        btnModifica.setBackground(new Color(37,99,235));
        gbc.gridx=1;
        gbc.gridy=5;
        formPanel.add(btnModifica,gbc);

        JButton btnSterge=new JButton("Sterge Curs Selectat");
        btnSterge.setBackground(new Color(220,38,38));
        gbc.gridx=1;
        gbc.gridy=6;
        formPanel.add(btnSterge,gbc);

        JButton btnCurata=new JButton("Goleste Campuri");
        gbc.gridx=1;
        gbc.gridy=7;
        formPanel.add(btnCurata,gbc);

        JPanel tablePanel=new JPanel(new BorderLayout(10,10));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Lista Cursuri Valutare"));

        JPanel filterBar=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        filterBar.add(new JLabel("Afisare:"));
        cmbFiltruCursuri=new JComboBox<>(new String[]{"Doar cursurile active","Toate inregistrarile"});
        JButton btnRefreshCursuri=new JButton("Actualizeaza");
        filterBar.add(cmbFiltruCursuri);
        filterBar.add(btnRefreshCursuri);
        tablePanel.add(filterBar,BorderLayout.NORTH);

        String[] colCursuri={"ID","Simbol","Valuta","Cumparare","Vanzare","Curs BNR","Data Ora","Actualizat de"};
        modelCursuri=new DefaultTableModel(colCursuri,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        tblCursuri=new JTable(modelCursuri);
        tblCursuri.setRowHeight(28);
        tblCursuri.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCursuri.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblCursuri.getColumnModel().getColumn(1).setPreferredWidth(65);
        tblCursuri.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblCursuri.getColumnModel().getColumn(3).setPreferredWidth(85);
        tblCursuri.getColumnModel().getColumn(4).setPreferredWidth(85);
        tblCursuri.getColumnModel().getColumn(5).setPreferredWidth(85);
        tblCursuri.getColumnModel().getColumn(6).setPreferredWidth(155);
        tblCursuri.getColumnModel().getColumn(7).setPreferredWidth(140);

        tablePanel.add(new JScrollPane(tblCursuri),BorderLayout.CENTER);

        mainGbc.gridx=0;
        mainGbc.weightx=0.36;
        splitPanel.add(formPanel,mainGbc);

        mainGbc.gridx=1;
        mainGbc.weightx=0.64;
        mainGbc.insets=new Insets(0,15,0,0);
        splitPanel.add(tablePanel,mainGbc);

        panel.add(splitPanel,BorderLayout.CENTER);

        cmbFiltruCursuri.addActionListener(e->incarcaCursuri());
        btnRefreshCursuri.addActionListener(e->incarcaTot());
        btnAdauga.addActionListener(e->adaugaCurs());
        btnModifica.addActionListener(e->modificaCurs());
        btnSterge.addActionListener(e->stergeCurs());
        btnCurata.addActionListener(e->curataFormularCurs());

        tblCursuri.getSelectionModel().addListSelectionListener(e->{
            int row=tblCursuri.getSelectedRow();
            if(!e.getValueIsAdjusting()&&row>=0)
            {
                String simbol=(String)tblCursuri.getValueAt(row,1);
                cmbValutaCurs.setSelectedItem(simbol);
                txtCursCumparare.setText(tblCursuri.getValueAt(row,3).toString());
                txtCursVanzare.setText(tblCursuri.getValueAt(row,4).toString());
                Object bnr=tblCursuri.getValueAt(row,5);
                txtCursBnr.setText(bnr!=null&&!"-".equals(bnr.toString())?bnr.toString():"");
            }
        });

        return panel;
    }

    private JPanel creeazaTabValuteDiscount()
    {
        JPanel panel=new JPanel(new GridLayout(1,2,15,15));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel valuteWrapper=new JPanel(new BorderLayout(10,10));
        valuteWrapper.setBorder(BorderFactory.createTitledBorder("Gestionare Valute"));

        JPanel formValuta=new JPanel(new GridBagLayout());
        GridBagConstraints gbcV=new GridBagConstraints();
        gbcV.insets=new Insets(6,6,6,6);
        gbcV.fill=GridBagConstraints.HORIZONTAL;

        gbcV.gridx=0;
        gbcV.gridy=0;
        formValuta.add(new JLabel("Simbol:"),gbcV);

        txtSimbolValuta=new JTextField(10);
        gbcV.gridx=1;
        formValuta.add(txtSimbolValuta,gbcV);

        gbcV.gridx=0;
        gbcV.gridy=1;
        formValuta.add(new JLabel("Denumire Valuta:"),gbcV);

        txtDenumireValuta=new JTextField(14);
        gbcV.gridx=1;
        formValuta.add(txtDenumireValuta,gbcV);

        gbcV.gridx=0;
        gbcV.gridy=2;
        formValuta.add(new JLabel("Tara Origine:"),gbcV);

        txtTaraOrigine=new JTextField(14);
        gbcV.gridx=1;
        formValuta.add(txtTaraOrigine,gbcV);

        JPanel btnValutaRow=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        JButton btnAdaugaValuta=new JButton("Adauga Valuta");
        btnAdaugaValuta.setBackground(new Color(16,185,129));
        JButton btnStergeValuta=new JButton("Sterge Selectata");
        btnStergeValuta.setBackground(new Color(220,38,38));
        btnValutaRow.add(btnStergeValuta);
        btnValutaRow.add(btnAdaugaValuta);

        gbcV.gridx=0;
        gbcV.gridy=3;
        gbcV.gridwidth=2;
        formValuta.add(btnValutaRow,gbcV);

        String[] colValute={"ID","Simbol","Denumire","Tara Origine"};
        modelValute=new DefaultTableModel(colValute,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        tblValute=new JTable(modelValute);
        tblValute.setRowHeight(26);
        tblValute.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblValute.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblValute.getColumnModel().getColumn(1).setPreferredWidth(65);

        valuteWrapper.add(formValuta,BorderLayout.NORTH);
        valuteWrapper.add(new JScrollPane(tblValute),BorderLayout.CENTER);

        JPanel discountWrapper=new JPanel(new BorderLayout(10,10));
        discountWrapper.setBorder(BorderFactory.createTitledBorder("Praguri Discount"));

        JPanel formDiscount=new JPanel(new GridBagLayout());
        GridBagConstraints gbcD=new GridBagConstraints();
        gbcD.insets=new Insets(6,6,6,6);
        gbcD.fill=GridBagConstraints.HORIZONTAL;

        gbcD.gridx=0;
        gbcD.gridy=0;
        formDiscount.add(new JLabel("Valuta:"),gbcD);

        cmbValutaDiscount=new JComboBox<>();
        gbcD.gridx=1;
        formDiscount.add(cmbValutaDiscount,gbcD);

        gbcD.gridx=0;
        gbcD.gridy=1;
        formDiscount.add(new JLabel("Suma Minima:"),gbcD);

        txtSumaMinima=new JTextField(12);
        gbcD.gridx=1;
        formDiscount.add(txtSumaMinima,gbcD);

        gbcD.gridx=0;
        gbcD.gridy=2;
        formDiscount.add(new JLabel("Suma Maxima (optional):"),gbcD);

        txtSumaMaxima=new JTextField(12);
        gbcD.gridx=1;
        formDiscount.add(txtSumaMaxima,gbcD);

        gbcD.gridx=0;
        gbcD.gridy=3;
        formDiscount.add(new JLabel("Procent Discount (%):"),gbcD);

        txtProcentDiscount=new JTextField(12);
        gbcD.gridx=1;
        formDiscount.add(txtProcentDiscount,gbcD);

        chkAprobareManager=new JCheckBox("Necesita aprobare manager");
        chkAprobareManager.setOpaque(false);
        chkAprobareManager.setForeground(Color.WHITE);
        gbcD.gridx=1;
        gbcD.gridy=4;
        formDiscount.add(chkAprobareManager,gbcD);

        JPanel btnDiscountRow=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        JButton btnAdaugaDiscount=new JButton("Adauga Discount");
        btnAdaugaDiscount.setBackground(new Color(16,185,129));
        JButton btnStergeDiscount=new JButton("Sterge Selectat");
        btnStergeDiscount.setBackground(new Color(220,38,38));
        btnDiscountRow.add(btnStergeDiscount);
        btnDiscountRow.add(btnAdaugaDiscount);

        gbcD.gridx=0;
        gbcD.gridy=5;
        gbcD.gridwidth=2;
        formDiscount.add(btnDiscountRow,gbcD);

        String[] colDiscount={"ID","Valuta","Suma Min","Suma Max","Discount %","Aprob. Mgr","Setat de"};
        modelDiscount=new DefaultTableModel(colDiscount,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        tblDiscount=new JTable(modelDiscount);
        tblDiscount.setRowHeight(26);
        tblDiscount.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDiscount.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblDiscount.getColumnModel().getColumn(1).setPreferredWidth(60);

        discountWrapper.add(formDiscount,BorderLayout.NORTH);
        discountWrapper.add(new JScrollPane(tblDiscount),BorderLayout.CENTER);

        panel.add(valuteWrapper);
        panel.add(discountWrapper);

        btnAdaugaValuta.addActionListener(e->adaugaValuta());
        btnStergeValuta.addActionListener(e->stergeValuta());
        btnAdaugaDiscount.addActionListener(e->adaugaDiscount());
        btnStergeDiscount.addActionListener(e->stergeDiscount());

        return panel;
    }

    public void incarcaTot()
    {
        incarcaListeValute();
        incarcaCursuri();
        incarcaDiscounturi();
    }

    private void incarcaListeValute()
    {
        String selCurs=(String)cmbValutaCurs.getSelectedItem();
        String selDisc=(String)cmbValutaDiscount.getSelectedItem();

        mapValuteFaraRon.clear();
        mapToateValutele.clear();
        cmbValutaCurs.removeAllItems();
        cmbValutaDiscount.removeAllItems();
        modelValute.setRowCount(0);

        String sql="SELECT Id_Valuta,Simbol,Denumire_Valuta,Tara_Origine FROM VALUTA ORDER BY Id_Valuta";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())
        {
            while(rs.next())
            {
                int id=rs.getInt("Id_Valuta");
                String simbol=rs.getString("Simbol");
                String denumire=rs.getString("Denumire_Valuta");
                String tara=rs.getString("Tara_Origine");

                mapToateValutele.put(simbol,id);
                cmbValutaDiscount.addItem(simbol);

                if(!"RON".equalsIgnoreCase(simbol))
                {
                    mapValuteFaraRon.put(simbol,id);
                    cmbValutaCurs.addItem(simbol);
                }

                modelValute.addRow(new Object[]{id,simbol,denumire,tara});
            }

            if(selCurs!=null)
            {
                cmbValutaCurs.setSelectedItem(selCurs);
            }
            if(selDisc!=null)
            {
                cmbValutaDiscount.setSelectedItem(selDisc);
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea valutelor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaCursuri()
    {
        modelCursuri.setRowCount(0);
        boolean doarActive=cmbFiltruCursuri.getSelectedIndex()==0;

        String sql = doarActive
                ? "SELECT c.Id_Curs, v.Simbol, v.Denumire_Valuta, c.Curs_Cumparare, c.Curs_Vanzare, c.Curs_BNR, c.Data_Ora, CONCAT(a.Nume, ' ', a.Prenume) AS Angajat " +
                "FROM CURS_VALUTAR c " +
                "JOIN VALUTA v ON c.Id_Valuta=v.Id_Valuta " +
                "JOIN ANGAJAT a ON c.Id_Angajat=a.Id_Angajat " +
                "WHERE c.Id_Curs IN (SELECT MAX(Id_Curs) FROM CURS_VALUTAR GROUP BY Id_Valuta) " +
                "ORDER BY v.Id_Valuta"
                : "SELECT c.Id_Curs, v.Simbol, v.Denumire_Valuta, c.Curs_Cumparare, c.Curs_Vanzare, c.Curs_BNR, c.Data_Ora, CONCAT(a.Nume, ' ', a.Prenume) AS Angajat " +
                "FROM CURS_VALUTAR c " +
                "JOIN VALUTA v ON c.Id_Valuta=v.Id_Valuta " +
                "JOIN ANGAJAT a ON c.Id_Angajat=a.Id_Angajat " +
                "ORDER BY c.Data_Ora DESC, c.Id_Curs DESC";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())
        {
            while(rs.next())
            {
                double bnr=rs.getDouble("Curs_BNR");
                String textBnr=rs.wasNull()?"-":String.format("%.4f",bnr);

                modelCursuri.addRow(new Object[]{
                        rs.getInt("Id_Curs"),
                        rs.getString("Simbol"),
                        rs.getString("Denumire_Valuta"),
                        String.format("%.4f",rs.getDouble("Curs_Cumparare")),
                        String.format("%.4f",rs.getDouble("Curs_Vanzare")),
                        textBnr,
                        rs.getString("Data_Ora"),
                        rs.getString("Angajat")
                });
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea cursurilor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adaugaCurs()
    {
        String simbol=(String)cmbValutaCurs.getSelectedItem();
        if(simbol==null)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza o valuta!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        double[] valori=valideazaSiExtrageCursuri();
        if(valori==null)
        {
            return;
        }

        int idValuta=mapValuteFaraRon.get(simbol);
        String sql = "INSERT INTO CURS_VALUTAR(Curs_Cumparare, Curs_Vanzare, Curs_BNR, Data_Ora, Id_Valuta, Id_Angajat) " +
                "VALUES(?, ?, ?, NOW(), ?, ?)";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setDouble(1,valori[0]);
            ps.setDouble(2,valori[1]);
            if(Double.isNaN(valori[2]))
            {
                ps.setNull(3,java.sql.Types.DECIMAL);
            }
            else
            {
                ps.setDouble(3,valori[2]);
            }
            ps.setInt(4,idValuta);
            ps.setInt(5,idManager);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Cursul pentru "+simbol+" a fost adaugat!");
            curataFormularCurs();
            incarcaCursuri();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la adaugarea cursului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificaCurs()
    {
        int row=tblCursuri.getSelectedRow();
        if(row==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza un curs din tabel pentru modificare!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String simbol=(String)cmbValutaCurs.getSelectedItem();
        if(simbol==null)
        {
            return;
        }

        double[] valori=valideazaSiExtrageCursuri();
        if(valori==null)
        {
            return;
        }

        int idCurs=(int)modelCursuri.getValueAt(row,0);
        int idValuta=mapValuteFaraRon.get(simbol);

        String sql = "UPDATE CURS_VALUTAR SET Curs_Cumparare=?, Curs_Vanzare=?, Curs_BNR=?, Data_Ora=NOW(), " +
                "Id_Valuta=?, Id_Angajat=? WHERE Id_Curs=?";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setDouble(1,valori[0]);
            ps.setDouble(2,valori[1]);
            if(Double.isNaN(valori[2]))
            {
                ps.setNull(3,java.sql.Types.DECIMAL);
            }
            else
            {
                ps.setDouble(3,valori[2]);
            }
            ps.setInt(4,idValuta);
            ps.setInt(5,idManager);
            ps.setInt(6,idCurs);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Cursul #"+idCurs+" a fost modificat!");
            curataFormularCurs();
            incarcaCursuri();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la modificarea cursului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void stergeCurs()
    {
        int row=tblCursuri.getSelectedRow();
        if(row==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza un curs din tabel pentru stergere!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idCurs=(int)modelCursuri.getValueAt(row,0);
        String simbol=(String)modelCursuri.getValueAt(row,1);

        int confirm=JOptionPane.showConfirmDialog(this,"Sigur doresti sa stergi inregistrarea #"+idCurs+" ("+simbol+")?","Confirmare stergere",JOptionPane.YES_NO_OPTION);
        if(confirm!=JOptionPane.YES_OPTION)
        {
            return;
        }

        String sql="DELETE FROM CURS_VALUTAR WHERE Id_Curs=?";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idCurs);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Cursul #"+idCurs+" a fost sters.");
            curataFormularCurs();
            incarcaCursuri();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la stergerea cursului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private double[] valideazaSiExtrageCursuri()
    {
        String textCump=txtCursCumparare.getText().trim().replace(",",".");
        String textVanz=txtCursVanzare.getText().trim().replace(",",".");
        String textBnr=txtCursBnr.getText().trim().replace(",",".");

        if(textCump.isEmpty()||textVanz.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Completeaza Cursul de Cumparare si Cursul de Vanzare!","Atentie",JOptionPane.WARNING_MESSAGE);
            return null;
        }

        try
        {
            double cump=Double.parseDouble(textCump);
            double vanz=Double.parseDouble(textVanz);
            double bnr=textBnr.isEmpty()?Double.NaN:Double.parseDouble(textBnr);

            if(cump<=0)
            {
                JOptionPane.showMessageDialog(this,"Cursul de cumparare trebuie sa fie mai mare ca 0!","Valoare invalida",JOptionPane.WARNING_MESSAGE);
                return null;
            }
            if(vanz<=cump)
            {
                JOptionPane.showMessageDialog(this,"Cursul de vanzare trebuie sa fie strict mai mare decat cursul de cumparare!","Regula curs",JOptionPane.WARNING_MESSAGE);
                return null;
            }
            if(!Double.isNaN(bnr)&&bnr<=0)
            {
                JOptionPane.showMessageDialog(this,"Cursul BNR trebuie sa fie pozitiv!","Valoare invalida",JOptionPane.WARNING_MESSAGE);
                return null;
            }

            return new double[]{cump,vanz,bnr};
        }
        catch(NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,"Introdu valori numerice valide pentru cursuri!","Format invalid",JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void curataFormularCurs()
    {
        txtCursCumparare.setText("");
        txtCursVanzare.setText("");
        txtCursBnr.setText("");
        tblCursuri.clearSelection();
    }

    private void adaugaValuta()
    {
        String simbol=txtSimbolValuta.getText().trim().toUpperCase();
        String denumire=txtDenumireValuta.getText().trim();
        String tara=txtTaraOrigine.getText().trim();

        if(simbol.isEmpty()||denumire.isEmpty()||tara.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Completeaza Simbolul, Denumirea si Tara de Origine!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(simbol.length()>5)
        {
            JOptionPane.showMessageDialog(this,"Simbolul valutei poate avea maxim 5 caractere!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(mapToateValutele.containsKey(simbol))
        {
            JOptionPane.showMessageDialog(this,"Valuta "+simbol+" exista deja in baza de date!","Duplicat",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql="INSERT INTO VALUTA(Simbol,Denumire_Valuta,Tara_Origine) VALUES(?,?,?)";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setString(1,simbol);
            ps.setString(2,denumire);
            ps.setString(3,tara);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Valuta "+simbol+" a fost adaugata!");
            txtSimbolValuta.setText("");
            txtDenumireValuta.setText("");
            txtTaraOrigine.setText("");
            incarcaTot();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la adaugarea valutei: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void stergeValuta()
    {
        int row=tblValute.getSelectedRow();
        if(row==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza o valuta din tabel pentru stergere!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idValuta=(int)modelValute.getValueAt(row,0);
        String simbol=(String)modelValute.getValueAt(row,1);

        if("RON".equalsIgnoreCase(simbol))
        {
            JOptionPane.showMessageDialog(this,"Moneda nationala RON nu poate fi stearsa!","Actiune blocata",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm=JOptionPane.showConfirmDialog(this,"Sigur doresti sa stergi valuta "+simbol+"?","Confirmare stergere",JOptionPane.YES_NO_OPTION);
        if(confirm!=JOptionPane.YES_OPTION)
        {
            return;
        }

        String sql="DELETE FROM VALUTA WHERE Id_Valuta=?";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idValuta);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Valuta "+simbol+" a fost stearsa.");
            incarcaTot();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Valuta "+simbol+" nu poate fi stearsa deoarece are cursuri, solduri sau tranzactii asociate!","Stergere blocata",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaDiscounturi()
    {
        modelDiscount.setRowCount(0);
        String sql = "SELECT d.Id_Discount, v.Simbol, d.Suma_Minima, d.Suma_Maxima, d.Procent_Discount, d.Necesita_Aprobare_Manager, CONCAT(a.Nume, ' ', a.Prenume) AS Angajat " +
                "FROM DISCOUNT d " +
                "JOIN VALUTA v ON d.Id_Valuta=v.Id_Valuta " +
                "JOIN ANGAJAT a ON d.Id_Angajat=a.Id_Angajat " +
                "ORDER BY v.Id_Valuta, d.Suma_Minima";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())
        {
            while(rs.next())
            {
                double sumaMax=rs.getDouble("Suma_Maxima");
                String textMax=rs.wasNull()?"Fara limita":String.format("%.2f",sumaMax);
                String aprobare=rs.getInt("Necesita_Aprobare_Manager")==1?"DA":"NU";

                modelDiscount.addRow(new Object[]{
                        rs.getInt("Id_Discount"),
                        rs.getString("Simbol"),
                        String.format("%.2f",rs.getDouble("Suma_Minima")),
                        textMax,
                        String.format("%.2f%%",rs.getDouble("Procent_Discount")),
                        aprobare,
                        rs.getString("Angajat")
                });
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea discounturilor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adaugaDiscount()
    {
        String simbol=(String)cmbValutaDiscount.getSelectedItem();
        String textMin=txtSumaMinima.getText().trim().replace(",",".");
        String textMax=txtSumaMaxima.getText().trim().replace(",",".");
        String textProc=txtProcentDiscount.getText().trim().replace(",",".");

        if(simbol==null||textMin.isEmpty()||textProc.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Completeaza Valuta, Suma Minima si Procentul de Discount!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        try
        {
            double sumaMin=Double.parseDouble(textMin);
            double sumaMax=textMax.isEmpty()?Double.NaN:Double.parseDouble(textMax);
            double procent=Double.parseDouble(textProc);

            if(sumaMin<0||procent<=0)
            {
                JOptionPane.showMessageDialog(this,"Suma minima trebuie sa fie >= 0, iar procentul > 0!","Valori invalide",JOptionPane.WARNING_MESSAGE);
                return;
            }
            if(!Double.isNaN(sumaMax)&&sumaMax<=sumaMin)
            {
                JOptionPane.showMessageDialog(this,"Suma maxima trebuie sa fie mai mare decat suma minima!","Valori invalide",JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idValuta=mapToateValutele.get(simbol);
            int necesitaAprobare=chkAprobareManager.isSelected()?1:0;

            String sql="INSERT INTO DISCOUNT(Suma_Minima,Suma_Maxima,Procent_Discount,Necesita_Aprobare_Manager,Id_Valuta,Id_Angajat) "+
                    "VALUES(?,?,?,?,?,?)";
            try(Connection conn=DatabaseConnection.getConnection();
                PreparedStatement ps=conn.prepareStatement(sql))
            {
                ps.setDouble(1,sumaMin);
                if(Double.isNaN(sumaMax))
                {
                    ps.setNull(2,java.sql.Types.DECIMAL);
                }
                else
                {
                    ps.setDouble(2,sumaMax);
                }
                ps.setDouble(3,procent);
                ps.setInt(4,necesitaAprobare);
                ps.setInt(5,idValuta);
                ps.setInt(6,idManager);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"Pragul de discount a fost adaugat!");
                txtSumaMinima.setText("");
                txtSumaMaxima.setText("");
                txtProcentDiscount.setText("");
                chkAprobareManager.setSelected(false);
                incarcaDiscounturi();
            }
        }
        catch(NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,"Introdu valori numerice valide!","Format invalid",JOptionPane.WARNING_MESSAGE);
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la adaugarea discountului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void stergeDiscount()
    {
        int row=tblDiscount.getSelectedRow();
        if(row==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza un prag de discount din tabel!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idDiscount=(int)modelDiscount.getValueAt(row,0);
        String sql="DELETE FROM DISCOUNT WHERE Id_Discount=?";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idDiscount);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Discountul #"+idDiscount+" a fost sters.");
            incarcaDiscounturi();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la stergerea discountului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }
}