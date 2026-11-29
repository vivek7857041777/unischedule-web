package unischedule.engine;
import java.util.*;
import static unischedule.model.Model.*;
/** Shared hard constraints for generation, manual moves and independent validation. */
public final class Constraints {
    private Constraints(){}
    public static List<String> staticIssues(Project p,Allocation a){
        List<String> e=new ArrayList<>(); Course c; Room r;
        try{c=p.course(a.session().courseId());r=p.room(a.roomId());}catch(RuntimeException ex){return List.of(ex.getMessage());}
        if(a.session().number()>c.sessions())e.add("Invalid session number");
        if(!p.settings().activeDays().contains(a.start().day()))e.add("Inactive day");
        if(!r.supports(c.kind(),p.batch(c.batchId()).size()))e.add("Room type or capacity mismatch");
        for(int k=0;k<c.duration();k++){
            int t=a.start().period()+k;
            if(t>p.settings().periods()||t==p.settings().lunch()){e.add("Session crosses lunch or day end");continue;}
            Slot s=new Slot(a.start().day(),t);
            if(!p.faculty(c.facultyId()).available(s))e.add("Faculty unavailable at "+s);
            if(!r.available(s))e.add("Room unavailable at "+s);
        }
        return e;
    }
    public static final class Occupancy {
        private final Project p;
        private final Map<String,Integer> masks=new HashMap<>();
        private final Map<String,Integer> courseDays=new HashMap<>();
        private final Set<Session> assigned=new HashSet<>();
        public Occupancy(Project p){this.p=p;}
        private String key(String prefix,String id,Day d){return prefix+"\0"+id+"\0"+d;}
        private int mask(Allocation a){return ((1<<p.course(a.session().courseId()).duration())-1)<<(a.start().period()-1);}
        private List<String> keys(Allocation a){Course c=p.course(a.session().courseId());Day d=a.start().day();return List.of(key("F",c.facultyId(),d),key("B",c.batchId(),d),key("R",a.roomId(),d));}
        public boolean fits(Allocation a){if(assigned.contains(a.session()))return false;int m=mask(a);List<String> k=keys(a);for(int i=0;i<3;i++){int old=masks.getOrDefault(k.get(i),0);if((old&m)!=0)return false;if(i<2&&Integer.bitCount(old|m)>p.settings().maxDaily())return false;}return true;}
        public void add(Allocation a){int m=mask(a);for(String k:keys(a))masks.merge(k,m,(x,y)->x|y);assigned.add(a.session());courseDays.merge(key("C",a.session().courseId(),a.start().day()),1,Integer::sum);}
        public void remove(Allocation a){int m=mask(a);for(String k:keys(a))masks.compute(k,(x,y)->y&~m);assigned.remove(a.session());courseDays.merge(key("C",a.session().courseId(),a.start().day()),-1,Integer::sum);}
        public int localCost(Allocation a){Course c=p.course(a.session().courseId());Settings s=p.settings();int cost=0; if(s.spread())cost+=8*courseDays.getOrDefault(key("C",c.id(),a.start().day()),0);if(s.preferences()&&!p.faculty(c.facultyId()).preferred().isEmpty())for(int k=0;k<c.duration();k++)if(!p.faculty(c.facultyId()).preferred().contains(new Slot(a.start().day(),a.start().period()+k)))cost+=2;
            if(s.compact()) {for(String key:keys(a).subList(0,2)){int old=masks.getOrDefault(key,0);cost+=3*(gaps(old|mask(a),s.lunch())-gaps(old,s.lunch()));}}
            return cost;
        }
    }
    private static int gaps(int m,int lunch){if(m==0)return 0;int lo=Integer.numberOfTrailingZeros(m),hi=31-Integer.numberOfLeadingZeros(m),g=0;for(int i=lo;i<=hi;i++)if(i+1!=lunch&&(m&(1<<i))==0)g++;return g;}
    public static List<String> validate(Project p,List<Allocation> list,boolean requireAll){List<String> e=new ArrayList<>();Occupancy o=new Occupancy(p);Set<Session> seen=new HashSet<>();for(Allocation a:list){List<String> errs=staticIssues(p,a);for(String x:errs)e.add(a.session()+": "+x);if(!errs.isEmpty())continue;if(!o.fits(a))e.add(a.session()+": duplicate, faculty/batch/room clash, or daily limit exceeded");else{o.add(a);seen.add(a.session());}}if(requireAll)for(Session s:p.sessions())if(!seen.contains(s))e.add("Missing "+s);return e;}
    public static int score(Project p,List<Allocation> list){Occupancy o=new Occupancy(p);int n=0;for(Allocation a:list){if(!staticIssues(p,a).isEmpty()||!o.fits(a))throw new IllegalArgumentException("Cannot score invalid schedule");n+=o.localCost(a);o.add(a);}return n;}
    public static List<Allocation> candidates(Project p,Session s){List<Allocation> out=new ArrayList<>();for(Slot t:p.settings().slots())for(Room r:p.rooms()){Allocation a=new Allocation(s,r.id(),t,false);if(staticIssues(p,a).isEmpty())out.add(a);}return out;}
}
