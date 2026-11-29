package unischedule.model;
import java.util.*;
import static unischedule.model.Model.*;
public final class SampleData {
    private SampleData(){}
    public static Project create(){
        List<Faculty> f=List.of(
            new Faculty("F01","Dr. Mehta","CSE",parseSlots("MON:1,FRI:7"),parseSlots("TUE:2,WED:2")),
            new Faculty("F02","Prof. Rao","CSE",parseSlots("TUE:1,THU:7"),parseSlots("MON:2,FRI:2")),
            new Faculty("F03","Dr. Singh","CSE",parseSlots("WED:1"),parseSlots("MON:3,THU:3")),
            new Faculty("F04","Prof. Sharma","Mathematics",parseSlots("FRI:1"),parseSlots("TUE:3")),
            new Faculty("F05","Dr. Khan","ECE",parseSlots("MON:7"),parseSlots("WED:5")),
            new Faculty("F06","Prof. Das","CSE",parseSlots("THU:1"),parseSlots("FRI:5")));
        List<Batch> b=List.of(new Batch("CSE5A","CSE Semester V - A","CSE",42),new Batch("CSE5B","CSE Semester V - B","CSE",38),new Batch("ECE5","ECE Semester V","ECE",32));
        List<Room> r=List.of(new LectureRoom("R101","Lecture Hall 101",60,Set.of()),new LectureRoom("R102","Lecture Hall 102",45,parseSlots("WED:7")),new LectureRoom("R201","Lecture Hall 201",35,Set.of()),new Laboratory("L01","Computer Lab 1",50,Set.of()),new Laboratory("L02","Computer Lab 2",40,parseSlots("MON:1")));
        List<Course> c=new ArrayList<>();for(String batch:List.of("CSE5A","CSE5B")){String suffix=batch.endsWith("A")?"A":"B";c.add(new Course("JAVA-"+suffix,"Object Oriented Java",batch,"F01",Kind.LECTURE,3,1));c.add(new Course("JLAB-"+suffix,"Java Programming Lab",batch,"F01",Kind.LAB,1,2));c.add(new Course("DBMS-"+suffix,"Database Systems",batch,"F02",Kind.LECTURE,3,1));c.add(new Course("DLAB-"+suffix,"DBMS Lab",batch,"F02",Kind.LAB,1,2));c.add(new Course("OS-"+suffix,"Operating Systems",batch,"F03",Kind.LECTURE,3,1));c.add(new Course("MATH-"+suffix,"Probability",batch,"F04",Kind.LECTURE,3,1));c.add(new Course("NET-"+suffix,"Computer Networks",batch,"F06",Kind.LECTURE,2,1));}
        c.add(new Course("DSP-E","Digital Signal Processing","ECE5","F05",Kind.LECTURE,4,1));c.add(new Course("DSPL-E","DSP Lab","ECE5","F05",Kind.LAB,2,2));c.add(new Course("MATH-E","Probability","ECE5","F04",Kind.LECTURE,3,1));c.add(new Course("JAVA-E","Java Programming","ECE5","F01",Kind.LECTURE,2,1));c.add(new Course("NET-E","Computer Networks","ECE5","F06",Kind.LECTURE,3,1));
        return new Project(f,b,r,c,Settings.defaults(),Schedule.empty());
    }
}
