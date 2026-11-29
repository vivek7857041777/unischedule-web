package unischedule.model;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/** Domain model: immutable entities, encapsulated state and room inheritance. */
public final class Model {
    private Model() {}
    public enum Day { MON, TUE, WED, THU, FRI, SAT }
    public enum Kind { LECTURE, LAB }
    public record Slot(Day day, int period) implements Serializable {
        public Slot { Objects.requireNonNull(day); if(period<1 || period>8) throw new IllegalArgumentException("Period must be 1–8"); }
        public String toString(){return day+":"+period;}
        public static Slot parse(String s){String[] p=s.strip().toUpperCase(Locale.ROOT).split(":"); if(p.length!=2) throw new IllegalArgumentException("Use MON:1 format"); return new Slot(Day.valueOf(p[0].strip()),Integer.parseInt(p[1].strip()));}
    }
    public static Set<Slot> parseSlots(String s){Set<Slot> out=new LinkedHashSet<>(); if(!s.isBlank()) for(String x:s.split(",")) out.add(Slot.parse(x)); return out;}
    public static String slotsText(Set<Slot> s){return s.stream().sorted(Comparator.comparing(Slot::day).thenComparingInt(Slot::period)).map(Slot::toString).collect(Collectors.joining(", "));}
    public record Faculty(String id,String name,String department,Set<Slot> unavailable,Set<Slot> preferred) implements Serializable {
        public Faculty {id=required(id,"Faculty ID"); name=required(name,"Name"); department=required(department,"Department"); unavailable=Set.copyOf(unavailable); preferred=Set.copyOf(preferred); if(!Collections.disjoint(unavailable,preferred)) throw new IllegalArgumentException("Preferred slots cannot be unavailable");}
        public boolean available(Slot s){return !unavailable.contains(s);}
    }
    public record Batch(String id,String name,String department,int size) implements Serializable {
        public Batch {id=required(id,"Batch ID");name=required(name,"Batch name");department=required(department,"Department");positive(size,"Batch size");}
    }
    public abstract static class Room implements Serializable {
        private static final long serialVersionUID=1L;
        private final String id,name; private final int capacity; private final Set<Slot> unavailable;
        protected Room(String id,String name,int capacity,Set<Slot> unavailable){this.id=required(id,"Room ID");this.name=required(name,"Room name");positive(capacity,"Capacity");this.capacity=capacity;this.unavailable=Set.copyOf(unavailable);}
        public String id(){return id;} public String name(){return name;} public int capacity(){return capacity;} public Set<Slot> unavailable(){return unavailable;}
        public boolean available(Slot s){return !unavailable.contains(s);}
        public abstract Kind kind();
        public boolean supports(Kind k,int size){return kind()==k && capacity>=size;}
    }
    public static final class LectureRoom extends Room {private static final long serialVersionUID=1L; public LectureRoom(String id,String name,int cap,Set<Slot> u){super(id,name,cap,u);} public Kind kind(){return Kind.LECTURE;}}
    public static final class Laboratory extends Room {private static final long serialVersionUID=1L; public Laboratory(String id,String name,int cap,Set<Slot> u){super(id,name,cap,u);} public Kind kind(){return Kind.LAB;}}
    /** A subject offering represents one course, one batch and one assigned teacher. */
    public record Course(String id,String name,String batchId,String facultyId,Kind kind,int sessions,int duration) implements Serializable {
        public Course {id=required(id,"Course ID");name=required(name,"Course name");batchId=required(batchId,"Batch ID");facultyId=required(facultyId,"Faculty ID");Objects.requireNonNull(kind);positive(sessions,"Sessions/week");positive(duration,"Duration");if(sessions>40||duration>4)throw new IllegalArgumentException("Maximum 40 sessions and 4 periods per session");}
    }
    public record Session(String courseId,int number) implements Serializable {public Session {if(number<1)throw new IllegalArgumentException("Session number");} public String toString(){return courseId+" #"+number;}}
    public record Allocation(Session session,String roomId,Slot start,boolean locked) implements Serializable {public Allocation withLock(boolean b){return new Allocation(session,roomId,start,b);}}
    public record Settings(int days,int periods,int lunch,int maxDaily,boolean spread,boolean preferences,boolean compact,int attempts,int timeLimitSeconds) implements Serializable {
        public Settings {if(days<5||days>6||periods<4||periods>8||lunch<0||lunch>periods||maxDaily<1||maxDaily>periods||attempts<1||attempts>20||timeLimitSeconds<1||timeLimitSeconds>60)throw new IllegalArgumentException("Invalid scheduling settings");}
        public static Settings defaults(){return new Settings(5,7,4,6,true,true,true,5,8);}
        public List<Day> activeDays(){return List.of(Day.values()).subList(0,days);}
        public List<Slot> slots(){List<Slot> out=new ArrayList<>();for(Day d:activeDays())for(int p=1;p<=periods;p++)if(p!=lunch)out.add(new Slot(d,p));return out;}
    }
    public record Schedule(List<Allocation> allocations,boolean complete,int score,String note) implements Serializable {public Schedule {allocations=List.copyOf(allocations);} public static Schedule empty(){return new Schedule(List.of(),false,0,"Not generated");}}
    /** All editable data in one serializable project; immutable snapshots for worker threads. */
    public static final class Project implements Serializable {
        private static final long serialVersionUID=1L;
        private final List<Faculty> faculty; private final List<Batch> batches; private final List<Room> rooms; private final List<Course> courses; private final Settings settings; private final Schedule schedule;
        public Project(List<Faculty> f,List<Batch>b,List<Room>r,List<Course>c,Settings s,Schedule t){faculty=List.copyOf(f);batches=List.copyOf(b);rooms=List.copyOf(r);courses=List.copyOf(c);settings=Objects.requireNonNull(s);schedule=Objects.requireNonNull(t);unique(faculty.stream().map(Faculty::id).toList(),"faculty");unique(batches.stream().map(Batch::id).toList(),"batch");unique(rooms.stream().map(Room::id).toList(),"room");unique(courses.stream().map(Course::id).toList(),"course");for(Course x:courses){faculty(x.facultyId());batch(x.batchId());}}
        public List<Faculty> faculty(){return faculty;} public List<Batch> batches(){return batches;} public List<Room> rooms(){return rooms;} public List<Course> courses(){return courses;} public Settings settings(){return settings;} public Schedule schedule(){return schedule;}
        public Faculty faculty(String id){return faculty.stream().filter(x->x.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown faculty: "+id));}
        public Batch batch(String id){return batches.stream().filter(x->x.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown batch: "+id));}
        public Room room(String id){return rooms.stream().filter(x->x.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown room: "+id));}
        public Course course(String id){return courses.stream().filter(x->x.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown course: "+id));}
        public Project withSchedule(Schedule s){return new Project(faculty,batches,rooms,courses,settings,s);}
        public Project withSettings(Settings s){return new Project(faculty,batches,rooms,courses,s,Schedule.empty());}
        public Project withData(List<Faculty>f,List<Batch>b,List<Room>r,List<Course>c){return new Project(f,b,r,c,settings,Schedule.empty());}
        public List<Session> sessions(){List<Session> x=new ArrayList<>();for(Course c:courses)for(int i=1;i<=c.sessions();i++)x.add(new Session(c.id(),i));return x;}
        public static Project empty(){return new Project(List.of(),List.of(),List.of(),List.of(),Settings.defaults(),Schedule.empty());}
    }
    private static String required(String s,String field){if(s==null||s.isBlank())throw new IllegalArgumentException(field+" cannot be empty");return s.strip();}
    private static void positive(int n,String field){if(n<1)throw new IllegalArgumentException(field+" must be positive");}
    private static void unique(List<String> ids,String name){if(new HashSet<>(ids).size()!=ids.size())throw new IllegalArgumentException("Duplicate "+name+" ID");}
}
