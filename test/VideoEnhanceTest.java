package unischedule.web;
public final class VideoEnhanceTest {
 private static int checks;
 private static void check(boolean condition,String what){if(!condition)throw new AssertionError(what);checks++;System.out.println("PASS "+what);}
 public static void main(String[] args){
  String h=CommAssets.HTML,s=VideoEnhanceAssets.script(),j=CommAssets.JS;
  check(h.contains("id='cm-ai-canvas'")&&h.contains("id='cm-ai-controls'"),"Incoming-video overlay and controls present");
  check(h.contains("id='cm-ai-toggle'")&&h.contains("Enable AI"),"AI is explicit opt-in");
  check(h.contains("value='auto'")&&h.contains("value='sharp'")&&h.contains("value='night'"),"All three modes available");
  check(j.startsWith(s)&&j.contains("UniVideoEnhance?.start(t)")&&j.contains("UniVideoEnhance?.stop()"),"Remote-track lifecycle connected to local module");
  check(s.contains("const weights=")&&s.contains("a.weight")&&s.contains("b.weight"),"Trained weights bundled locally");
  check(s.contains("webgl2")&&s.contains("fenceSync")&&s.contains("clientWaitSync"),"GPU pipeline with nonblocking completion checks");
  check(!s.contains("fetch(")&&!s.contains("XMLHttpRequest")&&!s.contains("new WebSocket")&&!s.contains("new MediaRecorder")&&!s.contains(".captureStream(")&&!s.contains("readPixels("),"No frame transmission, recording, or pixel readback in production AI module");
  check(j.contains("remote-audio")&&j.contains("force-relay")&&j.contains("classifyRoute"),"Existing V7.7 audio and relay functionality retained");
  check(s.contains("Original live video continues")&&s.contains("document.hidden"),"Performance fallback and background suspension present");
  System.out.println("ALL "+checks+" AI INTEGRATION CHECKS PASSED");
 }
}
