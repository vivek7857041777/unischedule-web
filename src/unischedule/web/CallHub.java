package unischedule.web;

import java.util.*;
import java.util.function.LongSupplier;

/** Ephemeral one-to-one signaling; never accepts media or writes to disk/database. */
final class CallHub {
 /** Bounded recovery: ICE restarts per call and TURN credential requests per participant. */
 static final int MAX_RESTARTS=20, MAX_ICE_REQUESTS=12, MAX_QUEUE=128, MAX_REMEMBERED_SIDS=96;
 private static final Set<String> KINDS=Set.of("offer","answer","ice","restartOffer","restartAnswer","restartRequest");
 record Signal(long seq,String kind,String payload){}
 record Snapshot(String id,String peer,String mode,String state,boolean caller,List<Signal> signals){}
 private static final class Call {
  final String id=UUID.randomUUID().toString(), a,b,atab,mode;
  String btab,state="ringing"; long created, aSeen,bSeen,seq; boolean offer,answered,restartRequested; int restarts,restartAnswers,iceA,iceB;
  final List<Signal> toA=new ArrayList<>(),toB=new ArrayList<>();
  /** Client-generated ids of accepted signals, so a retried request (lost HTTP response) is not queued twice. */
  final ArrayDeque<String> sids=new ArrayDeque<>();
  Call(String a,String b,String tab,String mode,long now){this.a=a;this.b=b;atab=tab;this.mode=mode;created=aSeen=bSeen=now;}
  boolean member(String u){return a.equals(u)||b.equals(u);}
  boolean owns(String u,String tab){return a.equals(u)?atab.equals(tab):b.equals(u)&&Objects.equals(btab,tab);}
 }
 private record EndNotice(String a,String b,String atab,String btab,String message,long expires){}
 private final Map<String,EndNotice> notices=new HashMap<>();
 private final Map<String,Call> calls=new HashMap<>(); private final LongSupplier clock;
 CallHub(){this(System::currentTimeMillis);} CallHub(LongSupplier clock){this.clock=clock;}
 private void finish(Call c,String reason){calls.remove(c.id);if(notices.size()>=512)notices.remove(notices.keySet().iterator().next());notices.put(c.id,new EndNotice(c.a,c.b,c.atab,c.btab,reason,clock.getAsLong()+120000));}
 synchronized void sweep(){long now=clock.getAsLong();notices.values().removeIf(n->now>=n.expires());for(Call c:new ArrayList<>(calls.values())){if(c.state.equals("ringing")&&now-c.created>60000)finish(c,"Call was not accepted within 60 seconds.");else if(now-c.aSeen>90000||(!c.state.equals("ringing")&&now-c.bSeen>90000))finish(c,"Call ended: a device stopped contacting the signaling server.");}}
 synchronized String endReason(String user,String tab,String id){sweep();EndNotice n=notices.get(id);if(n==null)return "";if(!(n.a().equals(user)&&n.atab().equals(tab))&&!(n.b().equals(user)&&(n.btab()==null||n.btab().equals(tab))))return "";return n.message();}
 private Call find(String user){return calls.values().stream().filter(c->c.member(user)).findFirst().orElse(null);}
 synchronized String invite(String user,String peer,String tab,String mode){sweep();if(user.equals(peer)||!Set.of("audio","video").contains(mode))throw new IllegalArgumentException("Invalid call");if(find(user)!=null||find(peer)!=null)throw new IllegalArgumentException("Someone is already in a call");if(calls.size()>=80)throw new IllegalArgumentException("Call capacity reached");Call c=new Call(user,peer,tab,mode,clock.getAsLong());calls.put(c.id,c);return c.id;}
 synchronized void accept(String user,String tab,String id){sweep();Call c=calls.get(id);if(c==null||!c.b.equals(user)||!c.state.equals("ringing"))throw new IllegalArgumentException("Call no longer available");c.btab=tab;c.state="accepted";c.bSeen=clock.getAsLong();}
 synchronized void end(String user,String tab,String id){end(user,tab,id,"hangup");}
 synchronized void end(String user,String tab,String id,String reason){sweep();Call c=calls.get(id);if(c==null)return;if(!c.owns(user,tab)&&!(c.b.equals(user)&&c.state.equals("ringing")))throw new SecurityException("Not your call");String message=switch(reason){case "declined"->"The other device declined the call.";case "left"->"The other device left the call page.";case "timeout"->"The other device reported a signaling timeout.";case "media"->"The other device could not establish or recover media; check its connection diagnostics.";case "turn-auth"->"The other device reported TURN authentication failure. Check the server API token.";case "turn-quota"->"The other device reported a TURN quota or rate-limit issue.";case "turn-candidate"->"The other device could not gather a TURN relay candidate. Check network and provider.";case "turn-unavailable"->"The other device reported TURN relay unavailable.";case "setup"->"The other device reported call setup failure; check its connection diagnostics.";default->"The other device ended the call.";};finish(c,message);}
 synchronized void disconnectPair(String a,String b){for(Call c:new ArrayList<>(calls.values()))if(c.member(a)&&c.member(b))finish(c,"Call ended because communication was blocked.");}
 synchronized void disconnectUser(String u){for(Call c:new ArrayList<>(calls.values()))if(c.member(u))finish(c,"Call ended because an account signed out or became unavailable.");}
 synchronized Snapshot poll(String user,String tab,long after){sweep();Call c=find(user);if(c==null)return null;boolean a=c.a.equals(user);if(!c.owns(user,tab)&&!(c.b.equals(user)&&c.state.equals("ringing")))return null;if(a)c.aSeen=clock.getAsLong();else if(c.btab!=null)c.bSeen=clock.getAsLong();List<Signal> q=a?c.toA:c.toB;q.removeIf(signal->signal.seq()<=after);return new Snapshot(c.id,a?c.b:c.a,c.mode,c.state,a,q.stream().filter(s->s.seq()>after).toList());}
 synchronized void authorizeIce(String user,String tab,String id){sweep();Call c=calls.get(id);if(c==null||!c.owns(user,tab)||!c.state.equals("accepted"))throw new SecurityException("No active accepted call");if(c.a.equals(user)){if(c.iceA>=MAX_ICE_REQUESTS)throw new IllegalArgumentException("Credential request limit reached");c.iceA++;}else{if(c.iceB>=MAX_ICE_REQUESTS)throw new IllegalArgumentException("Credential request limit reached");c.iceB++;}}
 synchronized void signal(String user,String tab,String id,String kind,String payload){signal(user,tab,id,kind,payload,null);}
 /**
  * Relays one signal. Only the caller offers (no glare); the receiver answers or asks the caller to restart.
  * A caller may issue a newer restart offer before the previous one is answered (clients ignore stale answers),
  * so a lost answer can never deadlock recovery. Restarts stay bounded by MAX_RESTARTS.
  */
 synchronized void signal(String user,String tab,String id,String kind,String payload,String sid){
  sweep();Call c=calls.get(id);if(c==null||!c.owns(user,tab)||!c.state.equals("accepted"))throw new IllegalArgumentException("Call ended or not accepted");
  boolean a=c.a.equals(user);
  if(!KINDS.contains(kind)||payload==null||payload.isBlank()||payload.length()>(kind.equals("ice")?3000:18000))throw new IllegalArgumentException("Invalid signal");
  String key=sid==null||sid.isBlank()?null:(a?"a:":"b:")+sid;
  if(key!=null&&c.sids.contains(key))return;
  switch(kind){
   case "offer"->{if(!a||c.offer)throw new IllegalArgumentException("Unexpected offer");}
   case "answer"->{if(a||!c.offer||c.answered)throw new IllegalArgumentException("Unexpected answer");}
   case "restartOffer"->{if(!a||!c.answered)throw new IllegalArgumentException("Unexpected restart offer");if(c.restarts>=MAX_RESTARTS)throw new IllegalArgumentException("Recovery limit reached");}
   case "restartAnswer"->{if(a||c.restarts==0||c.restartAnswers>=c.restarts)throw new IllegalArgumentException("Unexpected restart answer");}
   case "restartRequest"->{if(a||!c.answered)throw new IllegalArgumentException("Unexpected restart request");if(c.restarts>=MAX_RESTARTS)throw new IllegalArgumentException("Recovery limit reached");if(c.restartRequested){remember(c,key);return;}}
   default->{}
  }
  List<Signal> q=a?c.toB:c.toA;if(q.size()>=MAX_QUEUE)throw new IllegalArgumentException("Too many signals");
  switch(kind){
   case "offer"->c.offer=true;
   case "answer"->c.answered=true;
   case "restartOffer"->{c.restarts++;c.restartRequested=false;}
   case "restartAnswer"->c.restartAnswers++;
   case "restartRequest"->c.restartRequested=true;
   default->{}
  }
  q.add(new Signal(++c.seq,kind,payload));remember(c,key);
 }
 private static void remember(Call c,String key){if(key==null)return;c.sids.addLast(key);while(c.sids.size()>MAX_REMEMBERED_SIDS)c.sids.removeFirst();}
}
