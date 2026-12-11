import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class AngajatiManagerPanel extends JPanel
{
    private int idManager;

    private JTextField txtNume;
    private JTextField txtPrenume;
    private JTextField txtCnp;
    private JComboBox<String> cmbRol;
    private JComboBox<String> cmbGhiseu;
    private JTextField txtUsername;
    private JTextField txtEmail;
    private JPasswordField txtParola;

    private JComboBox<String> cmbFiltruRol;
    private JComboBox<String> cmbFiltruStatus;
    private DefaultTableModel modelAngajati;
    private JTable tblAngajati;

    private JComboBox<String> cmbSucursalaGhiseu;
    private JTextField txtNumarGhiseu;
    private JComboBox<String> cmbStareGhiseu;
    private DefaultTableModel modelGhisee;
    private JTable tblGhisee;

    private Map<String,Integer> mapRoluri=new HashMap<>();
    private Map<String,Integer> mapGhisee=new HashMap<>();
    private Map<String,Integer> mapSucursale=new HashMap<>();

    public AngajatiManagerPanel(int idManager)
    {
        this.idManager=idManager;

        setLayout(new BorderLayout(15,15));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JTabbedPane tabbedPane=new JTabbedPane();
        tabbedPane.addTab("Angajati & Conturi",creeazaTabAngajati());
        tabbedPane.addTab("Ghisee & Sucursale",creeazaTabGhisee());

        add(tabbedPane,BorderLayout.CENTER);
        incarcaTot();
    }

    private JPanel creeazaTabAngajati()
    {
        JPanel panel=new JPanel(new BorderLayout(15,15));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel splitPanel=new JPanel(new GridBagLayout());
        GridBagConstraints mainGbc=new GridBagConstraints();
        mainGbc.fill=GridBagConstraints.BOTH;
        mainGbc.weighty=1.0;

        JPanel formPanel=new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Date Angajat & Cont Utilizator"));
        GridBagConstraints gbc=new GridBagConstraints();
        gbc.insets=new Insets(6,8,6,8);
        gbc.fill=GridBagConstraints.HORIZONTAL;

        gbc.gridx=0;
        gbc.gridy=0;
        formPanel.add(new JLabel("Nume:"),gbc);

        txtNume=new JTextField(15);
        gbc.gridx=1;
        formPanel.add(txtNume,gbc);

        gbc.gridx=0;
        gbc.gridy=1;
        formPanel.add(new JLabel("Prenume:"),gbc);

        txtPrenume=new JTextField(15);
        gbc.gridx=1;
        formPanel.add(txtPrenume,gbc);

        gbc.gridx=0;
        gbc.gridy=2;
        formPanel.add(new JLabel("CNP (13 cifre):"),gbc);

        txtCnp=new JTextField(15);
        gbc.gridx=1;
        formPanel.add(txtCnp,gbc);

        gbc.gridx=0;
        gbc.gridy=3;
        formPanel.add(new JLabel("Rol / Functie:"),gbc);

        cmbRol=new JComboBox<>();
        gbc.gridx=1;
        formPanel.add(cmbRol,gbc);

        gbc.gridx=0;
        gbc.gridy=4;
        formPanel.add(new JLabel("Ghiseu Asignat:"),gbc);

        cmbGhiseu=new JComboBox<>();
        gbc.gridx=1;
        formPanel.add(cmbGhiseu,gbc);

        gbc.gridx=0;
        gbc.gridy=5;
        formPanel.add(new JLabel("Username:"),gbc);

        txtUsername=new JTextField(15);
        gbc.gridx=1;
        formPanel.add(txtUsername,gbc);

        gbc.gridx=0;
        gbc.gridy=6;
        formPanel.add(new JLabel("Email:"),gbc);

        txtEmail=new JTextField(15);
        gbc.gridx=1;
        formPanel.add(txtEmail,gbc);

        gbc.gridx=0;
        gbc.gridy=7;
        formPanel.add(new JLabel("Parola (noua/reset):"),gbc);

        txtParola=new JPasswordField(15);
        gbc.gridx=1;
        formPanel.add(txtParola,gbc);

        JButton btnAdauga=new JButton("Adauga Angajat");
        btnAdauga.setBackground(new Color(16,185,129));
        gbc.gridx=1;
        gbc.gridy=8;
        formPanel.add(btnAdauga,gbc);

        JButton btnModifica=new JButton("Salveaza Modificari");
        btnModifica.setBackground(new Color(37,99,235));
        gbc.gridx=1;
        gbc.gridy=9;
        formPanel.add(btnModifica,gbc);

        JButton btnCurata=new JButton("Goleste Campuri");
        gbc.gridx=1;
        gbc.gridy=10;
        formPanel.add(btnCurata,gbc);

        JPanel rightPanel=new JPanel(new BorderLayout(10,10));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Lista Angajati & Conturi"));

        JPanel filterBar=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        filterBar.add(new JLabel("Rol:"));
        cmbFiltruRol=new JComboBox<>(new String[]{"TOATE","Casier","Manager"});
        filterBar.add(cmbFiltruRol);

        filterBar.add(new JLabel("Status Cont:"));
        cmbFiltruStatus=new JComboBox<>(new String[]{"TOATE","ACTIV","DEZACTIVAT"});
        filterBar.add(cmbFiltruStatus);

        JButton btnRefresh=new JButton("Actualizeaza");
        filterBar.add(btnRefresh);
        rightPanel.add(filterBar,BorderLayout.NORTH);

        String[] colAngajati={"ID","Nume","Prenume","CNP","Functie","Sucursala","Ghiseu","Username","Email","Status Cont","Ultima Autentificare"};
        modelAngajati=new DefaultTableModel(colAngajati,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        tblAngajati=new JTable(modelAngajati)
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
        tblAngajati.setRowHeight(28);
        tblAngajati.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAngajati.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblAngajati.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblAngajati.getColumnModel().getColumn(1).setPreferredWidth(110);
        tblAngajati.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblAngajati.getColumnModel().getColumn(3).setPreferredWidth(130);
        tblAngajati.getColumnModel().getColumn(4).setPreferredWidth(90);
        tblAngajati.getColumnModel().getColumn(5).setPreferredWidth(185);
        tblAngajati.getColumnModel().getColumn(6).setPreferredWidth(90);
        tblAngajati.getColumnModel().getColumn(7).setPreferredWidth(130);
        tblAngajati.getColumnModel().getColumn(8).setPreferredWidth(210);
        tblAngajati.getColumnModel().getColumn(9).setPreferredWidth(105);
        tblAngajati.getColumnModel().getColumn(10).setPreferredWidth(165);

        rightPanel.add(new JScrollPane(tblAngajati),BorderLayout.CENTER);

        JPanel bottomActions=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        JButton btnToggleActiv=new JButton("Activeaza / Dezactiveaza Cont");
        btnToggleActiv.setBackground(new Color(217,119,6));
        JButton btnSterge=new JButton("Sterge Angajat");
        btnSterge.setBackground(new Color(220,38,38));

        bottomActions.add(btnToggleActiv);
        bottomActions.add(btnSterge);
        rightPanel.add(bottomActions,BorderLayout.SOUTH);

        mainGbc.gridx=0;
        mainGbc.weightx=0.34;
        splitPanel.add(formPanel,mainGbc);

        mainGbc.gridx=1;
        mainGbc.weightx=0.66;
        mainGbc.insets=new Insets(0,15,0,0);
        splitPanel.add(rightPanel,mainGbc);

        panel.add(splitPanel,BorderLayout.CENTER);

        cmbFiltruRol.addActionListener(e->incarcaAngajati());
        cmbFiltruStatus.addActionListener(e->incarcaAngajati());
        btnRefresh.addActionListener(e->incarcaTot());
        btnAdauga.addActionListener(e->adaugaAngajat());
        btnModifica.addActionListener(e->modificaAngajat());
        btnCurata.addActionListener(e->curataFormularAngajat());
        btnToggleActiv.addActionListener(e->comutaStatusCont());
        btnSterge.addActionListener(e->stergeAngajat());

        tblAngajati.getSelectionModel().addListSelectionListener(e->{
            int row=tblAngajati.getSelectedRow();
            if(!e.getValueIsAdjusting()&&row>=0)
            {
                txtNume.setText(tblAngajati.getValueAt(row,1).toString());
                txtPrenume.setText(tblAngajati.getValueAt(row,2).toString());
                txtCnp.setText(tblAngajati.getValueAt(row,3).toString());
                cmbRol.setSelectedItem(tblAngajati.getValueAt(row,4).toString());

                String sucursala=tblAngajati.getValueAt(row,5).toString();
                String ghiseu=tblAngajati.getValueAt(row,6).toString();
                if("-".equals(ghiseu))
                {
                    cmbGhiseu.setSelectedItem("Fara ghiseu");
                }
                else
                {
                    for(int i=0;i<cmbGhiseu.getItemCount();i++)
                    {
                        String item=cmbGhiseu.getItemAt(i);
                        if(item.startsWith(ghiseu+" - "+sucursala))
                        {
                            cmbGhiseu.setSelectedIndex(i);
                            break;
                        }
                    }
                }

                Object user=tblAngajati.getValueAt(row,7);
                Object email=tblAngajati.getValueAt(row,8);
                txtUsername.setText(user!=null&&!"-".equals(user.toString())?user.toString():"");
                txtEmail.setText(email!=null&&!"-".equals(email.toString())?email.toString():"");
                txtParola.setText("");
            }
        });

        return panel;
    }

    private JPanel creeazaTabGhisee()
    {
        JPanel panel=new JPanel(new BorderLayout(15,15));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel splitPanel=new JPanel(new GridBagLayout());
        GridBagConstraints mainGbc=new GridBagConstraints();
        mainGbc.fill=GridBagConstraints.BOTH;
        mainGbc.weighty=1.0;

        JPanel formGhiseu=new JPanel(new GridBagLayout());
        formGhiseu.setBorder(BorderFactory.createTitledBorder("Adaugare Ghiseu Nou"));
        GridBagConstraints gbc=new GridBagConstraints();
        gbc.insets=new Insets(8,8,8,8);
        gbc.fill=GridBagConstraints.HORIZONTAL;

        gbc.gridx=0;
        gbc.gridy=0;
        formGhiseu.add(new JLabel("Sucursala:"),gbc);

        cmbSucursalaGhiseu=new JComboBox<>();
        gbc.gridx=1;
        formGhiseu.add(cmbSucursalaGhiseu,gbc);

        gbc.gridx=0;
        gbc.gridy=1;
        formGhiseu.add(new JLabel("Numar Ghiseu:"),gbc);

        txtNumarGhiseu=new JTextField(12);
        gbc.gridx=1;
        formGhiseu.add(txtNumarGhiseu,gbc);

        gbc.gridx=0;
        gbc.gridy=2;
        formGhiseu.add(new JLabel("Stare Initiala:"),gbc);

        cmbStareGhiseu=new JComboBox<>(new String[]{"ACTIV","INACTIV"});
        gbc.gridx=1;
        formGhiseu.add(cmbStareGhiseu,gbc);

        JButton btnAdaugaGhiseu=new JButton("Adauga Ghiseu");
        btnAdaugaGhiseu.setBackground(new Color(16,185,129));
        gbc.gridx=1;
        gbc.gridy=3;
        formGhiseu.add(btnAdaugaGhiseu,gbc);

        JPanel tableGhiseuPanel=new JPanel(new BorderLayout(10,10));
        tableGhiseuPanel.setBorder(BorderFactory.createTitledBorder("Lista Ghisee pe Sucursale"));

        String[] colGhisee={"ID","Sucursala","Oras","Numar Ghiseu","Stare","Angajati Asignati"};
        modelGhisee=new DefaultTableModel(colGhisee,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        tblGhisee=new JTable(modelGhisee);
        tblGhisee.setRowHeight(28);
        tblGhisee.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblGhisee.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblGhisee.getColumnModel().getColumn(1).setPreferredWidth(190);
        tblGhisee.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblGhisee.getColumnModel().getColumn(3).setPreferredWidth(105);
        tblGhisee.getColumnModel().getColumn(4).setPreferredWidth(90);
        tblGhisee.getColumnModel().getColumn(5).setPreferredWidth(240);

        tableGhiseuPanel.add(new JScrollPane(tblGhisee),BorderLayout.CENTER);

        JPanel ghiseuBottom=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        JButton btnSchimbaStareGhiseu=new JButton("Activeaza / Dezactiveaza Ghiseu");
        btnSchimbaStareGhiseu.setBackground(new Color(37,99,235));
        ghiseuBottom.add(btnSchimbaStareGhiseu);
        tableGhiseuPanel.add(ghiseuBottom,BorderLayout.SOUTH);

        mainGbc.gridx=0;
        mainGbc.weightx=0.35;
        splitPanel.add(formGhiseu,mainGbc);

        mainGbc.gridx=1;
        mainGbc.weightx=0.65;
        mainGbc.insets=new Insets(0,15,0,0);
        splitPanel.add(tableGhiseuPanel,mainGbc);

        panel.add(splitPanel,BorderLayout.CENTER);

        btnAdaugaGhiseu.addActionListener(e->adaugaGhiseu());
        btnSchimbaStareGhiseu.addActionListener(e->comutaStareGhiseu());

        return panel;
    }

    public void incarcaTot()
    {
        incarcaListeReferinta();
        incarcaAngajati();
        incarcaGhisee();
    }

    private void incarcaListeReferinta()
    {
        String rolSelectat=(String)cmbRol.getSelectedItem();
        String ghiseuSelectat=(String)cmbGhiseu.getSelectedItem();
        String sucursalaSelectata=(String)cmbSucursalaGhiseu.getSelectedItem();

        mapRoluri.clear();
        mapGhisee.clear();
        mapSucursale.clear();

        cmbRol.removeAllItems();
        cmbGhiseu.removeAllItems();
        cmbSucursalaGhiseu.removeAllItems();

        cmbGhiseu.addItem("Fara ghiseu");

        try(Connection conn=DatabaseConnection.getConnection())
        {
            String sqlRol="SELECT Id_Rol,Denumire_Rol FROM ROL ORDER BY Id_Rol";
            try(PreparedStatement ps=conn.prepareStatement(sqlRol);
                ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    String denumire=rs.getString("Denumire_Rol");
                    mapRoluri.put(denumire,rs.getInt("Id_Rol"));
                    cmbRol.addItem(denumire);
                }
            }

            String sqlGhiseu="SELECT g.Id_Ghiseu,g.Numar_Ghiseu,g.Stare_Ghiseu,s.Nume_Sucursala "+
                    "FROM GHISEU g "+
                    "JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                    "ORDER BY s.Nume_Sucursala,g.Numar_Ghiseu";
            try(PreparedStatement ps=conn.prepareStatement(sqlGhiseu);
                ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    String label="Ghiseu "+rs.getInt("Numar_Ghiseu")+" - "+rs.getString("Nume_Sucursala")+" ("+rs.getString("Stare_Ghiseu")+")";
                    mapGhisee.put(label,rs.getInt("Id_Ghiseu"));
                    cmbGhiseu.addItem(label);
                }
            }

            String sqlSuc="SELECT Id_Sucursala,Nume_Sucursala,Oras FROM SUCURSALA ORDER BY Nume_Sucursala";
            try(PreparedStatement ps=conn.prepareStatement(sqlSuc);
                ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    String label=rs.getString("Nume_Sucursala")+" ("+rs.getString("Oras")+")";
                    mapSucursale.put(label,rs.getInt("Id_Sucursala"));
                    cmbSucursalaGhiseu.addItem(label);
                }
            }

            if(rolSelectat!=null)
            {
                cmbRol.setSelectedItem(rolSelectat);
            }
            if(ghiseuSelectat!=null)
            {
                cmbGhiseu.setSelectedItem(ghiseuSelectat);
            }
            if(sucursalaSelectata!=null)
            {
                cmbSucursalaGhiseu.setSelectedItem(sucursalaSelectata);
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea listelor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void incarcaAngajati()
    {
        modelAngajati.setRowCount(0);
        String filtruRol=(String)cmbFiltruRol.getSelectedItem();
        String filtruStatus=(String)cmbFiltruStatus.getSelectedItem();

        StringBuilder sql=new StringBuilder(
                "SELECT a.Id_Angajat,a.Nume,a.Prenume,a.CNP_Angajat,a.Functie,"+
                        "s.Nume_Sucursala,g.Numar_Ghiseu,u.Username,u.Email,u.Este_Activ,u.Ultima_Autentificare "+
                        "FROM ANGAJAT a "+
                        "LEFT JOIN GHISEU g ON a.Id_Ghiseu=g.Id_Ghiseu "+
                        "LEFT JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala "+
                        "LEFT JOIN UTILIZATOR u ON a.Id_Angajat=u.Id_Angajat "+
                        "WHERE 1=1 "
        );

        if(filtruRol!=null&&!"TOATE".equals(filtruRol))
        {
            sql.append("AND a.Functie=? ");
        }
        if("ACTIV".equals(filtruStatus))
        {
            sql.append("AND u.Este_Activ=1 ");
        }
        else if("DEZACTIVAT".equals(filtruStatus))
        {
            sql.append("AND u.Este_Activ=0 ");
        }
        sql.append("ORDER BY a.Id_Angajat");

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql.toString()))
        {
            int idx=1;
            if(filtruRol!=null&&!"TOATE".equals(filtruRol))
            {
                ps.setString(idx++,filtruRol);
            }

            try(ResultSet rs=ps.executeQuery())
            {
                while(rs.next())
                {
                    String sucursala=rs.getString("Nume_Sucursala");
                    int nrGhiseu=rs.getInt("Numar_Ghiseu");
                    String textGhiseu=rs.wasNull()?"-":"Ghiseu "+nrGhiseu;
                    String textSucursala=sucursala!=null?sucursala:"-";

                    String username=rs.getString("Username");
                    String email=rs.getString("Email");
                    int esteActiv=rs.getInt("Este_Activ");
                    String statusCont=rs.wasNull()?"Fara cont":(esteActiv==1?"ACTIV":"DEZACTIVAT");
                    String ultimaAut=rs.getString("Ultima_Autentificare");

                    modelAngajati.addRow(new Object[]{
                            rs.getInt("Id_Angajat"),
                            rs.getString("Nume"),
                            rs.getString("Prenume"),
                            rs.getString("CNP_Angajat"),
                            rs.getString("Functie"),
                            textSucursala,
                            textGhiseu,
                            username!=null?username:"-",
                            email!=null?email:"-",
                            statusCont,
                            ultimaAut!=null?ultimaAut:"Niciodata"
                    });
                }
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea angajatilor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adaugaAngajat()
    {
        String nume=txtNume.getText().trim();
        String prenume=txtPrenume.getText().trim();
        String cnp=txtCnp.getText().trim();
        String rol=(String)cmbRol.getSelectedItem();
        String ghiseuLabel=(String)cmbGhiseu.getSelectedItem();
        String username=txtUsername.getText().trim();
        String email=txtEmail.getText().trim();
        String parola=new String(txtParola.getPassword());

        if(nume.isEmpty()||prenume.isEmpty()||cnp.isEmpty()||username.isEmpty()||email.isEmpty()||parola.isEmpty()||rol==null)
        {
            JOptionPane.showMessageDialog(this,"Completeaza toate campurile (inclusiv parola pentru contul nou)!","Date incomplete",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(!cnp.matches("\\d{13}"))
        {
            JOptionPane.showMessageDialog(this,"CNP-ul angajatului trebuie sa contina exact 13 cifre!","CNP invalid",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if("Casier".equalsIgnoreCase(rol)&&"Fara ghiseu".equals(ghiseuLabel))
        {
            JOptionPane.showMessageDialog(this,"Un Casier trebuie sa fie asignat unui ghiseu!","Ghiseu obligatoriu",JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer idGhiseu="Fara ghiseu".equals(ghiseuLabel)?null:mapGhisee.get(ghiseuLabel);
        int idRol=mapRoluri.get(rol);

        try(Connection conn=DatabaseConnection.getConnection())
        {
            conn.setAutoCommit(false);
            try
            {
                String sqlAngajat = "INSERT INTO ANGAJAT(Nume, Prenume, CNP_Angajat, Functie, Data_Angajarii, Id_Ghiseu) " +
                        "VALUES(?, ?, ?, ?, CURDATE(), ?)";
                int idAngajatNou;
                try(PreparedStatement ps=conn.prepareStatement(sqlAngajat,Statement.RETURN_GENERATED_KEYS))
                {
                    ps.setString(1,nume);
                    ps.setString(2,prenume);
                    ps.setString(3,cnp);
                    ps.setString(4,rol);
                    if(idGhiseu==null)
                    {
                        ps.setNull(5,java.sql.Types.INTEGER);
                    }
                    else
                    {
                        ps.setInt(5,idGhiseu);
                    }
                    ps.executeUpdate();

                    try(ResultSet rsKeys=ps.getGeneratedKeys())
                    {
                        if(rsKeys.next())
                        {
                            idAngajatNou=rsKeys.getInt(1);
                        }
                        else
                        {
                            throw new SQLException("Nu s-a putut genera Id_Angajat.");
                        }
                    }
                }

                int nextIdUtilizator=1;
                try(PreparedStatement psMax=conn.prepareStatement("SELECT COALESCE(MAX(Id_Utilizator),0)+1 FROM UTILIZATOR");
                    ResultSet rsMax=psMax.executeQuery())
                {
                    if(rsMax.next())
                    {
                        nextIdUtilizator=rsMax.getInt(1);
                    }
                }

                String salt=PasswordUtils.generateSalt();
                String parolaHash=PasswordUtils.hashPassword(parola,salt);

                String sqlUser = "INSERT INTO UTILIZATOR(Id_Utilizator, Username, Email, Parola_Hash, Salt, Data_Creare, Este_Activ, Id_Angajat, Id_Rol) " +
                        "VALUES(?, ?, ?, ?, ?, NOW(), 1, ?, ?)";
                try(PreparedStatement psUser=conn.prepareStatement(sqlUser))
                {
                    psUser.setInt(1,nextIdUtilizator);
                    psUser.setString(2,username);
                    psUser.setString(3,email);
                    psUser.setString(4,parolaHash);
                    psUser.setString(5,salt);
                    psUser.setInt(6,idAngajatNou);
                    psUser.setInt(7,idRol);
                    psUser.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this,"Angajatul "+nume+" "+prenume+" si contul sau au fost create!");
                curataFormularAngajat();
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
            JOptionPane.showMessageDialog(this,"Eroare la adaugarea angajatului (verifica CNP/Username/Email unic): "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificaAngajat()
    {
        int row=tblAngajati.getSelectedRow();
        if(row==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza un angajat din tabel pentru modificare!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idAngajatSelectat=(int)modelAngajati.getValueAt(row,0);
        String nume=txtNume.getText().trim();
        String prenume=txtPrenume.getText().trim();
        String cnp=txtCnp.getText().trim();
        String rol=(String)cmbRol.getSelectedItem();
        String ghiseuLabel=(String)cmbGhiseu.getSelectedItem();
        String username=txtUsername.getText().trim();
        String email=txtEmail.getText().trim();
        String parolaNoua=new String(txtParola.getPassword());

        if(nume.isEmpty()||prenume.isEmpty()||cnp.isEmpty()||username.isEmpty()||email.isEmpty()||rol==null)
        {
            JOptionPane.showMessageDialog(this,"Completeaza toate campurile obligatorii!","Date incomplete",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(!cnp.matches("\\d{13}"))
        {
            JOptionPane.showMessageDialog(this,"CNP-ul trebuie sa contina exact 13 cifre!","CNP invalid",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if("Casier".equalsIgnoreCase(rol)&&"Fara ghiseu".equals(ghiseuLabel))
        {
            JOptionPane.showMessageDialog(this,"Un Casier trebuie sa fie asignat unui ghiseu!","Ghiseu obligatoriu",JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer idGhiseu="Fara ghiseu".equals(ghiseuLabel)?null:mapGhisee.get(ghiseuLabel);
        int idRol=mapRoluri.get(rol);

        try(Connection conn=DatabaseConnection.getConnection())
        {
            conn.setAutoCommit(false);
            try
            {
                String sqlAng="UPDATE ANGAJAT SET Nume=?,Prenume=?,CNP_Angajat=?,Functie=?,Id_Ghiseu=? WHERE Id_Angajat=?";
                try(PreparedStatement ps=conn.prepareStatement(sqlAng))
                {
                    ps.setString(1,nume);
                    ps.setString(2,prenume);
                    ps.setString(3,cnp);
                    ps.setString(4,rol);
                    if(idGhiseu==null)
                    {
                        ps.setNull(5,java.sql.Types.INTEGER);
                    }
                    else
                    {
                        ps.setInt(5,idGhiseu);
                    }
                    ps.setInt(6,idAngajatSelectat);
                    ps.executeUpdate();
                }

                if(parolaNoua.isEmpty())
                {
                    String sqlUser="UPDATE UTILIZATOR SET Username=?,Email=?,Id_Rol=? WHERE Id_Angajat=?";
                    try(PreparedStatement ps=conn.prepareStatement(sqlUser))
                    {
                        ps.setString(1,username);
                        ps.setString(2,email);
                        ps.setInt(3,idRol);
                        ps.setInt(4,idAngajatSelectat);
                        ps.executeUpdate();
                    }
                }
                else
                {
                    String salt=PasswordUtils.generateSalt();
                    String hash=PasswordUtils.hashPassword(parolaNoua,salt);
                    String sqlUser="UPDATE UTILIZATOR SET Username=?,Email=?,Parola_Hash=?,Salt=?,Id_Rol=? WHERE Id_Angajat=?";
                    try(PreparedStatement ps=conn.prepareStatement(sqlUser))
                    {
                        ps.setString(1,username);
                        ps.setString(2,email);
                        ps.setString(3,hash);
                        ps.setString(4,salt);
                        ps.setInt(5,idRol);
                        ps.setInt(6,idAngajatSelectat);
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                JOptionPane.showMessageDialog(this,"Datele angajatului au fost actualizate!");
                curataFormularAngajat();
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
            JOptionPane.showMessageDialog(this,"Eroare la modificarea angajatului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void comutaStatusCont()
    {
        int row=tblAngajati.getSelectedRow();
        if(row==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza un angajat din tabel!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idAngajatSelectat=(int)modelAngajati.getValueAt(row,0);
        if(idAngajatSelectat==idManager)
        {
            JOptionPane.showMessageDialog(this,"Nu iti poti dezactiva propriul cont cu care esti autentificat!","Actiune blocata",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String statusCurent=(String)modelAngajati.getValueAt(row,9);
        int nouStatus="ACTIV".equals(statusCurent)?0:1;

        String sql="UPDATE UTILIZATOR SET Este_Activ=? WHERE Id_Angajat=?";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,nouStatus);
            ps.setInt(2,idAngajatSelectat);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,nouStatus==1?"Contul a fost activat!":"Contul a fost dezactivat!");
            incarcaAngajati();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la schimbarea statusului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void stergeAngajat()
    {
        int row=tblAngajati.getSelectedRow();
        if(row==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza un angajat din tabel!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idAngajatSelectat=(int)modelAngajati.getValueAt(row,0);
        String numeComplet=modelAngajati.getValueAt(row,1)+" "+modelAngajati.getValueAt(row,2);

        if(idAngajatSelectat==idManager)
        {
            JOptionPane.showMessageDialog(this,"Nu iti poti sterge propriul cont!","Actiune blocata",JOptionPane.WARNING_MESSAGE);
            return;
        }

        try(Connection conn=DatabaseConnection.getConnection())
        {
            if(areIstoricOperational(conn,idAngajatSelectat))
            {
                int opt=JOptionPane.showConfirmDialog(
                        this,
                        "Angajatul "+numeComplet+" are tranzactii sau operatiuni inregistrate in istoric si nu poate fi sters fizic.\nDoresti sa ii dezactivezi contul (Este_Activ = 0)?",
                        "Stergere blocata de istoric",
                        JOptionPane.YES_NO_OPTION
                );
                if(opt==JOptionPane.YES_OPTION)
                {
                    try(PreparedStatement ps=conn.prepareStatement("UPDATE UTILIZATOR SET Este_Activ=0 WHERE Id_Angajat=?"))
                    {
                        ps.setInt(1,idAngajatSelectat);
                        ps.executeUpdate();
                    }
                    JOptionPane.showMessageDialog(this,"Contul lui "+numeComplet+" a fost dezactivat.");
                    incarcaAngajati();
                }
                return;
            }

            int confirm=JOptionPane.showConfirmDialog(this,"Sigur doresti sa stergi definitiv angajatul "+numeComplet+"?","Confirmare stergere",JOptionPane.YES_NO_OPTION);
            if(confirm!=JOptionPane.YES_OPTION)
            {
                return;
            }

            conn.setAutoCommit(false);
            try
            {
                try(PreparedStatement psUser=conn.prepareStatement("DELETE FROM UTILIZATOR WHERE Id_Angajat=?"))
                {
                    psUser.setInt(1,idAngajatSelectat);
                    psUser.executeUpdate();
                }
                try(PreparedStatement psAng=conn.prepareStatement("DELETE FROM ANGAJAT WHERE Id_Angajat=?"))
                {
                    psAng.setInt(1,idAngajatSelectat);
                    psAng.executeUpdate();
                }
                conn.commit();
                JOptionPane.showMessageDialog(this,"Angajatul "+numeComplet+" a fost sters.");
                curataFormularAngajat();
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
            JOptionPane.showMessageDialog(this,"Eroare la stergerea angajatului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean areIstoricOperational(Connection conn,int idAngajatCautat) throws SQLException
    {
        String[] interogari={
                "SELECT COUNT(*) FROM TRANZACTIE WHERE Id_Angajat=?",
                "SELECT COUNT(*) FROM ALIMENTARE_SEIF WHERE Id_Angajat=?",
                "SELECT COUNT(*) FROM CURS_VALUTAR WHERE Id_Angajat=?",
                "SELECT COUNT(*) FROM DISCOUNT WHERE Id_Angajat=?",
                "SELECT COUNT(*) FROM CERERE_TRANSFER_BANI_SUCURSALE WHERE Id_Angajat_Solicitant=?"
        };

        for(String sql:interogari)
        {
            try(PreparedStatement ps=conn.prepareStatement(sql))
            {
                ps.setInt(1,idAngajatCautat);
                try(ResultSet rs=ps.executeQuery())
                {
                    if(rs.next()&&rs.getInt(1)>0)
                    {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void curataFormularAngajat()
    {
        txtNume.setText("");
        txtPrenume.setText("");
        txtCnp.setText("");
        if(cmbRol.getItemCount()>0)
        {
            cmbRol.setSelectedIndex(0);
        }
        cmbGhiseu.setSelectedIndex(0);
        txtUsername.setText("");
        txtEmail.setText("");
        txtParola.setText("");
        tblAngajati.clearSelection();
    }

    private void incarcaGhisee()
    {
        modelGhisee.setRowCount(0);
        String sql = "SELECT g.Id_Ghiseu, s.Nume_Sucursala, s.Oras, g.Numar_Ghiseu, g.Stare_Ghiseu, " +
                "COALESCE(GROUP_CONCAT(CONCAT(a.Nume, ' ', a.Prenume) SEPARATOR ', '), 'Fara angajat') AS Angajati " +
                "FROM GHISEU g " +
                "JOIN SUCURSALA s ON g.Id_Sucursala=s.Id_Sucursala " +
                "LEFT JOIN ANGAJAT a ON a.Id_Ghiseu=g.Id_Ghiseu " +
                "GROUP BY g.Id_Ghiseu, s.Nume_Sucursala, s.Oras, g.Numar_Ghiseu, g.Stare_Ghiseu " +
                "ORDER BY s.Nume_Sucursala, g.Numar_Ghiseu";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())
        {
            while(rs.next())
            {
                modelGhisee.addRow(new Object[]{
                        rs.getInt("Id_Ghiseu"),
                        rs.getString("Nume_Sucursala"),
                        rs.getString("Oras"),
                        "Ghiseu "+rs.getInt("Numar_Ghiseu"),
                        rs.getString("Stare_Ghiseu"),
                        rs.getString("Angajati")
                });
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea ghiseelor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adaugaGhiseu()
    {
        String sucursalaLabel=(String)cmbSucursalaGhiseu.getSelectedItem();
        String textNumar=txtNumarGhiseu.getText().trim();
        String stare=(String)cmbStareGhiseu.getSelectedItem();

        if(sucursalaLabel==null||textNumar.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Selecteaza sucursala si introdu numarul ghiseului!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int numarGhiseu;
        try
        {
            numarGhiseu=Integer.parseInt(textNumar);
            if(numarGhiseu<=0)
            {
                throw new NumberFormatException();
            }
        }
        catch(NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,"Numarul ghiseului trebuie sa fie un numar intreg mai mare ca 0!","Valoare invalida",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idSucursala=mapSucursale.get(sucursalaLabel);
        String sqlCheck="SELECT COUNT(*) FROM GHISEU WHERE Id_Sucursala=? AND Numar_Ghiseu=?";
        String sqlInsert="INSERT INTO GHISEU(Numar_Ghiseu,Stare_Ghiseu,Id_Sucursala) VALUES(?,?,?)";

        try(Connection conn=DatabaseConnection.getConnection())
        {
            try(PreparedStatement psCheck=conn.prepareStatement(sqlCheck))
            {
                psCheck.setInt(1,idSucursala);
                psCheck.setInt(2,numarGhiseu);
                try(ResultSet rs=psCheck.executeQuery())
                {
                    if(rs.next()&&rs.getInt(1)>0)
                    {
                        JOptionPane.showMessageDialog(this,"Ghiseul "+numarGhiseu+" exista deja in aceasta sucursala!","Duplicat",JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            try(PreparedStatement ps=conn.prepareStatement(sqlInsert))
            {
                ps.setInt(1,numarGhiseu);
                ps.setString(2,stare);
                ps.setInt(3,idSucursala);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,"Ghiseul "+numarGhiseu+" a fost adaugat!");
            txtNumarGhiseu.setText("");
            incarcaTot();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la adaugarea ghiseului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void comutaStareGhiseu()
    {
        int row=tblGhisee.getSelectedRow();
        if(row==-1)
        {
            JOptionPane.showMessageDialog(this,"Selecteaza un ghiseu din tabel!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idGhiseuSelectat=(int)modelGhisee.getValueAt(row,0);
        String stareCurenta=(String)modelGhisee.getValueAt(row,4);
        String stareNoua="ACTIV".equals(stareCurenta)?"INACTIV":"ACTIV";

        String sql="UPDATE GHISEU SET Stare_Ghiseu=? WHERE Id_Ghiseu=?";
        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setString(1,stareNoua);
            ps.setInt(2,idGhiseuSelectat);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Starea ghiseului a fost schimbata in "+stareNoua+".");
            incarcaTot();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la modificarea starii ghiseului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }
}