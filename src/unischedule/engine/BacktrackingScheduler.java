package unischedule.engine;
import java.util.*;
import java.util.function.*;
import static unischedule.model.Model.*;
/** Bounded randomized multi-start backtracking, MRV ordering and soft-cost ranking. */
public final class BacktrackingScheduler implements SchedulingStrategy {
    public String name(){return "Constraint-aware backtracking";}
    public Schedule generate(Project p,BooleanSupplier cancelled,Consumer<String> progress){
        if(p.courses().isEmpty())return new Schedule(List.of(),false,0,"Add course offerings first.");
        if(p.sessions().size()>500)throw new IllegalArgumentException("Desktop demo supports up to 500 sessions per week");
        List<Allocation> locks=p.schedule().allocations().stream().filter(Allocation::locked).toList();
        List<String> errors=Constraints.validate(p,locks,false);if(!errors.isEmpty())throw new IllegalArgumentException("Invalid locked allocations: "+errors.get(0));
        Set<Session> fixed=new HashSet<>();for(Allocation a:locks)fixed.add(a.session());
        Map<Session,List<Allocation>> domains=new LinkedHashMap<>();for(Session s:p.sessions()){if(cancelled.getAsBoolean())return p.schedule();if(!fixed.contains(s))domains.put(s,Constraints.candidates(p,s));}
        // Known static impossibility: continue with a valid partial result for other sessions.
        List<Session> impossible=domains.entrySet().stream().filter(e->e.getValue().isEmpty()).map(Map.Entry::getKey).toList();for(Session s:impossible)domains.remove(s);
        long end=System.nanoTime()+p.settings().timeLimitSeconds()*1_000_000_000L;List<Allocation> best=new ArrayList<>(locks);int bestScore=Constraints.score(p,best);long totalNodes=0;
        for(int a=0;a<p.settings().attempts()&&!cancelled.getAsBoolean()&&System.nanoTime()<end;a++){
            progress.accept("Search attempt "+(a+1)+" / "+p.settings().attempts());
            long now=System.nanoTime();long deadline=Math.min(end,now+Math.max(50_000_000L,(end-now)/(p.settings().attempts()-a)));
            Search search=new Search(p,domains,locks,deadline,cancelled,new Random(173L+a*7919L));search.run(new ArrayList<>(domains.keySet()));totalNodes+=search.nodes;
            int s=Constraints.score(p,search.best);if(search.best.size()>best.size()||(search.best.size()==best.size()&&s<bestScore)){best=search.best;bestScore=s;}
            if(best.size()==p.sessions().size()&&bestScore==0)break;
        }
        boolean complete=best.size()==p.sessions().size();String note=(cancelled.getAsBoolean()?"Cancelled; ":"")+(complete?"Complete valid timetable":"Partial timetable; search could not place all sessions")+". "+totalNodes+" search nodes."+(impossible.isEmpty()?"":" No eligible static slot for: "+impossible);
        return new Schedule(best,complete,bestScore,note);
    }
    private static final class Search {
        final Project p;final Map<Session,List<Allocation>> domains;final Constraints.Occupancy occupancy;final List<Allocation> path;List<Allocation> best;final long deadline;final BooleanSupplier cancelled;final Random random;long nodes;
        Search(Project p,Map<Session,List<Allocation>> d,List<Allocation> locks,long deadline,BooleanSupplier cancelled,Random r){this.p=p;domains=d;this.deadline=deadline;this.cancelled=cancelled;random=r;occupancy=new Constraints.Occupancy(p);path=new ArrayList<>(locks);best=new ArrayList<>(locks);for(Allocation a:locks)occupancy.add(a);}
        boolean stop(){return cancelled.getAsBoolean()||System.nanoTime()>deadline||nodes>=150_000;}
        boolean run(List<Session> remaining){nodes++;if(path.size()>best.size())best=new ArrayList<>(path);if(remaining.isEmpty())return true;if(stop())return false;
            Session chosen=null;List<Allocation> options=null;
            // Minimum remaining values (MRV). Identical sessions of the same offering need only one representative.
            Set<String> examined=new HashSet<>();for(Session s:remaining){if(!examined.add(s.courseId()))continue;List<Allocation> available=new ArrayList<>();for(Allocation a:domains.get(s))if(occupancy.fits(a))available.add(a);if(options==null||available.size()<options.size()){chosen=s;options=available;}if(options.isEmpty())break;}
            if(options==null)return false;if(options.isEmpty())return false;
            Map<Allocation,Integer> rank=new HashMap<>();for(Allocation a:options)rank.put(a,occupancy.localCost(a)*10+random.nextInt(14));options.sort(Comparator.comparingInt(rank::get));
            List<Session> next=new ArrayList<>(remaining);next.remove(chosen);for(Allocation a:options){if(stop())break;occupancy.add(a);path.add(a);if(run(next))return true;path.remove(path.size()-1);occupancy.remove(a);}return false;
        }
    }
}
