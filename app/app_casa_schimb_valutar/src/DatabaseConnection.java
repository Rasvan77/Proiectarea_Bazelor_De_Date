import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection
{
    private static final String CONFIG_FILE="db.properties";

    private static Properties loadProperties() throws SQLException
    {
        Properties props=new Properties();
        try(FileInputStream fis=new FileInputStream(CONFIG_FILE))
        {
            props.load(fis);
            return props;
        }
        catch(IOException e)
        {
            throw new SQLException("Nu s-a putut citi fisierul de configurare: "+CONFIG_FILE,e);
        }
    }

    public static Connection getConnection() throws SQLException
    {
        Properties props=loadProperties();
        String url=props.getProperty("db.url");
        String user=props.getProperty("db.user");
        String password=props.getProperty("db.password","");

        if(url==null||url.trim().isEmpty())
        {
            throw new SQLException("Proprietatea db.url lipseste din "+CONFIG_FILE);
        }
        if(user==null||user.trim().isEmpty())
        {
            throw new SQLException("Proprietatea db.user lipseste din "+CONFIG_FILE);
        }

        return DriverManager.getConnection(url.trim(),user.trim(),password.trim());
    }
}