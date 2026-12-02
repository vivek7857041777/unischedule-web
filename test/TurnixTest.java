package unischedule.web;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class TurnixTest {
 static int count;
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);count++;System.out.println("PASS "+msg);}
 static void reject(Runnable r,String msg){try{r.run();throw new AssertionError(msg);}catch(SecurityException|IllegalArgumentException e){check(true,msg);}}
 public static void main(String[] args)throws Exception{
  AtomicInteger status=new AtomicInteger(200);String token="test-private-api-token";
  AtomicReference<String> seenIp=new AtomicReference<>(),seenBody=new AtomicReference<>();
  HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  server.createContext("/ice",x->{try{String body=new String(x.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);seenIp.set(x.getRequestHeaders().getFirst("X-TURN-CLIENT-IP"));seenBody.set(body);
   if(!("Bearer "+token).equals(x.getRequestHeaders().getFirst("Authorization"))||!x.getRequestMethod().equals("POST")||!body.startsWith("{\"ttl\":3600")){x.sendResponseHeaders(400,-1);return;}
   String result=status.get()==200?"{\"iceServers\":[{\"urls\":[\"stun:stun.turnix.io:3478\"]},{\"urls\":[\"turn:test.turnix.io:3478?transport=udp\",\"turns:test.turnix.io:443?transport=tcp\"],\"username\":\"temporary-user\",\"credential\":\"temporary-password\"}],\"expiresAt\":\"2099-01-01T00:00:00Z\"}":token;
   byte[] bytes=result.getBytes(StandardCharsets.UTF_8);x.sendResponseHeaders(status.get(),bytes.length);x.getResponseBody().write(bytes);}finally{x.close();}});
  server.start();
  try{URI endpoint=URI.create("http://127.0.0.1:"+server.getAddress().getPort()+"/ice");String base="[{\"urls\":\"stun:stun.l.google.com:19302\"}]";
   String response=TurnixIce.config(base,token,endpoint);
   check(response.contains("turnixJson")&&response.contains("temporary-password")&&!response.contains(token),"Backend POST returns temporary credentials, never API token");
   check(seenBody.get().equals("{\"ttl\":3600}")&&seenIp.get()==null,"Default request body unchanged and no client IP sent when unknown");
   TurnixIce.config(base,token,endpoint,"203.0.113.42","ap-south");
   check("203.0.113.42".equals(seenIp.get())&&seenBody.get().equals("{\"ttl\":3600,\"preferred_region\":\"ap-south\"}"),"Participant public IP and optional region sent so Turnix picks a nearby relay");
   TurnixIce.config(base,token,endpoint,"192.168.1.5","bad region\"}");
   check(seenIp.get()==null&&seenBody.get().equals("{\"ttl\":3600}"),"Private IPs and malformed region values are never forwarded");
   check(TurnixIce.publicIp("10.0.0.1")==null&&TurnixIce.publicIp("127.0.0.1")==null&&TurnixIce.publicIp("evil.example")==null&&TurnixIce.publicIp("2001:db8::1")!=null&&TurnixIce.publicIp("::1")==null,"Client IP validation accepts only public literal addresses");
   status.set(401);response=TurnixIce.config(base,token,endpoint);
   check(response.contains("authentication failed")&&!response.contains(token),"401 safe diagnostic");
   status.set(429);check(TurnixIce.config(base,token,endpoint).contains("quota"),"Quota diagnostic");
   check(TurnixIce.config(base,"",endpoint).contains("not configured"),"Missing token direct fallback");
  }finally{server.stop(0);}
  CallHub h=new CallHub();String id=h.invite("alice","bob","a","video");
  reject(()->h.authorizeIce("alice","a",id),"No credentials before consent");
  h.accept("bob","b",id);
  reject(()->h.authorizeIce("mallory","x",id),"Outsider cannot request credentials");
  reject(()->h.authorizeIce("alice","other",id),"Other tab denied credentials");
  for(int i=0;i<CallHub.MAX_ICE_REQUESTS;i++)h.authorizeIce("alice","a",id);
  reject(()->h.authorizeIce("alice","a",id),"Credential issuance bounded per call participant");
  h.authorizeIce("bob","b",id);
  h.signal("alice","a",id,"offer","sdp");
  reject(()->h.signal("alice","a",id,"restartOffer","sdp"),"Restart requires initial answer");
  reject(()->h.signal("bob","b",id,"restartRequest","{}"),"Restart request requires initial answer");
  h.signal("bob","b",id,"answer","sdp");
  h.signal("bob","b",id,"restartRequest","{}");
  h.signal("bob","b",id,"restartRequest","{}");
  check(h.poll("alice","a",0).signals().stream().filter(s->s.kind().equals("restartRequest")).count()==1,"Duplicate restart request is ignored, never queued twice");
  reject(()->h.signal("bob","b",id,"restartOffer","sdp"),"Only caller restarts");
  reject(()->h.signal("bob","b",id,"restartAnswer","sdp"),"Restart answer requires a restart offer");
  for(int i=0;i<CallHub.MAX_RESTARTS;i++){h.signal("alice","a",id,"restartOffer","sdp");h.signal("bob","b",id,"restartAnswer","sdp");}
  reject(()->h.signal("alice","a",id,"restartOffer","sdp"),"Maximum restarts per call enforced");
  reject(()->h.signal("bob","b",id,"restartRequest","{\"x\":1}"),"Restart request rejected after recovery limit");
  h.end("alice","a",id);
  reject(()->h.authorizeIce("alice","a",id),"Ended call cannot request credentials");
  System.out.println("ALL "+count+" TURNIX CHECKS PASSED");
 }
}
