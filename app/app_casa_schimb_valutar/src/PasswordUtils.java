import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtils
{
    public static String generateSalt()
    {
        SecureRandom random=new SecureRandom();
        byte[] salt=new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String parola,String salt)
    {
        try
        {
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            String textDeCriptat=salt+parola;
            byte[] hashBytes=md.digest(textDeCriptat.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        }
        catch(NoSuchAlgorithmException e)
        {
            throw new RuntimeException("Algoritmul SHA-256 nu este disponibil",e);
        }
    }

    public static boolean verifyPassword(String parolaIntrodusa,String saltStocat,String hashStocat)
    {
        if(parolaIntrodusa==null||saltStocat==null||hashStocat==null)
        {
            return false;
        }
        String hashCalculat=hashPassword(parolaIntrodusa,saltStocat);
        return hashCalculat.equals(hashStocat);
    }
}