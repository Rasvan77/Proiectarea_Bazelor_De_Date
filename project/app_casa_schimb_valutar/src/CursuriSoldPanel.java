import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CursuriSoldPanel extends JPanel
{
    private int idGhiseu;
    private DefaultTableModel modelCursuri;
    private DefaultTableModel modelSold;

    public CursuriSoldPanel(int idGhiseu)
    {
        this.idGhiseu=idGhiseu;

        setLayout(new BorderLayout(15,15));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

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
        add(tabelePanel,BorderLayout.CENTER);

        JPanel bottomPanel=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnActualizeaza=new JButton("Actualizeaza Datele");
        btnActualizeaza.addActionListener(e->incarcaSituatie());
        bottomPanel.add(btnActualizeaza);
        add(bottomPanel,BorderLayout.SOUTH);

        incarcaSituatie();
    }

    public void incarcaSituatie()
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
}