import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginForm extends JFrame
{
    private JTextField txtEmail;
    private JTextField txtUsername;
    private JPasswordField txtParola;
    private JButton btnIntra;

    public LoginForm()
    {
        //Configurare fereastra;
        setTitle("Casa de Schimb Valutar - Autentificare");
        setSize(420,300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel=new JPanel(new GridBagLayout());

        //Init gbc, il folosesc pentru a arata si a plasa fiecare element de care am nevoie;
        GridBagConstraints gbc=new GridBagConstraints();
        gbc.insets=new Insets(8,8,8,8); //Spatiere intre elemente.

        JLabel lblTitlu=new JLabel("Casa de Schimb Valutar",SwingConstants.CENTER);
        lblTitlu.setFont(new Font("New Times Roman",Font.CENTER_BASELINE,18));

        gbc.gridx=0;
        gbc.gridy=0;
        gbc.gridwidth=2;
        mainPanel.add(lblTitlu,gbc);

        gbc.gridwidth=1;
        gbc.gridy=1;
        gbc.gridx=0;
        mainPanel.add(new JLabel("Email:"),gbc);

        txtEmail=new JTextField(15);
        gbc.gridx=1;
        mainPanel.add(txtEmail,gbc);

        gbc.gridy=2;
        gbc.gridx=0;
        mainPanel.add(new JLabel("Username:"),gbc);

        txtUsername=new JTextField(15);
        gbc.gridx=1;
        mainPanel.add(txtUsername,gbc);

        gbc.gridy=3;
        gbc.gridx=0;
        mainPanel.add(new JLabel("Parola:"),gbc);

        txtParola=new JPasswordField(15);
        gbc.gridx=1;
        mainPanel.add(txtParola,gbc);

        btnIntra=new JButton("Autentificare");
        gbc.gridy=4;
        gbc.gridx=0;
        gbc.gridwidth=2;
        mainPanel.add(btnIntra,gbc);

        btnIntra.addActionListener(e->autentifica());

        setContentPane(mainPanel);
        setVisible(true);
    }

    private void autentifica()
    {
        String email=txtEmail.getText().trim();
        String username=txtUsername.getText().trim();
        String parola=new String(txtParola.getPassword()).trim();

        if(email.isEmpty()||username.isEmpty()||parola.isEmpty())
        {
            JOptionPane.showMessageDialog(this,"Completeaza Email-ul, Username-ul si Parola!","Atentie",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql="SELECT u.Id_Utilizator,u.Parola_Hash,u.Salt,u.Este_Activ,"+
                "a.Id_Angajat,a.Nume,a.Prenume,a.Id_Ghiseu,r.Denumire_Rol "+
                "FROM UTILIZATOR u "+
                "JOIN ANGAJAT a ON u.Id_Angajat=a.Id_Angajat "+
                "JOIN ROL r ON u.Id_Rol=r.Id_Rol "+
                "WHERE u.Email=? AND u.Username=?";

        try(Connection conn=DatabaseConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql))
        {
            ps.setString(1,email);
            ps.setString(2,username);

            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    int esteActiv=rs.getInt("Este_Activ");
                    String salt=rs.getString("Salt");
                    String parolaHash=rs.getString("Parola_Hash");

                    if(esteActiv!=1)
                    {
                        JOptionPane.showMessageDialog(this,"Acest cont este dezactivat!","Cont inactiv",JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    if(PasswordUtils.verifyPassword(parola,salt,parolaHash))
                    {
                        int idUtilizator=rs.getInt("Id_Utilizator");
                        int idAngajat=rs.getInt("Id_Angajat");
                        String numeComplet=rs.getString("Nume")+" "+rs.getString("Prenume");
                        String rol=rs.getString("Denumire_Rol");
                        int idGhiseu=rs.getInt("Id_Ghiseu");

                        actualizeazaUltimaAutentificare(conn,idUtilizator);

                            if("Casier".equalsIgnoreCase(rol))
                            {
                                new CasierForm(idAngajat,numeComplet,idGhiseu);
                                dispose();
                            }
                            else
                            {
                                new ManagerForm(idAngajat,numeComplet);
                                dispose();
                            }
                    }
                    else
                    {
                        JOptionPane.showMessageDialog(this,"Email, Username sau Parola incorecta!","Eroare autentificare",JOptionPane.ERROR_MESSAGE);
                    }
                }
                else
                {
                    JOptionPane.showMessageDialog(this,"Email, Username sau Parola incorecta!","Eroare autentificare",JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare baza de date: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizeazaUltimaAutentificare(Connection conn,int idUtilizator)
    {
        String sqlUpdate="UPDATE UTILIZATOR SET Ultima_Autentificare=datetime('now','localtime') WHERE Id_Utilizator=?";
        try(PreparedStatement psUpdate=conn.prepareStatement(sqlUpdate))
        {
            psUpdate.setInt(1,idUtilizator);
            psUpdate.executeUpdate();
        }
        catch(SQLException ignored)
        {
        }
    }

    public static void main(String[] args)
    {
        DarkTheme.apply();
        SwingUtilities.invokeLater(()->new LoginForm());
    }
}