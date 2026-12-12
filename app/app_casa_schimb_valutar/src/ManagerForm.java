import javax.swing.*;
import java.awt.*;

public class ManagerForm extends JFrame
{
    private int idAngajat;
    private String numeComplet;
    private CardLayout cardLayout;
    private JPanel paginiPanel;
    private SeifTransferManagerPanel seifTransferPanel;
    private CursuriManagerPanel cursuriPanel;
    private AngajatiManagerPanel angajatiPanel;
    private RapoarteTranzactiiManagerPanel rapoartePanel;

    public ManagerForm(int idAngajat,String numeComplet)
    {
        this.idAngajat=idAngajat;
        this.numeComplet=numeComplet;

        setTitle("Casa de Schimb Valutar - Panou Manager");
        setSize(980,620);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel=new JPanel(new BorderLayout());

        //Bara de navigare de sus;
        JPanel topBar=new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10,15,10,15));
        topBar.setBackground(new Color(26,27,34));

        JLabel lblInfo=new JLabel("Manager: "+numeComplet+" | ID Angajat: "+idAngajat);
        lblInfo.setForeground(Color.WHITE);
        lblInfo.setFont(new Font("Segoe UI",Font.BOLD,14));
        topBar.add(lblInfo,BorderLayout.WEST);

        JPanel menuButtonsPanel=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        menuButtonsPanel.setOpaque(false);

        JButton btnDeconectare=new JButton("Deconectare");
        btnDeconectare.setBackground(new Color(220,38,38));
        JButton btnRapoarte=new JButton("Rapoarte & Tranzactii");
        JButton btnAngajati=new JButton("Angajati & Conturi");
        JButton btnTransferuri=new JButton("Aprobare Transferuri");
        JButton btnCursuri=new JButton("Cursuri Valutare");

        menuButtonsPanel.add(btnDeconectare);
        menuButtonsPanel.add(btnRapoarte);
        menuButtonsPanel.add(btnAngajati);
        menuButtonsPanel.add(btnTransferuri);
        menuButtonsPanel.add(btnCursuri);

        topBar.add(menuButtonsPanel,BorderLayout.EAST);
        mainPanel.add(topBar,BorderLayout.NORTH);

        //Container pagini modulare;
        cardLayout=new CardLayout();
        paginiPanel=new JPanel(cardLayout);

        cursuriPanel=new CursuriManagerPanel(idAngajat);
        paginiPanel.add(cursuriPanel,"CURSURI");
        seifTransferPanel=new SeifTransferManagerPanel(idAngajat);
        paginiPanel.add(seifTransferPanel,"TRANSFERURI");
        angajatiPanel=new AngajatiManagerPanel(idAngajat);
        paginiPanel.add(angajatiPanel,"ANGAJATI");
        rapoartePanel=new RapoarteTranzactiiManagerPanel(idAngajat);
        paginiPanel.add(rapoartePanel,"RAPOARTE");
        btnCursuri.addActionListener(e->{
            cursuriPanel.incarcaTot();
            cardLayout.show(paginiPanel,"CURSURI");
        });

        btnTransferuri.addActionListener(e->{
            seifTransferPanel.incarcaTot();
            cardLayout.show(paginiPanel,"TRANSFERURI");
        });

        btnAngajati.addActionListener(e->{
            angajatiPanel.incarcaTot();
            cardLayout.show(paginiPanel,"ANGAJATI");
        });

        btnRapoarte.addActionListener(e->{
            rapoartePanel.incarcaTot();
            cardLayout.show(paginiPanel,"RAPOARTE");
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