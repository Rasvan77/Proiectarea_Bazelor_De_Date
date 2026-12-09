import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class SchimbValutarPanel extends JPanel
{
    private int idAngajat;
    private int idGhiseu;
    private Runnable onTranzactieFinalizata;
    private JComboBox<String> cmbTipOperatie;
    private JComboBox<String> cmbValuta;
    private JTextField txtSumaValuta;
    private JLabel lblCursAplicat;
    private JLabel lblTotalRon;
    private JLabel lblInfoDiscount;
    private double procentDiscountCurent=0.0;
    private boolean necesitaAprobareCurent=false;
    private JCheckBox chkClientStrain;
    private JTextField txtCnpClient;
    private JTextField txtNumeClient;
    private JTextField txtPrenumeClient;
    private JTextField txtSerieBuletin;
    private JTextField txtCetatenie;
    private Map<String,Integer> mapIdValuta=new HashMap<>();
    private Map<String,Double> mapCursCumparare=new HashMap<>();
    private Map<String,Double> mapCursVanzare=new HashMap<>();

    public SchimbValutarPanel(int idAngajat,int idGhiseu,Runnable onTranzactieFinalizata)
    {
        this.idAngajat=idAngajat;
        this.idGhiseu=idGhiseu;
        this.onTranzactieFinalizata=onTranzactieFinalizata;

        setLayout(new BorderLayout(15,15));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JPanel continutPanel=new JPanel(new GridLayout(1,2,20,15));

        //Panou stanga: Date tranzactie valutara;
        JPanel tranzactiePanel=new JPanel(new GridBagLayout());
        tranzactiePanel.setBorder(BorderFactory.createTitledBorder("Detalii Schimb Valutar"));
        GridBagConstraints gbc=new GridBagConstraints();
        gbc.insets=new Insets(10,10,10,10);
        gbc.fill=GridBagConstraints.HORIZONTAL;

        gbc.gridx=0;
        gbc.gridy=0;
        tranzactiePanel.add(new JLabel("Tip Operatie:"),gbc);

        cmbTipOperatie=new JComboBox<>(new String[]{"CUMPARARE","VANZARE"});
        gbc.gridx=1;
        tranzactiePanel.add(cmbTipOperatie,gbc);

        gbc.gridx=0;
        gbc.gridy=1;
        tranzactiePanel.add(new JLabel("Valuta:"),gbc);

        cmbValuta=new JComboBox<>();
        gbc.gridx=1;
        tranzactiePanel.add(cmbValuta,gbc);

        gbc.gridx=0;
        gbc.gridy=2;
        tranzactiePanel.add(new JLabel("Suma Valuta:"),gbc);

        txtSumaValuta=new JTextField(14);
        gbc.gridx=1;
        tranzactiePanel.add(txtSumaValuta,gbc);

        gbc.gridx=0;
        gbc.gridy=3;
        tranzactiePanel.add(new JLabel("Curs Aplicat (RON):"),gbc);

        lblCursAplicat=new JLabel("0.0000");
        lblCursAplicat.setFont(new Font("Segoe UI",Font.BOLD,15));
        gbc.gridx=1;
        tranzactiePanel.add(lblCursAplicat,gbc);

        gbc.gridx=0;
        gbc.gridx=0;
        gbc.gridy=4;
        tranzactiePanel.add(new JLabel("Discount Aplicat:"),gbc);

        lblInfoDiscount=new JLabel("Fara discount");
        lblInfoDiscount.setForeground(new Color(148,163,184));
        gbc.gridx=1;
        tranzactiePanel.add(lblInfoDiscount,gbc);

        gbc.gridx=0;
        gbc.gridy=5;
        tranzactiePanel.add(new JLabel("Total de Plata / Incasat:"),gbc);

        lblTotalRon=new JLabel("0.00 RON");
        lblTotalRon.setFont(new Font("Segoe UI",Font.BOLD,18));
        lblTotalRon.setForeground(new Color(52,211,153));
        gbc.gridx=1;
        tranzactiePanel.add(lblTotalRon,gbc);

        JButton btnGolesteStanga=new JButton("Goleste Schimb");
        gbc.gridx=1;
        gbc.gridy=6;
        tranzactiePanel.add(btnGolesteStanga,gbc);

        //Panou dreapta: Date client si cautare in BD (romani + straini);
        JPanel clientPanel=new JPanel(new GridBagLayout());
        clientPanel.setBorder(BorderFactory.createTitledBorder("Date Client"));
        GridBagConstraints gbcC=new GridBagConstraints();
        gbcC.insets=new Insets(10,10,10,10);
        gbcC.fill=GridBagConstraints.HORIZONTAL;

        chkClientStrain=new JCheckBox("Cetatean strain (fara CNP)");
        chkClientStrain.setOpaque(false);
        chkClientStrain.setForeground(Color.WHITE);
        gbcC.gridx=1;
        gbcC.gridy=0;
        clientPanel.add(chkClientStrain,gbcC);

        gbcC.gridx=0;
        gbcC.gridy=1;
        clientPanel.add(new JLabel("CNP Client:"),gbcC);

        JPanel cnpRow=new JPanel(new BorderLayout(6,0));
        txtCnpClient=new JTextField(14);
        JButton btnCautaCnp=new JButton("Cauta");
        cnpRow.add(txtCnpClient,BorderLayout.CENTER);
        cnpRow.add(btnCautaCnp,BorderLayout.EAST);
        gbcC.gridx=1;
        clientPanel.add(cnpRow,gbcC);

        gbcC.gridx=0;
        gbcC.gridy=2;
        clientPanel.add(new JLabel("Serie Buletin / Pasaport:"),gbcC);

        JPanel serieRow=new JPanel(new BorderLayout(6,0));
        txtSerieBuletin=new JTextField(14);
        JButton btnCautaSerie=new JButton("Cauta");
        serieRow.add(txtSerieBuletin,BorderLayout.CENTER);
        serieRow.add(btnCautaSerie,BorderLayout.EAST);
        gbcC.gridx=1;
        clientPanel.add(serieRow,gbcC);

        gbcC.gridx=0;
        gbcC.gridy=3;
        clientPanel.add(new JLabel("Nume:"),gbcC);

        txtNumeClient=new JTextField(16);
        gbcC.gridx=1;
        clientPanel.add(txtNumeClient,gbcC);

        gbcC.gridx=0;
        gbcC.gridy=4;
        clientPanel.add(new JLabel("Prenume:"),gbcC);

        txtPrenumeClient=new JTextField(16);
        gbcC.gridx=1;
        clientPanel.add(txtPrenumeClient,gbcC);

        gbcC.gridx=0;
        gbcC.gridy=5;
        clientPanel.add(new JLabel("Cetatenie:"),gbcC);

        txtCetatenie=new JTextField("Română",16);
        gbcC.gridx=1;
        clientPanel.add(txtCetatenie,gbcC);

        JButton btnGolesteDreapta=new JButton("Goleste Client");
        gbcC.gridx=1;
        gbcC.gridy=6;
        clientPanel.add(btnGolesteDreapta,gbcC);

        continutPanel.add(tranzactiePanel);
        continutPanel.add(clientPanel);
        add(continutPanel,BorderLayout.CENTER);

        //Bara de jos cu butonul de finalizare;
        JPanel bottomPanel=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        JButton btnFinalizeaza=new JButton("Finalizeaza Tranzactia");
        btnFinalizeaza.setBackground(new Color(16,185,129));
        bottomPanel.add(btnFinalizeaza);
        add(bottomPanel,BorderLayout.SOUTH);

        //Evenimente recalculare automata si actiuni;
        cmbTipOperatie.addActionListener(e->calculeazaTotalSchimb());
        cmbValuta.addActionListener(e->calculeazaTotalSchimb());
        txtSumaValuta.getDocument().addDocumentListener(new javax.swing.event.DocumentListener()
        {
            public void insertUpdate(javax.swing.event.DocumentEvent e){calculeazaTotalSchimb();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){calculeazaTotalSchimb();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){calculeazaTotalSchimb();}
        });

        chkClientStrain.addActionListener(e->{
            if(chkClientStrain.isSelected())
            {
                txtCnpClient.setText("");
                txtCnpClient.setEnabled(false);
                if("Română".equalsIgnoreCase(txtCetatenie.getText().trim()))
                {
                    txtCetatenie.setText("");
                }
            }
            else
            {
                txtCnpClient.setEnabled(true);
                if(txtCetatenie.getText().trim().isEmpty())
                {
                    txtCetatenie.setText("Română");
                }
            }
        });

        btnCautaCnp.addActionListener(e->cautaClient(true));
        btnCautaSerie.addActionListener(e->cautaClient(false));
        btnGolesteStanga.addActionListener(e->curataFormularStanga());
        btnGolesteDreapta.addActionListener(e->curataFormularDreapta());
        btnFinalizeaza.addActionListener(e->executaSchimbValutar());

        incarcaValuteSchimb();
    }

    public void incarcaValuteSchimb()
    {
        String selectieAnterioara=(String)cmbValuta.getSelectedItem();
        mapIdValuta.clear();
        mapCursCumparare.clear();
        mapCursVanzare.clear();
        cmbValuta.removeAllItems();

        String sql="SELECT v.Id_Valuta,v.Simbol,c.Curs_Cumparare,c.Curs_Vanzare "+
                "FROM CURS_VALUTAR c "+
                "JOIN VALUTA v ON c.Id_Valuta=v.Id_Valuta "+
                "WHERE c.Id_Curs IN (SELECT MAX(Id_Curs) FROM CURS_VALUTAR GROUP BY Id_Valuta) "+
                "ORDER BY v.Id_Valuta";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())
        {
            while(rs.next())
            {
                String simbol=rs.getString("Simbol");
                mapIdValuta.put(simbol,rs.getInt("Id_Valuta"));
                mapCursCumparare.put(simbol,rs.getDouble("Curs_Cumparare"));
                mapCursVanzare.put(simbol,rs.getDouble("Curs_Vanzare"));
                cmbValuta.addItem(simbol);
            }

            if(selectieAnterioara!=null)
            {
                cmbValuta.setSelectedItem(selectieAnterioara);
            }
            calculeazaTotalSchimb();
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea valutelor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculeazaTotalSchimb()
    {
        String simbol=(String)cmbValuta.getSelectedItem();
        String tip=(String)cmbTipOperatie.getSelectedItem();
        if(simbol==null||tip==null)
        {
            return;
        }

        int idValuta=mapIdValuta.get(simbol);
        double cursBaza="CUMPARARE".equals(tip)?mapCursCumparare.get(simbol):mapCursVanzare.get(simbol);

        try
        {
            String textSuma=txtSumaValuta.getText().trim().replace(",",".");
            if(textSuma.isEmpty())
            {
                procentDiscountCurent=0.0;
                necesitaAprobareCurent=false;
                lblInfoDiscount.setText("Fara discount");
                lblInfoDiscount.setForeground(new Color(148,163,184));
                lblCursAplicat.setText(String.format("%.4f",cursBaza));
                lblTotalRon.setText("0.00 RON");
                return;
            }
            double suma=Double.parseDouble(textSuma);
            if(suma<=0)
            {
                procentDiscountCurent=0.0;
                necesitaAprobareCurent=false;
                lblInfoDiscount.setText("Fara discount");
                lblInfoDiscount.setForeground(new Color(148,163,184));
                lblCursAplicat.setText(String.format("%.4f",cursBaza));
                lblTotalRon.setText("0.00 RON");
                return;
            }

            verificaDiscount(idValuta,suma);

            double cursFinal=cursBaza;
            if(procentDiscountCurent>0)
            {
                cursFinal="CUMPARARE".equals(tip)
                        ?cursBaza*(1.0+procentDiscountCurent/100.0)
                        :cursBaza*(1.0-procentDiscountCurent/100.0);
                cursFinal=Math.round(cursFinal*10000.0)/10000.0;

                String textDisc=String.format("%.2f%%",procentDiscountCurent)+(necesitaAprobareCurent?" (Necesita aprobare manager)":" (Automat)");
                lblInfoDiscount.setText(textDisc);
                lblInfoDiscount.setForeground(necesitaAprobareCurent?new Color(251,191,36):new Color(52,211,153));
            }
            else
            {
                lblInfoDiscount.setText("Fara discount");
                lblInfoDiscount.setForeground(new Color(148,163,184));
            }

            lblCursAplicat.setText(String.format("%.4f",cursFinal));
            double total=suma*cursFinal;
            lblTotalRon.setText(String.format("%.2f RON",total));
        }
        catch(NumberFormatException ex)
        {
            procentDiscountCurent=0.0;
            necesitaAprobareCurent=false;
            lblInfoDiscount.setText("Fara discount");
            lblCursAplicat.setText(String.format("%.4f",cursBaza));
            lblTotalRon.setText("Suma invalida");
        }
    }

    private void verificaDiscount(int idValuta,double sumaValuta)
    {
        procentDiscountCurent=0.0;
        necesitaAprobareCurent=false;

        String sql="SELECT Procent_Discount,Necesita_Aprobare_Manager FROM DISCOUNT "+
                "WHERE Id_Valuta=? AND ? >= Suma_Minima AND (Suma_Maxima IS NULL OR ? <= Suma_Maxima) "+
                "ORDER BY Procent_Discount DESC LIMIT 1";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setInt(1,idValuta);
            ps.setDouble(2,sumaValuta);
            ps.setDouble(3,sumaValuta);
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    procentDiscountCurent=rs.getDouble("Procent_Discount");
                    necesitaAprobareCurent=rs.getInt("Necesita_Aprobare_Manager")==1;
                }
            }
        }
        catch(SQLException ignored)
        {
        }
    }

    private void cautaClient(boolean dupaCnp)
    {
        String valoareCautata=dupaCnp?txtCnpClient.getText().trim():txtSerieBuletin.getText().trim();

        if(valoareCautata.isEmpty())
        {
            JOptionPane.showMessageDialog(this,dupaCnp?"Introdu CNP-ul pentru cautare!":"Introdu Seria de Buletin / Pasaport pentru cautare!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql=dupaCnp
                ?"SELECT Nume,Prenume,CNP_Client,Serie_Buletin,Cetatenie FROM CLIENT WHERE CNP_Client=?"
                :"SELECT Nume,Prenume,CNP_Client,Serie_Buletin,Cetatenie FROM CLIENT WHERE Serie_Buletin=?";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setString(1,valoareCautata);
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    txtNumeClient.setText(rs.getString("Nume"));
                    txtPrenumeClient.setText(rs.getString("Prenume"));

                    String cnpGasit=rs.getString("CNP_Client");
                    if(cnpGasit==null||cnpGasit.trim().isEmpty())
                    {
                        chkClientStrain.setSelected(true);
                        txtCnpClient.setText("");
                        txtCnpClient.setEnabled(false);
                    }
                    else
                    {
                        chkClientStrain.setSelected(false);
                        txtCnpClient.setEnabled(true);
                        txtCnpClient.setText(cnpGasit);
                    }

                    String serieGasita=rs.getString("Serie_Buletin");
                    txtSerieBuletin.setText(serieGasita!=null?serieGasita:"");
                    txtCetatenie.setText(rs.getString("Cetatenie"));
                    JOptionPane.showMessageDialog(this,"Client gasit in baza de date!");
                }
                else
                {
                    JOptionPane.showMessageDialog(this,"Clientul nu exista. Completeaza datele si va fi salvat automat la tranzactie!","Client nou",JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la cautarea clientului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void executaSchimbValutar()
    {
        String simbol=(String)cmbValuta.getSelectedItem();
        String tipOperatie=(String)cmbTipOperatie.getSelectedItem();
        String textSuma=txtSumaValuta.getText().trim().replace(",",".");
        boolean esteStrain=chkClientStrain.isSelected();
        String cnp=esteStrain?"":txtCnpClient.getText().trim();
        String nume=txtNumeClient.getText().trim();
        String prenume=txtPrenumeClient.getText().trim();
        String serie=txtSerieBuletin.getText().trim();
        String cetatenie=txtCetatenie.getText().trim();

        if(simbol==null||textSuma.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Selecteaza valuta si introdu suma!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        double sumaValuta;
        try
        {
            sumaValuta=Double.parseDouble(textSuma);
            if(sumaValuta<=0)
            {
                throw new NumberFormatException();
            }
        }
        catch(NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,"Introdu o suma valida mai mare ca 0!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        if(nume.isEmpty()||prenume.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Completeaza Numele si Prenumele clientului!","Date client incomplete",JOptionPane.WARNING_MESSAGE);
            return;
        }

        if(esteStrain)
        {
            if(serie.isEmpty()||cetatenie.isEmpty())
            {
                JOptionPane.showMessageDialog(this,"Pentru cetatenii straini sunt obligatorii Seria Pasaport/Buletin si Cetatenia!","Date client strain incomplete",JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        else
        {
            if(cnp.isEmpty()&&serie.isEmpty())
            {
                JOptionPane.showMessageDialog(this,"Completeaza CNP-ul sau Seria de Buletin!","Date client incomplete",JOptionPane.WARNING_MESSAGE);
                return;
            }
            if(cetatenie.isEmpty())
            {
                cetatenie="Română";
            }
        }


        int idValuta=mapIdValuta.get(simbol);
        verificaDiscount(idValuta,sumaValuta);
        double cursBaza="CUMPARARE".equals(tipOperatie)?mapCursCumparare.get(simbol):mapCursVanzare.get(simbol);
        double cursAplicant=cursBaza;
        if(procentDiscountCurent>0)
        {
            double cursCuDiscount="CUMPARARE".equals(tipOperatie)
                    ?cursBaza*(1.0+procentDiscountCurent/100.0)
                    :cursBaza*(1.0-procentDiscountCurent/100.0);
            cursCuDiscount=Math.round(cursCuDiscount*10000.0)/10000.0;

            if(!necesitaAprobareCurent)
            {
                cursAplicant=cursCuDiscount;
            }
            else
            {
                int decizie=rezolvaAprobareManager(simbol,sumaValuta,procentDiscountCurent);
                if(decizie==1)
                {
                    cursAplicant=cursCuDiscount;
                }
                else if(decizie==0)
                {
                    cursAplicant=cursBaza;
                }
                else
                {
                    return;
                }
            }
        }
        double sumaTotalaRon=Math.round(sumaValuta*cursAplicant*100.0)/100.0;


        try(Connection conn=DatabaseConnection.getConnection())
        {
            conn.setAutoCommit(false);
            try
            {
                //1. Cautam clientul; daca nu exista, il adaugam in tabela CLIENT (cu CNP=NULL daca e strain);
                int idClient=obtineSauCreeazaClient(conn,nume,prenume,cnp,serie,cetatenie);

                //2. Aflam Id_Valuta pentru RON si verificam soldul disponibil la ghiseu;
                int idValutaRon=obtineIdValutaRon(conn);
                if("CUMPARARE".equals(tipOperatie))
                {
                    double soldRon=obtineSoldGhiseu(conn,idGhiseu,idValutaRon);
                    if(soldRon<sumaTotalaRon)
                    {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this,"Sold RON insuficient la ghiseu! Disponibil: "+String.format("%.2f",soldRon)+" RON","Sold insuficient",JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                else
                {
                    double soldValuta=obtineSoldGhiseu(conn,idGhiseu,idValuta);
                    if(soldValuta<sumaValuta)
                    {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this,"Sold "+simbol+" insuficient la ghiseu! Disponibil: "+String.format("%.2f",soldValuta)+" "+simbol,"Sold insuficient",JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                //3. Inseram tranzactia principala in TRANZACTIE;
                int idTranzactie;
                String sqlTranzactie="INSERT INTO TRANZACTIE(Data_Ora,Tip_Operatie,Suma_Totala,Id_Client,Id_Angajat,Id_Ghiseu) "+
                        "VALUES(datetime('now','localtime'),?,?,?,?,?)";
                try(PreparedStatement psTr=conn.prepareStatement(sqlTranzactie,Statement.RETURN_GENERATED_KEYS))
                {
                    psTr.setString(1,tipOperatie);
                    psTr.setDouble(2,sumaTotalaRon);
                    psTr.setInt(3,idClient);
                    psTr.setInt(4,idAngajat);
                    psTr.setInt(5,idGhiseu);
                    psTr.executeUpdate();

                    try(ResultSet rsKeys=psTr.getGeneratedKeys())
                    {
                        if(rsKeys.next())
                        {
                            idTranzactie=rsKeys.getInt(1);
                        }
                        else
                        {
                            throw new SQLException("Nu s-a putut genera Id_Tranzactie.");
                        }
                    }
                }

                //4. Inseram detaliile in DETALII_TRANZACTIE;
                String sqlDetalii="INSERT INTO DETALII_TRANZACTIE(Suma_Valuta,Curs_Aplicant,Valoare_Calculata,Id_Tranzactie,Id_Valuta) "+
                        "VALUES(?,?,?,?,?)";
                try(PreparedStatement psDet=conn.prepareStatement(sqlDetalii))
                {
                    psDet.setDouble(1,sumaValuta);
                    psDet.setDouble(2,cursAplicant);
                    psDet.setDouble(3,sumaTotalaRon);
                    psDet.setInt(4,idTranzactie);
                    psDet.setInt(5,idValuta);
                    psDet.executeUpdate();
                }

                //5. Actualizam soldurile din SOLD_GHISEU;
                if("CUMPARARE".equals(tipOperatie))
                {
                    actualizeazaSoldGhiseu(conn,idGhiseu,idValuta,sumaValuta);
                    actualizeazaSoldGhiseu(conn,idGhiseu,idValutaRon,-sumaTotalaRon);
                }
                else
                {
                    actualizeazaSoldGhiseu(conn,idGhiseu,idValuta,-sumaValuta);
                    actualizeazaSoldGhiseu(conn,idGhiseu,idValutaRon,sumaTotalaRon);
                }

                conn.commit();
                JOptionPane.showMessageDialog(this,"Tranzactie inregistrata cu succes! (#"+idTranzactie+")\nTotal: "+String.format("%.2f",sumaTotalaRon)+" RON");
                curataFormularStanga();
                curataFormularDreapta();
                if(onTranzactieFinalizata!=null)
                {
                    onTranzactieFinalizata.run();
                }
            }
            catch(SQLException ex)
            {
                conn.rollback();
                throw ex;
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la salvarea tranzactiei: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private int rezolvaAprobareManager(String simbol,double suma,double procent)
    {
        JPanel panel=new JPanel(new GridLayout(3,2,8,8));
        JTextField txtUser=new JTextField();
        JPasswordField txtPass=new JPasswordField();

        panel.add(new JLabel("Discount "+String.format("%.2f%%",procent)+" ("+String.format("%.2f",suma)+" "+simbol+")"));
        panel.add(new JLabel("Necesita aprobare Manager:"));
        panel.add(new JLabel("Username / Email Manager:"));
        panel.add(txtUser);
        panel.add(new JLabel("Parola Manager:"));
        panel.add(txtPass);

        Object[] optiuni={"Aproba cu cont Manager","Continua fara discount","Anuleaza"};
        int alegere=JOptionPane.showOptionDialog(
                this,
                panel,
                "Aprobare Discount",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                optiuni,
                optiuni[0]
        );

        if(alegere==1)
        {
            return 0;
        }
        if(alegere!=0)
        {
            return -1;
        }

        String user=txtUser.getText().trim();
        String parola=new String(txtPass.getPassword());
        if(user.isEmpty()||parola.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Completeaza username-ul si parola managerului!","Aprobare respinsa",JOptionPane.WARNING_MESSAGE);
            return -1;
        }

        String sql="SELECT u.Parola_Hash,u.Salt FROM UTILIZATOR u "+
                "JOIN ROL r ON u.Id_Rol=r.Id_Rol "+
                "WHERE (u.Username=? OR u.Email=?) AND u.Este_Activ=1 AND r.Denumire_Rol='Manager'";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setString(1,user);
            ps.setString(2,user);
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    String hash=rs.getString("Parola_Hash");
                    String salt=rs.getString("Salt");
                    if(PasswordUtils.verifyPassword(parola,salt,hash))
                    {
                        return 1;
                    }
                }
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la verificarea managerului: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
            return -1;
        }

        JOptionPane.showMessageDialog(this,"Date invalide sau contul introdus nu are rol de Manager!","Aprobare esuata",JOptionPane.ERROR_MESSAGE);
        return -1;
    }

    private int obtineSauCreeazaClient(Connection conn,String nume,String prenume,String cnp,String serie,String cetatenie) throws SQLException
    {
        String sqlCauta=!cnp.isEmpty()
                ?"SELECT Id_Client FROM CLIENT WHERE CNP_Client=?"
                :"SELECT Id_Client FROM CLIENT WHERE Serie_Buletin=?";

        try(PreparedStatement ps=conn.prepareStatement(sqlCauta))
        {
            ps.setString(1,!cnp.isEmpty()?cnp:serie);
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    return rs.getInt("Id_Client");
                }
            }
        }

        //Clientul nu exista -> il inseram in tabela CLIENT;
        String sqlInsert="INSERT INTO CLIENT(Nume,Prenume,CNP_Client,Serie_Buletin,Cetatenie) VALUES(?,?,?,?,?)";
        try(PreparedStatement psInsert=conn.prepareStatement(sqlInsert,Statement.RETURN_GENERATED_KEYS))
        {
            psInsert.setString(1,nume);
            psInsert.setString(2,prenume);
            if(cnp.isEmpty())
            {
                psInsert.setNull(3,java.sql.Types.VARCHAR);
            }
            else
            {
                psInsert.setString(3,cnp);
            }
            if(serie.isEmpty())
            {
                psInsert.setNull(4,java.sql.Types.VARCHAR);
            }
            else
            {
                psInsert.setString(4,serie);
            }
            psInsert.setString(5,cetatenie);
            psInsert.executeUpdate();

            try(ResultSet rsKeys=psInsert.getGeneratedKeys())
            {
                if(rsKeys.next())
                {
                    return rsKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Nu s-a putut salva clientul nou.");
    }

    private int obtineIdValutaRon(Connection conn) throws SQLException
    {
        String sql="SELECT Id_Valuta FROM VALUTA WHERE Simbol='RON'";
        try(PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())
        {
            if(rs.next())
            {
                return rs.getInt("Id_Valuta");
            }
        }
        throw new SQLException("Valuta RON nu a fost gasita in tabela VALUTA.");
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

    private void curataFormularStanga()
    {
        cmbTipOperatie.setSelectedIndex(0);
        if(cmbValuta.getItemCount()>0)
        {
            cmbValuta.setSelectedIndex(0);
        }
        txtSumaValuta.setText("");
        calculeazaTotalSchimb();
    }

    private void curataFormularDreapta()
    {
        chkClientStrain.setSelected(false);
        txtCnpClient.setEnabled(true);
        txtCnpClient.setText("");
        txtSerieBuletin.setText("");
        txtNumeClient.setText("");
        txtPrenumeClient.setText("");
        txtCetatenie.setText("Română");
    }
}