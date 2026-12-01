package unischedule.web;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.nio.charset.StandardCharsets;

/** Server-only token. Each accepted participant gets short-lived relay credentials. */
final class TurnixIce {
 private static final URI ENDPOINT=URI.create("https://turnix.io/api/v1/credentials/ice");
 private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).followRedirects(HttpClient.Redirect.NEVER).build();
 static String config(String fallback){return config(fallback,System.getenv("TURNIX_API_TOKEN"),ENDPOINT);}
 static String config(String fallback,String token,URI endpoint){
  String base="{\"servers\":"+fallback;
  if(token==null||token.isBlank())return base+",\"warning\":\"TURNIX_API_TOKEN is not configured; direct connections only unless static TURN is configured.\"}";
  try{
   HttpRequest request=HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(8)).header("Authorization","Bearer "+token.strip()).header("Content-Type","application/json").header("Accept","application/json").POST(HttpRequest.BodyPublishers.ofString("{\"ttl\":3600}")).build();
   HttpResponse<byte[]> response=HTTP.send(request,HttpResponse.BodyHandlers.ofByteArray());
   if(response.statusCode()!=200)return warning(base,response.statusCode());
   byte[] data=response.body();if(data.length>16000)return warning(base,0);
   String raw=new String(data,StandardCharsets.UTF_8).strip();
   // Provider's successful JSON is passed as a JSON-escaped string, never interpolated as executable code.
   // Do not return provider errors, token or logs. Browser validates RTCIceServer structure.
   if(!raw.startsWith("{")||!raw.endsWith("}")||!raw.contains("\"iceServers\"")||raw.contains(token.strip()))return warning(base,0);
   return base+",\"turnixJson\":"+OptionalServices.json(raw)+"}";
  }catch(InterruptedException e){Thread.currentThread().interrupt();return warning(base,0);}catch(Exception e){return warning(base,0);}
 }
 private static String warning(String base,int status){String msg=switch(status){case 401,403->"Turnix authentication failed; replace or verify the server token.";case 429->"Turnix quota or rate limit reached; check the Turnix dashboard.";default->"Turnix relay unavailable; attempting direct connection.";};return base+",\"warning\":"+OptionalServices.json(msg)+"}";}
}
