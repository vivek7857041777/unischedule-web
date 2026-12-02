package unischedule.web;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.nio.charset.StandardCharsets;

/** Server-only token. Each accepted participant gets short-lived relay credentials. */
final class TurnixIce {
 private static final URI ENDPOINT=URI.create("https://turnix.io/api/v1/credentials/ice");
 private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).followRedirects(HttpClient.Redirect.NEVER).build();
 static String config(String fallback){return config(fallback,null);}
 /** clientIp: the participant's public IP, so Turnix picks the TURN region nearest the user (not nearest the Render server). */
 static String config(String fallback,String clientIp){return config(fallback,System.getenv("TURNIX_API_TOKEN"),ENDPOINT,clientIp,System.getenv("TURNIX_PREFERRED_REGION"));}
 static String config(String fallback,String token,URI endpoint){return config(fallback,token,endpoint,null,null);}
 static String config(String fallback,String token,URI endpoint,String clientIp,String region){
  String base="{\"servers\":"+fallback;
  if(token==null||token.isBlank())return base+",\"warning\":\"TURNIX_API_TOKEN is not configured; direct connections only unless static TURN is configured.\"}";
  try{
   String body=region!=null&&region.matches("[a-z0-9-]{2,40}")?"{\"ttl\":3600,\"preferred_region\":\""+region+"\"}":"{\"ttl\":3600}";
   HttpRequest.Builder request=HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(8)).header("Authorization","Bearer "+token.strip()).header("Content-Type","application/json").header("Accept","application/json");
   String ip=publicIp(clientIp);if(ip!=null)request.header("X-TURN-CLIENT-IP",ip);
   HttpResponse<byte[]> response=HTTP.send(request.POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofByteArray());
   if(response.statusCode()!=200)return warning(base,response.statusCode());
   byte[] data=response.body();if(data.length>16000)return warning(base,0);
   String raw=new String(data,StandardCharsets.UTF_8).strip();
   // Provider's successful JSON is passed as a JSON-escaped string, never interpolated as executable code.
   // Do not return provider errors, token or logs. Browser validates RTCIceServer structure.
   if(!raw.startsWith("{")||!raw.endsWith("}")||!raw.contains("\"iceServers\"")||raw.contains(token.strip()))return warning(base,0);
   return base+",\"turnixJson\":"+OptionalServices.json(raw)+"}";
  }catch(InterruptedException e){Thread.currentThread().interrupt();return warning(base,0);}catch(Exception e){return warning(base,0);}
 }
 /** Accepts only a literal public IPv4/IPv6 address (never a host name, never private/loopback ranges). */
 static String publicIp(String raw){
  if(raw==null)return null;String ip=raw.strip();
  if(ip.matches("(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)(\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)){3}")){
   String[] p=ip.split("\\.");int a=Integer.parseInt(p[0]),b=Integer.parseInt(p[1]);
   if(a==10||a==127||a==0||a>=224||(a==169&&b==254)||(a==172&&b>=16&&b<=31)||(a==192&&b==168)||(a==100&&b>=64&&b<=127))return null;
   return ip;
  }
  if(ip.length()<=45&&ip.matches("[0-9A-Fa-f:]+")&&ip.contains(":")){String low=ip.toLowerCase();if(low.equals("::1")||low.startsWith("fe8")||low.startsWith("fe9")||low.startsWith("fea")||low.startsWith("feb")||low.startsWith("fc")||low.startsWith("fd")||low.equals("::"))return null;return ip;}
  return null;
 }
 private static String warning(String base,int status){String msg=switch(status){case 401,403->"Turnix authentication failed; replace or verify the server token.";case 429->"Turnix quota or rate limit reached; check the Turnix dashboard.";case 422->"Turnix rejected the credential request (region or plan); attempting direct connection.";default->"Turnix relay unavailable; attempting direct connection.";};return base+",\"warning\":"+OptionalServices.json(msg)+"}";}
}
