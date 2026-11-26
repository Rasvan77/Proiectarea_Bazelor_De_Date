import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CasierForm extends JFrame
{
    private int idAngajat;
    private String numeComplet;
    private int idGhiseu;
    private CardLayout cardLayout;
    private JPanel paginiPanel;
    private DefaultTableModel modelCursuri;
    private DefaultTableModel modelSold;

    public CasierForm(int idAngajat,String numeComplet,int idGhiseu)
    {
        this.idAngajat=idAngajat;
        this.numeComplet=numeComplet;
        this.idGhiseu=idGhiseu;

        setTitle("Casa de Schimb Valutar - Panou Casier");
        setSize(980,620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel=new JPanel(new BorderLayout());

        JPanel topBar=new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10,15,10,15));
        topBar.setBackground(new Color(26,27,34));

        JLabel lblInfo=new JLabel("Casier: "+numeComplet+" | Ghiseu ID: "+idGhiseu);
        lblInfo.setForeground(Color.WHITE);
        lblInfo.setFont(new Font("Segoe UI",Font.BOLD,14));
        topBar.add(lblInfo,BorderLayout.WEST);

        JPanel menuButtonsPanel=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        menuButtonsPanel.setOpaque(false);

        JButton btnDeconectare=new JButton("Deconectare");
        btnDeconectare.setBackground(new Color(220,38,38));
        JButton btnTransfer=new JButton("Seif & Transfer");
        JButton btnSituatie=new JButton("Cursuri & Sold");
        JButton btnSchimb=new JButton("Schimb Valutar");

        menuButtonsPanel.add(btnDeconectare);
        menuButtonsPanel.add(btnTransfer);
        menuButtonsPanel.add(btnSituatie);
        menuButtonsPanel.add(btnSchimb);

        topBar.add(menuButtonsPanel,BorderLayout.EAST);
        mainPanel.add(topBar,BorderLayout.NORTH);

        cardLayout=new CardLayout();
        paginiPanel=new JPanel(cardLayout);

        paginiPanel.add(creeazaPaginaTest("Pagina 1: Schimb Valutar"),"SCHIMB");
        paginiPanel.add(creeazaPaginaSituatie(),"SITUATIE");
        paginiPanel.add(creeazaPaginaTest("Pagina 3: Seif si Transfer Sucursale"),"TRANSFER");

        btnSchimb.addActionListener(e->cardLayout.show(paginiPanel,"SCHIMB"));
        btnSituatie.addActionListener(e->{
            incarcaSituatie();
            cardLayout.show(paginiPanel,"SITUATIE");
        });
        btnTransfer.addActionListener(e->cardLayout.show(paginiPanel,"TRANSFER"));
        btnDeconectare.addActionListener(e->{
            new LoginForm();
            dispose();
        });

        mainPanel.add(paginiPanel,BorderLayout.CENTER);
        setContentPane(mainPanel);

        incarcaSituatie();
        setVisible(true);
    }
    private JPanel creeazaPaginaSituatie()
    {
        JPanel panel=new JPanel(new BorderLayout(15,15));
        panel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JPanel tabelePanel=new JPanel(new GridLayout(1,2,15,15));

        String[] colCursuri={"Simbol","Valuta","Cumparare","Vanzare","Curs BNR","Actualizat la"};
        modelCursuri=new DefaultTableModel(colCursuri,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblCursuri=new JTable(modelCursuri);
        tblCursuri.setRowHeight(26);
        tblCursuri.getColumnModel().getColumn(0).setPreferredWidth(55);
        tblCursuri.getColumnModel().getColumn(1).setPreferredWidth(115);
        tblCursuri.getColumnModel().getColumn(2).setPreferredWidth(75);
        tblCursuri.getColumnModel().getColumn(3).setPreferredWidth(70);
        tblCursuri.getColumnModel().getColumn(4).setPreferredWidth(70);
        tblCursuri.getColumnModel().getColumn(5).setPreferredWidth(85);

        JPanel leftBox=new JPanel(new BorderLayout());
        leftBox.setBorder(BorderFactory.createTitledBorder("Cursuri Valutare Active"));
        leftBox.add(new JScrollPane(tblCursuri),BorderLayout.CENTER);

        String[] colSold={"Simbol","Valuta","Suma Disponibila","Ultima Actualizare"};
        modelSold=new DefaultTableModel(colSold,0)
        {
            @Override
            public boolean isCellEditable(int row,int column)
            {
                return false;
            }
        };
        JTable tblSold=new JTable(modelSold);
        tblSold.setRowHeight(26);
        JPanel rightBox=new JPanel(new BorderLayout());
        rightBox.setBorder(BorderFactory.createTitledBorder("Sold Numerar Ghiseu"));
        rightBox.add(new JScrollPane(tblSold),BorderLayout.CENTER);

        tabelePanel.add(leftBox);
        tabelePanel.add(rightBox);
        panel.add(tabelePanel,BorderLayout.CENTER);

        JPanel bottomPanel=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnActualizeaza=new JButton("Actualizeaza Datele");
        btnActualizeaza.addActionListener(e->incarcaSituatie());
        bottomPanel.add(btnActualizeaza);
        panel.add(bottomPanel,BorderLayout.SOUTH);

        return panel;
    }

    private void incarcaSituatie()
    {
        modelCursuri.setRowCount(0);
        modelSold.setRowCount(0);

        String sqlCursuri="SELECT v.Simbol,v.Denumire_Valuta,c.Curs_Cumparare,c.Curs_Vanzare,c.Curs_BNR,c.Data_Ora "+
                "FROM CURS_VALUTAR c "+
                "JOIN VALUTA v ON c.Id_Valuta=v.Id_Valuta "+
                "WHERE c.Id_Curs IN (SELECT MAX(Id_Curs) FROM CURS_VALUTAR GROUP BY Id_Valuta) "+
                "ORDER BY v.Id_Valuta";

        String sqlSold="SELECT v.Simbol,v.Denumire_Valuta,s.Suma_Disponibila,s.Data_Ultima_Actualizare "+
                "FROM SOLD_GHISEU s "+
                "JOIN VALUTA v ON s.Id_Valuta=v.Id_Valuta "+
                "WHERE s.Id_Ghiseu=? "+
                "ORDER BY v.Id_Valuta";

        try(Connection conn=DatabaseConnection.getConnection())
        {
            try(PreparedStatement psCurs=conn.prepareStatement(sqlCursuri);
                ResultSet rsCurs=psCurs.executeQuery())
            {
                while(rsCurs.next())
                {
                    String dataCurs=rsCurs.getString("Data_Ora");
                    if(dataCurs!=null&&dataCurs.contains(" "))
                    {
                        dataCurs=dataCurs.split(" ")[0];
                    }

                    modelCursuri.addRow(new Object[]{
                            rsCurs.getString("Simbol"),
                            rsCurs.getString("Denumire_Valuta"),
                            String.format("%.4f",rsCurs.getDouble("Curs_Cumparare")),
                            String.format("%.4f",rsCurs.getDouble("Curs_Vanzare")),
                            String.format("%.4f",rsCurs.getDouble("Curs_BNR")),
                            dataCurs
                    });
                }
            }

            try(PreparedStatement psSold=conn.prepareStatement(sqlSold))
            {
                psSold.setInt(1,idGhiseu);
                try(ResultSet rsSold=psSold.executeQuery())
                {
                    while(rsSold.next())
                    {
                        String dataSold=rsSold.getString("Data_Ultima_Actualizare");
                        if(dataSold!=null&&dataSold.contains(" "))
                        {
                            dataSold=dataSold.split(" ")[0];
                        }

                        modelSold.addRow(new Object[]{
                                rsSold.getString("Simbol"),
                                rsSold.getString("Denumire_Valuta"),
                                String.format("%.2f",rsSold.getDouble("Suma_Disponibila")),
                                dataSold
                        });
                    }
                }
            }
        }
        catch(SQLException ex)
        {
            JOptionPane.showMessageDialog(this,"Eroare la incarcarea datelor: "+ex.getMessage(),"Eroare SQL",JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel creeazaPaginaTest(String titlu)
    {
        JPanel panel=new JPanel(new GridBagLayout());
        JLabel lbl=new JLabel(titlu);
        lbl.setFont(new Font("Segoe UI",Font.BOLD,20));
        panel.add(lbl);
        return panel;
    }
}