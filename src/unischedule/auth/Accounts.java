package unischedule.auth;

import java.sql.*;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import static unischedule.model.Model.*;

/** Application identities, independent of the MySQL connection account. */
public final class Accounts {
 private Accounts() {}
 public enum Role { ADMIN, FACULTY, STUDENT }
 public record User(String username, Role role, String entityId, boolean enabled) {
  public boolean admin(){return role==Role.ADMIN;}
  public boolean mayView(Course c){return admin() || (role==Role.FACULTY ? Objects.equals(entityId,c.facultyId()) : Objects.equals(entityId,c.batchId()));}
 }
 private static final int ITERATIONS=600000;
 private static final SecureRandom RANDOM=new SecureRandom();
 private static byte[] derive(char[] p,byte[] salt,int iterations) throws GeneralSecurityException {
  PBEKeySpec spec=new PBEKeySpec(p,salt,iterations,256);
  try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}finally{spec.clearPassword();}
 }
 public static String hash(char[] p)throws GeneralSecurityException {
  if(p.length<10||p.length>128)throw new IllegalArgumentException("Use a password of 10–128 characters.");
  byte[] salt=new byte[16];RANDOM.nextBytes(salt);byte[] key=derive(p,salt,ITERATIONS);
  try{return "pbkdf2-sha256$"+ITERATIONS+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(key);}finally{Arrays.fill(key,(byte)0);}
 }
 public static boolean verify(char[] p,String encoded)throws GeneralSecurityException {
  if(p.length>128)return false;
  try{String[] parts=encoded.split("\\$",-1);if(parts.length!=4||!parts[0].equals("pbkdf2-sha256"))return false;int iterations=Integer.parseInt(parts[1]);if(iterations<100000||iterations>2000000)return false;
   byte[] salt=Base64.getDecoder().decode(parts[2]),expected=Base64.getDecoder().decode(parts[3]);if(salt.length!=16||expected.length!=32)return false;byte[] actual=derive(p,salt,iterations);try{return MessageDigest.isEqual(actual,expected);}finally{Arrays.fill(actual,(byte)0);}
  }catch(IllegalArgumentException e){return false;}
 }
 public static String username(String name){String n=name.strip().toLowerCase(Locale.ROOT);if(!n.matches("[a-z0-9_.-]{3,64}"))throw new IllegalArgumentException("Username must be 3–64 letters, digits, dots, underscores or hyphens.");return n;}
 private static User read(ResultSet r)throws SQLException{return new User(r.getString("username"),Role.valueOf(r.getString("role")),r.getString("entity_id"),r.getBoolean("enabled"));}
 public static User authenticate(Connection c,String name,char[] p)throws Exception {
  try(PreparedStatement s=c.prepareStatement("SELECT * FROM app_users WHERE username=?")){s.setString(1,username(name));try(ResultSet r=s.executeQuery()){if(r.next() && verify(p,r.getString("password_hash")) && r.getBoolean("enabled"))return read(r);}}
  throw new SecurityException("Invalid username or password, or account disabled.");
 }
 public static void requireActive(Connection c,User u)throws SQLException {try(PreparedStatement s=c.prepareStatement("SELECT * FROM app_users WHERE username=?")){s.setString(1,u.username());try(ResultSet r=s.executeQuery()){if(r.next()&&read(r).equals(u)&&u.enabled())return;}}throw new SecurityException("Account changed or disabled. Log in again.");}
 public static void requireAdmin(Connection c,User u)throws SQLException{requireActive(c,u);if(!u.admin())throw new SecurityException("Administrator access required.");}
 public static List<User> list(Connection c,User admin)throws SQLException {requireAdmin(c,admin);List<User> out=new ArrayList<>();try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT username,role,entity_id,enabled FROM app_users ORDER BY username")){while(r.next())out.add(read(r));}return out;}
 private static void insert(Connection c,String name,char[] password,Role role,String entity)throws Exception {try(PreparedStatement s=c.prepareStatement("INSERT INTO app_users(username,password_hash,role,entity_id) VALUES(?,?,?,?)")){s.setString(1,username(name));s.setString(2,hash(password));s.setString(3,role.name());s.setString(4,entity);s.executeUpdate();}}
 public static void bootstrap(Connection c,String name,char[] p)throws Exception {
  // Only a database administrator running the setup tool should initialize accounts.
  // Fixed initial username prevents duplicate bootstrap on concurrent empty installations.
  if(!username(name).equals("admin"))throw new IllegalArgumentException("Initial username must be admin.");
  try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM app_users")){r.next();if(r.getInt(1)!=0)throw new IllegalStateException("Accounts already exist. Use the administrator account manager.");}
  insert(c,name,p,Role.ADMIN,null);
 }
 public static void create(Connection c,User admin,String name,char[] p,Role role,String id,Project saved)throws Exception {
  requireAdmin(c,admin);if(role==Role.FACULTY)saved.faculty(id);if(role==Role.STUDENT)saved.batch(id);insert(c,name,p,role,role==Role.ADMIN?null:id);
 }
 public static void reset(Connection c,User admin,String name,char[] p)throws Exception {requireAdmin(c,admin);try(PreparedStatement s=c.prepareStatement("UPDATE app_users SET password_hash=? WHERE username=?")){s.setString(1,hash(p));s.setString(2,username(name));if(s.executeUpdate()==0)throw new IllegalArgumentException("Unknown account.");}}
 public static void setEnabled(Connection c,User admin,String name,boolean enabled)throws SQLException {requireAdmin(c,admin);if(username(name).equals(admin.username()))throw new IllegalArgumentException("You cannot disable your own account.");try(PreparedStatement s=c.prepareStatement("UPDATE app_users SET enabled=? WHERE username=?")){s.setBoolean(1,enabled);s.setString(2,username(name));s.executeUpdate();}}
 public static void changePassword(Connection c,User user,char[] old,char[] next)throws Exception {requireActive(c,user);authenticate(c,user.username(),old);try(PreparedStatement s=c.prepareStatement("UPDATE app_users SET password_hash=? WHERE username=?")){s.setString(1,hash(next));s.setString(2,user.username());s.executeUpdate();}}
}
