import javax.swing.*;
import java.awt.*;

public class CasierForm extends JFrame
{
    private int idAngajat;
    private String numeComplet;
    private int idGhiseu;
    private CardLayout cardLayout;
    private JPanel paginiPanel;
    private SeifTransferCasierPanel seifTransferPanel;

    private CursuriSoldPanel cursuriSoldPanel;
    private SchimbValutarPanel schimbValutarPanel;

    public CasierForm(int idAngajat,String numeComplet,int idGhiseu)
    {
        this.idAngajat=idAngajat;
        this.numeComplet=numeComplet;
        this.idGhiseu=idGhiseu;

        setTitle("Casa de Schimb Valutar - Panou Casier");
        setSize(980,620);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel=new JPanel(new BorderLayout());

        //Bara de navigare de sus;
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

        //Initializare pagini separate;
        cardLayout=new CardLayout();
        paginiPanel=new JPanel(cardLayout);

        cursuriSoldPanel=new CursuriSoldPanel(idGhiseu);
        schimbValutarPanel=new SchimbValutarPanel(idAngajat,idGhiseu,()->cursuriSoldPanel.incarcaSituatie());

        paginiPanel.add(schimbValutarPanel,"SCHIMB");
        paginiPanel.add(cursuriSoldPanel,"SITUATIE");

        cursuriSoldPanel=new CursuriSoldPanel(idGhiseu);
        schimbValutarPanel=new SchimbValutarPanel(idAngajat,idGhiseu,()->cursuriSoldPanel.incarcaSituatie());
        seifTransferPanel=new SeifTransferCasierPanel(idAngajat,idGhiseu);

        paginiPanel.add(schimbValutarPanel,"SCHIMB");
        paginiPanel.add(cursuriSoldPanel,"SITUATIE");
        paginiPanel.add(seifTransferPanel,"TRANSFER");

        btnSchimb.addActionListener(e->{
            schimbValutarPanel.incarcaValuteSchimb();
            cardLayout.show(paginiPanel,"SCHIMB");
        });

        btnSituatie.addActionListener(e->{
            cursuriSoldPanel.incarcaSituatie();
            cardLayout.show(paginiPanel,"SITUATIE");
        });

        btnTransfer.addActionListener(e->{
            seifTransferPanel.incarcaTot();
            cardLayout.show(paginiPanel,"TRANSFER");
        });

        btnDeconectare.addActionListener(e->{
            new LoginForm();
            dispose();
        });

        mainPanel.add(paginiPanel,BorderLayout.CENTER);
        setContentPane(mainPanel);

        maresteFonturi(mainPanel);
        setVisible(true);
    }

    private JPanel creeazaPaginaTest(String titlu)
    {
        JPanel panel=new JPanel(new GridBagLayout());
        JLabel lbl=new JLabel(titlu);
        lbl.setFont(new Font("Segoe UI",Font.BOLD,20));
        panel.add(lbl);
        return panel;
    }

    private void maresteFonturi(Container container)
    {
        for(Component comp:container.getComponents())
        {
            if(comp instanceof JLabel||comp instanceof JTextField||comp instanceof JComboBox||comp instanceof JButton||comp instanceof JCheckBox)
            {
                Font f=comp.getFont();
                if(f!=null)
                {
                    comp.setFont(f.deriveFont((float)(f.getSize()+3)));
                }
            }
            else if(comp instanceof JTable)
            {
                JTable tbl=(JTable)comp;
                Font f=tbl.getFont();
                if(f!=null)
                {
                    tbl.setFont(f.deriveFont((float)(f.getSize()+3)));
                }
                Font fh=tbl.getTableHeader().getFont();
                if(fh!=null)
                {
                    tbl.getTableHeader().setFont(fh.deriveFont(Font.BOLD,(float)(fh.getSize()+3)));
                }
                tbl.setRowHeight(32);
            }

            if(comp instanceof Container)
            {
                maresteFonturi((Container)comp);
            }
        }
    }
}