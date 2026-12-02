package unischedule.web;

/** V8.2 checks: search-engine metadata (SEO) and HD video / full-screen call features. */
public class SiteSearchTest {
 static int n;
 static void ok(boolean v,String msg){if(!v)throw new AssertionError(msg);n++;System.out.println("PASS "+msg);}
 public static void main(String[] args){
  String base=SiteMeta.siteUrl(null);
  ok(base.equals("https://unischedule-web.onrender.com"),"Default public address is the Render site");
  ok(SiteMeta.siteUrl("https://www.example.edu/").equals("https://www.example.edu")&&SiteMeta.siteUrl("http://insecure.example").equals(base)&&SiteMeta.siteUrl("https://x.example/<script>").equals(base),"SITE_URL override accepts only plain https origins");
  String robots=SiteMeta.robots(base);
  ok(robots.contains("Allow: /$")&&robots.contains("Disallow: /?")&&robots.contains("Disallow: /api/")&&robots.contains("Sitemap: "+base+"/sitemap.xml"),"robots.txt allows the home page, blocks private URLs and lists the sitemap");
  String map=SiteMeta.sitemap(base);
  ok(map.startsWith("<?xml")&&map.contains("<loc>"+base+"/</loc>")&&!map.contains("page="),"Sitemap lists only the public home page");
  String home=SiteMeta.head(true,base),priv=SiteMeta.head(false,base);
  ok(home.contains("name='description'")&&home.contains("rel='canonical' href='"+base+"/'")&&home.contains("index, follow")&&!home.contains("noindex"),"Home page has description, canonical link and is indexable");
  ok(home.contains("application/ld+json")&&home.contains("\"@type\":\"WebSite\"")&&home.contains("\"name\":\"UniSchedule\"")&&home.contains("og:site_name"),"Structured data gives Google the site name UniSchedule");
  ok(!home.contains("</script><")||home.indexOf("</script>")==home.lastIndexOf("</script>"),"Structured data block is closed exactly once");
  ok(priv.contains("noindex")&&!priv.contains("canonical")&&!priv.contains("ld+json"),"Signed-in and parameterised pages are not indexed");
  ok(SiteMeta.title(true,"Sign in").startsWith("UniSchedule PRO")&&SiteMeta.title(false,"timetable").equals("timetable | UniSchedule PRO"),"Search title on home, normal titles elsewhere");
  ok(SiteMeta.ICON.startsWith("<svg")&&!SiteMeta.ICON.contains("<script"),"Site icon is a static SVG");
  ok(SiteMeta.DESCRIPTION.length()>=120&&SiteMeta.DESCRIPTION.length()<=320&&SiteMeta.DESCRIPTION.contains("UniSchedule"),"Meta description length suits search results");
  String h=CommAssets.HTML,j=CommAssets.JS,c=CommAssets.CSS;
  ok(h.contains("id='cm-full'")&&j.contains("requestFullscreen")&&j.contains("webkitRequestFullscreen")&&j.contains("fullFallback"),"Full-screen button with native API and iPhone fallback");
  ok(j.contains("dblclick")&&j.contains("pointerup")&&j.contains("e.key==='f'"),"Double-click, double-tap and F key toggle full screen");
  ok(c.contains("#cm-call.cm-full")&&c.contains("cm-idle")&&j.contains("exitFull()"),"Full-screen layout auto-hides controls and exits when the call ends");
  ok(h.contains("id='cm-pip'")&&j.contains("requestPictureInPicture")&&j.contains("exitPictureInPicture"),"Picture-in-picture pop-out");
  ok(h.contains("id='cm-vquality'")&&h.contains("value='hd'")&&h.contains("value='saver'"),"Quality selector: Auto, HD 1080p, Data saver");
  ok(j.contains("hd:{w:1920,h:1080")&&j.contains("auto:{w:1280,h:720")&&!j.contains("width:{ideal:640,max:1280}"),"Camera captures 720p by default and 1080p in HD mode");
  ok(j.contains("setCodecPreferences")&&j.contains("video/vp9"),"VP9 preferred for sharper video at the same bitrate");
  ok(j.contains("direct:4000000")&&j.contains("direct:2000000")&&j.contains("degradationPreference"),"Higher bitrate caps with quality-specific degradation preference");
  ok(j.contains("JSON.stringify({t:'q',v})")&&j.contains("m.t==='q'"),"Quality choice is synced to the other device over the call data channel");
  ok(j.contains("qualityLimitationReason==='cpu'")&&j.contains("CAP_STEPS"),"Busy devices step down capture size automatically");
  ok(h.contains("id='cm-vstats'")&&j.contains("Incoming ")&&j.contains("fmtRate"),"Live incoming resolution, fps, bitrate and codec shown");
  ok(c.contains("#cm-local[data-facing=user]{transform:scaleX(-1)}"),"Front-camera self view mirrored like other video apps");
  ok(!j.contains("localStorage")&&!j.contains("MediaRecorder"),"Still no browser storage or recording");
  System.out.println("ALL "+n+" SEARCH AND VIDEO CHECKS PASSED");
 }
}
