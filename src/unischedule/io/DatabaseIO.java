package unischedule.io;

import java.sql.*;
import java.util.*;
import static unischedule.model.Model.*;
import unischedule.engine.Constraints;

/** JDBC repository: one university project, stored as relational rows. */
public final class DatabaseIO {
    private DatabaseIO() {}
    public static Connection connect(String url, String user, String password) throws SQLException {
        DriverManager.setLoginTimeout(5);
        return DriverManager.getConnection(url, user, password);
    }
    public static void test(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT COUNT(*) FROM project_settings")) { r.next(); }
    }
    private static void insert(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (int i=0;i<values.length;i++) p.setObject(i+1,values[i]);
            p.executeUpdate();
        }
    }
    @FunctionalInterface public interface SaveHook {void run(Connection c) throws SQLException;}
    public static void save(Connection c, Project project) throws SQLException {save(c,project,x->{});}
    public static void save(Connection c, Project project,SaveHook hook) throws SQLException {
        List<String> errors=Constraints.validate(project,project.schedule().allocations(),project.schedule().complete());
        if(!errors.isEmpty()) throw new SQLException("Invalid timetable: " + errors.get(0));
        c.setAutoCommit(false);
        try {
            // Serialize competing writers via the singleton settings row; initialize it if needed.
            try(Statement s=c.createStatement()) {
                s.executeUpdate("INSERT INTO project_settings VALUES (1,5,7,4,6,TRUE,TRUE,TRUE,5,8,FALSE,0,'Not generated') ON CONFLICT (id) DO NOTHING");
                for(String table:List.of("allocations","courses","rooms","batches","faculty")) s.executeUpdate("DELETE FROM "+table);
            }
            for(Faculty f:project.faculty()) insert(c,"INSERT INTO faculty VALUES (?,?,?,?,?)",f.id(),f.name(),f.department(),slotsText(f.unavailable()),slotsText(f.preferred()));
            for(Batch b:project.batches()) insert(c,"INSERT INTO batches VALUES (?,?,?,?)",b.id(),b.name(),b.department(),b.size());
            for(Room r:project.rooms()) insert(c,"INSERT INTO rooms VALUES (?,?,?,?,?)",r.id(),r.name(),r.capacity(),r.kind().name(),slotsText(r.unavailable()));
            for(Course x:project.courses()) insert(c,"INSERT INTO courses VALUES (?,?,?,?,?,?,?)",x.id(),x.name(),x.batchId(),x.facultyId(),x.kind().name(),x.sessions(),x.duration());
            for(Allocation a:project.schedule().allocations()) insert(c,"INSERT INTO allocations VALUES (?,?,?,?,?,?)",a.session().courseId(),a.session().number(),a.roomId(),a.start().day().name(),a.start().period(),a.locked());
            Settings t=project.settings(); Schedule s=project.schedule();
            insert(c,"UPDATE project_settings SET days=?,periods=?,lunch=?,max_daily=?,spread=?,preferences=?,compact=?,attempts=?,time_limit_seconds=?,complete=?,score=?,note=? WHERE id=1",t.days(),t.periods(),t.lunch(),t.maxDaily(),t.spread(),t.preferences(),t.compact(),t.attempts(),t.timeLimitSeconds(),s.complete(),s.score(),s.note());
            hook.run(c);
            c.commit();
        } catch(SQLException|RuntimeException e) { c.rollback(); throw e; }
        finally { c.setAutoCommit(true); }
    }
    @FunctionalInterface private interface Mapper<T> {T map(ResultSet r)throws SQLException;}
    private static <T> List<T> query(Connection c,String sql,Mapper<T> mapper)throws SQLException {
        List<T> result=new ArrayList<>();
        try(Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){while(r.next())result.add(mapper.map(r));}
        return result;
    }
    public static Project load(Connection c)throws SQLException {
        c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
        c.setAutoCommit(false);
        try {
            List<Settings> settings=query(c,"SELECT * FROM project_settings WHERE id=1",r->new Settings(r.getInt("days"),r.getInt("periods"),r.getInt("lunch"),r.getInt("max_daily"),r.getBoolean("spread"),r.getBoolean("preferences"),r.getBoolean("compact"),r.getInt("attempts"),r.getInt("time_limit_seconds")));
            if(settings.isEmpty())throw new SQLException("No saved project. Use Save to MySQL first.");
            List<Faculty> f=query(c,"SELECT * FROM faculty ORDER BY id",r->new Faculty(r.getString("id"),r.getString("name"),r.getString("department"),parseSlots(r.getString("unavailable")),parseSlots(r.getString("preferred"))));
            List<Batch> b=query(c,"SELECT * FROM batches ORDER BY id",r->new Batch(r.getString("id"),r.getString("name"),r.getString("department"),r.getInt("size")));
            List<Room> rooms=query(c,"SELECT * FROM rooms ORDER BY id",r->{String id=r.getString("id"),n=r.getString("name");int cap=r.getInt("capacity");Set<Slot> u=parseSlots(r.getString("unavailable"));return Kind.valueOf(r.getString("kind"))==Kind.LAB?new Laboratory(id,n,cap,u):new LectureRoom(id,n,cap,u);});
            List<Course> courses=query(c,"SELECT * FROM courses ORDER BY id",r->new Course(r.getString("id"),r.getString("name"),r.getString("batch_id"),r.getString("faculty_id"),Kind.valueOf(r.getString("kind")),r.getInt("sessions"),r.getInt("duration")));
            List<Allocation> a=query(c,"SELECT * FROM allocations ORDER BY course_id,session_no",r->new Allocation(new Session(r.getString("course_id"),r.getInt("session_no")),r.getString("room_id"),new Slot(Day.valueOf(r.getString("day_code")),r.getInt("period_no")),r.getBoolean("is_locked")));
            Schedule schedule=query(c,"SELECT * FROM project_settings WHERE id=1",r->new Schedule(a,r.getBoolean("complete"),r.getInt("score"),r.getString("note"))).get(0);
            Project p=new Project(f,b,rooms,courses,settings.get(0),schedule);
            List<String> errors=Constraints.validate(p,a,schedule.complete());
            if(!errors.isEmpty())throw new SQLException("Invalid stored timetable: "+errors.get(0));
            c.commit(); return p;
        }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        finally{c.setAutoCommit(true);}
    }
}
