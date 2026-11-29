package unischedule.auth;
import java.sql.*;
import java.util.Arrays;
import unischedule.io.DatabaseIO;
/** In-memory local database connection credentials; never written to disk. */
public final class SessionContext implements AutoCloseable {
 public final Accounts.User user;
 private final String url,dbUser;private final char[] password;
 public SessionContext(Accounts.User user,String url,String dbUser,char[] password){this.user=user;this.url=url;this.dbUser=dbUser;this.password=password.clone();}
 public Connection connect()throws SQLException{return DatabaseIO.connect(url,dbUser,new String(password));}
 public void close(){Arrays.fill(password,'\0');}
}
