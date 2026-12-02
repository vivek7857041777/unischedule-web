package unischedule.web;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Search-engine support: robots.txt, sitemap.xml, site icon and head tags.
 * Only the public sign-in home page is indexable; every signed-in or parameterised page is marked noindex.
 */
final class SiteMeta {
 static final String SITE_NAME="UniSchedule";
 static final String HOME_TITLE="UniSchedule PRO – University Timetable, Attendance & Academic Management";
 static final String DESCRIPTION="UniSchedule PRO is a university academic management web app with automatic timetable generation, attendance with QR check-in, exam scheduling, academic records, notifications, messages and secure audio/video calls for admins, faculty and students.";
 private static final String DEFAULT_URL="https://unischedule-web.onrender.com";
 static final String ICON="<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'><rect width='64' height='64' rx='14' fill='#1c609b'/><path d='M19 14h8v21a5 5 0 0 0 10 0V14h8v21a13 13 0 0 1-26 0z' fill='#fff'/></svg>";
 static final String CSS=".hero-points{list-style:none;padding:0;margin:22px 0 8px;display:grid;gap:9px}.hero-points li{position:relative;padding-left:26px;color:#e3f0fd;font-size:16px}.hero-points li:before{content:'';position:absolute;left:0;top:7px;width:14px;height:8px;border-left:3px solid #7fd1a8;border-bottom:3px solid #7fd1a8;transform:rotate(-45deg)}.login-hero .hero-tag{display:inline-block;align-self:flex-start;margin-top:8px;padding:4px 12px;border:1px solid #ffffff40;border-radius:999px;color:#cfe4f9;font-size:13px}@media(max-width:800px){.login-shell{grid-template-columns:1fr}.login-hero{padding:34px 24px}.hero-points li{font-size:15px}}";

 /** Public site address for canonical links; override with SITE_URL (https only) after adding a custom domain. */
 static String siteUrl(){return siteUrl(System.getenv("SITE_URL"));}
 static String siteUrl(String configured){String v=configured==null?"":configured.strip();if(!v.matches("https://[A-Za-z0-9.-]+(:[0-9]{2,5})?/?"))v=DEFAULT_URL;return v.endsWith("/")?v.substring(0,v.length()-1):v;}

 static String robots(String base){return "User-agent: *\nAllow: /$\nDisallow: /?\nDisallow: /api/\nDisallow: /action\nDisallow: /export\nDisallow: /backup\n\nSitemap: "+base+"/sitemap.xml\n";}
 static String sitemap(String base){return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\"><url><loc>"+base+"/</loc><changefreq>weekly</changefreq><priority>1.0</priority></url></urlset>\n";}

 /** The only page meant for search results: the signed-out home page without query parameters. */
 static boolean publicHome(HttpExchange x,boolean signedIn,boolean demo){String q=x.getRequestURI().getRawQuery();return !signedIn&&!demo&&"GET".equals(x.getRequestMethod())&&"/".equals(x.getRequestURI().getPath())&&(q==null||q.isEmpty());}
 static String title(boolean home,String title){return home?HOME_TITLE:title+" | UniSchedule PRO";}

 static String head(boolean home){return head(home,siteUrl());}
 static String head(boolean home,String base){
  String common="<link rel='icon' href='/favicon.svg' type='image/svg+xml'><meta name='theme-color' content='#102c49'><meta name='application-name' content='"+SITE_NAME+"'>";
  if(!home)return common+"<meta name='robots' content='noindex, nofollow'>";
  String url=base+"/";
  String json="[{\"@context\":\"https://schema.org\",\"@type\":\"WebSite\",\"name\":\""+SITE_NAME+"\",\"alternateName\":[\"UniSchedule PRO\",\"UniSchedule Web\"],\"url\":\""+url+"\"},"
   +"{\"@context\":\"https://schema.org\",\"@type\":\"WebApplication\",\"name\":\"UniSchedule PRO\",\"url\":\""+url+"\",\"applicationCategory\":\"EducationalApplication\",\"operatingSystem\":\"Web browser\",\"description\":\""+DESCRIPTION+"\",\"offers\":{\"@type\":\"Offer\",\"price\":\"0\",\"priceCurrency\":\"INR\"}}]";
  return common+"<meta name='description' content='"+WebApp.e(DESCRIPTION)+"'><meta name='robots' content='index, follow'><link rel='canonical' href='"+WebApp.e(url)+"'>"
   +"<meta property='og:type' content='website'><meta property='og:site_name' content='"+SITE_NAME+"'><meta property='og:title' content='"+WebApp.e(HOME_TITLE)+"'><meta property='og:description' content='"+WebApp.e(DESCRIPTION)+"'><meta property='og:url' content='"+WebApp.e(url)+"'><meta name='twitter:card' content='summary'>"
   +"<script type='application/ld+json'>"+json+"</script>";
 }

 /** Serves robots.txt, sitemap.xml and the icon before any session check. Returns true when handled. */
 static boolean serve(HttpExchange x,String path)throws IOException{
  String m=x.getRequestMethod();if(!m.equals("GET")&&!m.equals("HEAD"))return false;
  switch(path){
   case "/robots.txt"->WebApp.send(x,200,"text/plain; charset=utf-8",robots(siteUrl()).getBytes(StandardCharsets.UTF_8));
   case "/sitemap.xml"->WebApp.send(x,200,"application/xml; charset=utf-8",sitemap(siteUrl()).getBytes(StandardCharsets.UTF_8));
   case "/favicon.svg"->WebApp.send(x,200,"image/svg+xml",ICON.getBytes(StandardCharsets.UTF_8));
   case "/favicon.ico"->{x.getResponseHeaders().set("Location","/favicon.svg");x.getResponseHeaders().set("Cache-Control","no-store");x.sendResponseHeaders(301,-1);x.close();}
   default->{return false;}
  }
  return true;
 }
}
