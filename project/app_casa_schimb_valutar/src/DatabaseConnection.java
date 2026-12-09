import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection
{
    private static final String CONFIG_FILE="db.properties";

    private static String getDatabaseUrl() throws SQLException
    {
        Properties props=new Properties();
        try(FileInputStream fis=new FileInputStream(CONFIG_FILE))
        {
            props.load(fis);
            String url=props.getProperty("db.url");
            if(url==null||url.trim().isEmpty())
            {
                throw new SQLException("Proprietatea db.url lipseste din "+CONFIG_FILE);
            }
            return url.trim();
        }
        catch(IOException e)
        {
            throw new SQLException("Nu s-a putut citi fisierul de configurare: "+CONFIG_FILE,e);
        }
    }

    public static Connection getConnection() throws SQLException
    {
        String url=getDatabaseUrl();
        Connection conn=DriverManager.getConnection(url);
        try(Statement stmt=conn.createStatement())
        {
            stmt.execute("PRAGMA foreign_keys=ON;");
        }
        return conn;
    }
}