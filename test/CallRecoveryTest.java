package unischedule.web;

import java.util.concurrent.atomic.AtomicLong;

/** V8.1 signaling recovery checks: idempotent retries, trickle ICE, no restart deadlock, client/server limits in sync. */
public class CallRecoveryTest {
 static int n;
 static void ok(boolean v,String msg){if(!v)throw new AssertionError(msg);n++;System.out.println("PASS "+msg);}
 static void reject(Runnable r,String msg){try{r.run();throw new AssertionError(msg);}catch(IllegalArgumentException|SecurityException e){ok(true,msg);}}
 static long count(CallHub h,String user,String tab,String kind){return h.poll(user,tab,0).signals().stream().filter(s->s.kind().equals(kind)).count();}
 public static void main(String[] args){
  AtomicLong now=new AtomicLong(1000);CallHub h=new CallHub(now::get);
  String id=h.invite("alice","bob","a","video");h.accept("bob","b",id);
  h.signal("alice","a",id,"ice","{\"c\":[1]}","sidIce0001");
  h.signal("alice","a",id,"offer","offer-sdp","sidOffer01");
  h.signal("alice","a",id,"offer","offer-sdp","sidOffer01");
  ok(count(h,"bob","b","offer")==1,"Retried offer with the same signal id is queued once (lost HTTP response is harmless)");
  reject(()->h.signal("alice","a",id,"offer","offer-sdp","sidOffer02"),"A genuinely new second offer is still rejected");
  h.signal("bob","b",id,"ice","{\"c\":[2]}","sidOffer01");
  ok(count(h,"alice","a","ice")==1,"Signal ids are tracked per side (no cross-participant collision)");
  h.signal("bob","b",id,"answer","answer-sdp","sidAnswer1");
  h.signal("bob","b",id,"answer","answer-sdp","sidAnswer1");
  ok(count(h,"alice","a","answer")==1,"Retried answer is idempotent");
  for(int i=0;i<5;i++)h.signal("bob","b",id,"ice","{\"c\":["+i+"]}","sidTrickle"+i);
  ok(count(h,"alice","a","ice")==6,"Trickle ICE batches flow after the answer");
  h.signal("alice","a",id,"restartOffer","r1","sidRestart1");
  h.signal("alice","a",id,"restartOffer","r2","sidRestart2");
  ok(count(h,"bob","b","restartOffer")==2,"Caller can supersede an unanswered restart offer (no recovery deadlock)");
  h.signal("bob","b",id,"restartAnswer","a2","sidRAnswer2");
  h.signal("bob","b",id,"restartAnswer","a1","sidRAnswer1");
  reject(()->h.signal("bob","b",id,"restartAnswer","a3","sidRAnswer3"),"Restart answers can never exceed restart offers");
  for(int i=0;i<CallHub.MAX_REMEMBERED_SIDS+20;i++)h.signal("alice","a",id,"ice","{}","sidBound"+String.format("%04d",i));
  h.poll("bob","b",Long.MAX_VALUE);
  h.signal("alice","a",id,"ice","{}","sidBound0000");
  ok(count(h,"bob","b","ice")==1,"Remembered signal ids are bounded in RAM");
  for(int i=2;i<CallHub.MAX_RESTARTS;i++)h.signal("alice","a",id,"restartOffer","r","sidLimit"+i);
  reject(()->h.signal("alice","a",id,"restartOffer","r","sidLimitX"),"Restart budget shared across superseded offers");
  now.addAndGet(91000);h.sweep();
  ok(h.poll("alice","a",0)==null,"Heartbeat expiry still ends abandoned calls");
  long t=System.currentTimeMillis();
  ok(Communication.recentlyVerified(t-1000,t,Communication.VERIFY_TTL)&&!Communication.recentlyVerified(t-Communication.VERIFY_TTL,t,Communication.VERIFY_TTL)&&!Communication.recentlyVerified(null,t,Communication.VERIFY_TTL)&&!Communication.recentlyVerified(t+5000,t,Communication.VERIFY_TTL),"Database re-check window for RAM-only call signaling is bounded");
  ok(Communication.CALL_OPS.containsAll(java.util.Set.of("poll","signal","accept","end","ice"))&&!Communication.CALL_OPS.contains("invite")&&!Communication.CALL_OPS.contains("send")&&!Communication.CALL_OPS.contains("block"),"Invites, messages and blocking always re-check the database");
  ok(Communication.BOOT.length()>=6,"Server boot id lets clients distinguish a restart from a revoked session");
  String js=CommAssets.JS;
  ok(js.contains("MAX_RESTARTS="+CallHub.MAX_RESTARTS+","),"Client and server restart budgets match");
  ok(js.contains("addIceCandidate")&&js.contains("signal('ice'")&&!js.contains("GATHER_WAIT=20000"),"Trickle ICE replaces the 20-second non-trickle gathering wait");
  ok(js.contains("sid:nonce()")&&js.contains("SIGNAL_RETRY"),"Signals are retried with an idempotency id");
  ok(js.contains("createDataChannel('ctl'")&&js.contains("'bye'"),"Hangup is also sent in-band between browsers");
  ok(js.contains("e.boot!==boot")&&js.contains("enterSurvival"),"Connected calls survive a server restart");
  ok(js.contains("relay-failed")&&js.contains("wantRelay"),"Relay failure falls back instead of ending the call");
  ok(js.contains("'online'")&&js.contains("navigator.connection"),"Network changes trigger fast reconnection");
  ok(!js.contains("MediaRecorder")&&!js.contains("localStorage")&&!js.contains("sessionStorage")&&!js.contains("indexedDB"),"Still no recording or browser persistence API");
  System.out.println("ALL "+n+" RECOVERY CHECKS PASSED");
 }
}
