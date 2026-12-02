package unischedule.web;
/** Local, optional WebGL2 inference using bundled trained weights. */
final class VideoEnhanceAssets {
 private VideoEnhanceAssets() {}
 static String script(){return JS;}
 static final String JS="""
/* UniSchedule V8 local incoming-video enhancement. No frame upload, recording or captureStream. */
(()=>{'use strict';
const video=document.getElementById('cm-remote'),canvas=document.getElementById('cm-ai-canvas'),controls=document.getElementById('cm-ai-controls'),mode=document.getElementById('cm-ai-mode'),toggle=document.getElementById('cm-ai-toggle'),compare=document.getElementById('cm-ai-compare'),note=document.getElementById('cm-ai-status');
if(!video||!canvas||!canvas.getContext||!controls||!mode||!toggle||!compare||!note)return;
const weights={"sr":{"a.weight":[[[[-0.02685149945318699,-0.06004229933023453,0.1185527965426445],[0.33744239807128906,0.25175490975379944,0.1960882991552353],[0.24553419649600983,-0.27541831135749817,-0.3046534061431885]]],[[[-0.5732967853546143,-0.6265010237693787,-0.38813260197639465],[-0.4159325063228607,-0.0913349986076355,-0.21901839971542358],[-0.3972432017326355,-0.6312199234962463,-0.48847249150276184]]],[[[0.09599579870700836,-0.11063089966773987,-0.08885479718446732],[-0.25791049003601074,0.385035902261734,0.3491593897342682],[0.06310019642114639,0.019378799945116043,0.03288489952683449]]],[[[0.2723774015903473,-0.0340517982840538,0.07454720139503479],[-0.11002679914236069,0.3638780117034912,0.10386189818382263],[-0.22020280361175537,0.07567770034074783,-0.13331259787082672]]]],"a.bias":[-0.04675130173563957,0.06012669950723648,-0.05377430096268654,-0.04134799912571907],"b.weight":[[[[-0.05170790106058121,-0.011202000081539154,0.04600739851593971],[-0.005374600179493427,0.022963199764490128,0.033254701644182205],[-0.028907200321555138,-0.02397339977324009,0.007574500050395727]],[[-0.05979359894990921,-0.0446229986846447,-0.08243060111999512],[-0.07067809998989105,-0.05676700174808502,-0.07013189792633057],[-0.07310820370912552,-0.05082400143146515,-0.07678890228271484]],[[0.1117405965924263,-0.028852500021457672,-0.012109999544918537],[0.11812639981508255,-0.0009014999959617853,-0.07002049684524536],[-0.060572199523448944,-0.051782600581645966,0.030415799468755722]],[[-0.05209619924426079,0.016713900491595268,-0.10672760009765625],[0.03275590017437935,0.0658831000328064,0.0003628999984357506],[-0.034150999039411545,-0.015408700332045555,0.065693698823452]]],[[[-0.004385900218039751,-0.056563299149274826,0.016093600541353226],[0.005594700109213591,0.011752700433135033,0.02802789956331253],[-0.024817800149321556,-0.010128200054168701,-0.007493500132113695]],[[-0.07134909927845001,-0.0436565987765789,-0.06570330262184143],[-0.07927340269088745,-0.06077589839696884,-0.05681740120053291],[-0.08004820346832275,-0.05383419990539551,-0.06564579904079437]],[[0.015200800262391567,0.13144159317016602,-0.07834280282258987],[0.033670999109745026,0.1666685938835144,-0.10096599906682968],[-0.05355929955840111,-0.05471380054950714,0.0020403999369591475]],[[-0.06771720200777054,0.026098499074578285,-0.07799480110406876],[0.003072099993005395,0.09424649924039841,0.008539300411939621],[-0.004542300011962652,-0.04027539864182472,0.037650998681783676]]],[[[-0.05951960012316704,-0.01622230000793934,0.019624199718236923],[-0.0391806997358799,-0.010144700296223164,0.04187079891562462],[0.007568299770355225,-0.0073621999472379684,-0.01645359955728054]],[[-0.07000640034675598,-0.056853100657463074,-0.09127669781446457],[-0.069999098777771,-0.058081600815057755,-0.07288669794797897],[-0.06641999632120132,-0.03917970135807991,-0.06722410023212433]],[[-0.006723800208419561,-0.03400089964270592,0.02211170084774494],[0.16199059784412384,0.00873310025781393,-0.04482119902968407],[-0.04458079859614372,-0.06146889925003052,-0.018082600086927414]],[[-0.02924240007996559,0.0493226982653141,-0.04170069843530655],[0.03026380017399788,0.04345579817891121,-0.11046669632196426],[0.031983498483896255,0.06067290157079697,0.07670579850673676]]],[[[-0.011101899668574333,-0.047424301505088806,0.004070600029081106],[-0.005985899828374386,-0.03547250106930733,0.028918899595737457],[-0.002804799936711788,0.019944200292229652,-0.009112799540162086]],[[-0.0788692981004715,-0.05641990154981613,-0.08587609976530075],[-0.08099179714918137,-0.06191549822688103,-0.06039519980549812],[-0.08212299644947052,-0.042185500264167786,-0.049240998923778534]],[[-0.0468829981982708,0.0071748998016119,-0.038359999656677246],[0.05134269967675209,0.21207599341869354,-0.11648319661617279],[-0.07552249729633331,-0.001766099943779409,-0.04947710037231445]],[[-0.037032198160886765,0.027761999517679214,-0.01764019951224327],[-0.015263699926435947,0.08946870267391205,-0.050074201077222824],[0.014065000228583813,0.053368501365184784,0.07577899843454361]]]],"b.bias":[4.400000034365803e-05,1.0400000064691994e-05,7.080000068526715e-05,-0.00019069999689236283]},"exposure":{"a.weight":[[1.5433942079544067,0.2550187110900879,-0.33650320768356323],[-1.0286164283752441,-0.29283660650253296,0.8801242113113403],[0.30256739258766174,-0.09842409938573837,-0.8322492241859436],[0.17229770123958588,-0.22542500495910645,-0.3074238896369934],[1.6213983297348022,0.8123108148574829,-1.0893449783325195],[-0.5718435049057007,0.2224183976650238,0.20757779479026794],[-0.4759274125099182,0.5667182207107544,-0.5653830766677856],[0.10216960310935974,-0.3139308989048004,-0.44237521290779114]],"a.bias":[0.22471560537815094,0.7534307837486267,0.12095479667186737,-0.009932500310242176,0.15706869959831238,-0.027886399999260902,-0.4695635139942169,-0.48525211215019226],"b.weight":[[-0.7730026841163635,0.9691572189331055,-0.0663985013961792,0.3463220000267029,-0.5781295895576477,-0.001588099985383451,0.2383705973625183,-0.07714830338954926]],"b.bias":[0.10705439746379852]}};
const num=n=>Number(n).toFixed(8),vec=a=>'vec'+a.length+'('+a.map(num).join(',')+')';
const vertex=`#version 300 es
precision highp float;
void main(){vec2 p=vec2((gl_VertexID==2)?3.0:-1.0,(gl_VertexID==1)?3.0:-1.0);gl_Position=vec4(p,0,1);}`;
const header=`#version 300 es
precision highp float;
precision highp int;
out vec4 result;
float lum(vec3 c){return dot(c,vec3(0.299,0.587,0.114));}`;
// Low-resolution features, packed into 4 RGBA8 channels. The vertical offset is inverted
// because video uploads are flipped into GL coordinates; weights use top-down image rows.
let fcode=header+`uniform sampler2D rawVideo;uniform ivec2 size;void main(){ivec2 p=ivec2(gl_FragCoord.xy);vec4 f=${vec(weights.sr['a.bias'])};`;
for(let y=0;y<3;y++)for(let x=0;x<3;x++)fcode+=`f+=${vec(weights.sr['a.weight'].map(o=>o[0][y][x]))}*lum(texture(rawVideo,(vec2(clamp(p+ivec2(${x-1},${1-y}),ivec2(0),size-1))+.5)/vec2(size)).rgb);`;
fcode+='result=clamp(f,0.0,1.0);}';
let rcode=header+`uniform sampler2D features;uniform ivec2 size;void main(){ivec2 p=ivec2(gl_FragCoord.xy);vec4 r=${vec(weights.sr['b.bias'])};`;
for(let y=0;y<3;y++)for(let x=0;x<3;x++){
 rcode+=`{vec4 f=texelFetch(features,clamp(p+ivec2(${x-1},${1-y}),ivec2(0),size-1),0);`;
 for(let o=0;o<4;o++)rcode+=`r[${o}]+=dot(f,${vec(weights.sr['b.weight'][o].map(i=>i[y][x]))});`;
 rcode+='}';
}
rcode+='result=clamp(r,-.25,.25)*2.0+.5;}';
// A tiny learned MLP estimates exposure correction from 64 samples. Its correction is bounded
// and gently smoothed, avoiding aggressive brightening of naturally dark scenes.
let ecode=header+`uniform sampler2D rawVideo;uniform sampler2D previous;uniform bool first;void main(){vec3 s=vec3(0.0);for(int y=0;y<8;y++){for(int x=0;x<8;x++){float l=lum(texture(rawVideo,(vec2(x,y)+.5)/8.0).rgb);s+=vec3(l,l*l,step(.65,l));}}s/=64.0;s.y=sqrt(s.y);float z=${num(weights.exposure['b.bias'][0])};`;
for(let o=0;o<8;o++)ecode+=`z+=${num(weights.exposure['b.weight'][0][o])}*max(0.0,dot(s,${vec(weights.exposure['a.weight'][o])})+${num(weights.exposure['a.bias'][o])});`;
ecode+=`float gamma=1.0+1.5/(1.0+exp(-z));float boost=clamp((gamma-1.0)*.65*(1.0-smoothstep(.20,.48,s.x))*(1.0-smoothstep(.08,.40,s.z)),0.0,.8);float prev=texelFetch(previous,ivec2(0),0).r;result=vec4(first?boost:mix(prev,boost,.12),0,0,1);}`;
const displayCode=header+`uniform sampler2D rawVideo;uniform sampler2D residual;uniform sampler2D exposure;uniform ivec2 size;uniform bool superRes;uniform bool lowLight;void main(){ivec2 p=ivec2(gl_FragCoord.xy);vec2 uv=(vec2(p)+.5)/vec2(size);vec3 c=texture(rawVideo,uv).rgb;if(superRes){vec4 r=texelFetch(residual,p/2,0);int phase=(1-(p.y%2))*2+p.x%2;float delta=(r[phase]-.5)*.5;c=clamp(c+vec3(delta),0.0,1.0);}if(lowLight){float g=1.0+texelFetch(exposure,ivec2(0),0).r;float l=lum(c);float outY=pow(max(l,0.0),1.0/g);c=clamp(c+vec3(min(.26,max(0.0,outY-l))),0.0,1.0);}result=vec4(c,1);}`;
function makeRenderer(c){
 const gl=c.getContext('webgl2',{alpha:false,antialias:false,depth:false,stencil:false,preserveDrawingBuffer:true,powerPreference:'low-power',desynchronized:true});if(!gl)throw Error('WebGL2 unavailable');
 const programs=[],textures=[],fbos=[],shaders=[];let vao=null,fence=null;let iw=0,ih=0,ow=0,oh=0,viw=0,vih=0,exposureIndex=0,exposureFirst=true;
 function shader(type,code){const s=gl.createShader(type);shaders.push(s);gl.shaderSource(s,code);gl.compileShader(s);if(!gl.getShaderParameter(s,gl.COMPILE_STATUS))throw Error('AI shader compilation failed');return s;}
 function program(code){const p=gl.createProgram();programs.push(p);gl.attachShader(p,shader(gl.VERTEX_SHADER,vertex));gl.attachShader(p,shader(gl.FRAGMENT_SHADER,code));gl.linkProgram(p);if(!gl.getProgramParameter(p,gl.LINK_STATUS))throw Error('AI shader linking failed');return {p,u:new Map()};}
 function loc(p,n){if(!p.u.has(n))p.u.set(n,gl.getUniformLocation(p.p,n));return p.u.get(n);}
 function texture(filter){const t=gl.createTexture();textures.push(t);gl.bindTexture(gl.TEXTURE_2D,t);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MIN_FILTER,filter);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MAG_FILTER,filter);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_S,gl.CLAMP_TO_EDGE);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_T,gl.CLAMP_TO_EDGE);return t;}
 function allocate(t,w,h){gl.bindTexture(gl.TEXTURE_2D,t);gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA8,w,h,0,gl.RGBA,gl.UNSIGNED_BYTE,null);}
 function fb(t){const f=gl.createFramebuffer();fbos.push(f);gl.bindFramebuffer(gl.FRAMEBUFFER,f);gl.framebufferTexture2D(gl.FRAMEBUFFER,gl.COLOR_ATTACHMENT0,gl.TEXTURE_2D,t,0);return f;}
 function draw(p,target,w,h,inputs,uniforms={}){gl.bindFramebuffer(gl.FRAMEBUFFER,target);if(target&&gl.checkFramebufferStatus(gl.FRAMEBUFFER)!==gl.FRAMEBUFFER_COMPLETE)throw Error('GPU framebuffer unavailable');gl.viewport(0,0,w,h);gl.useProgram(p.p);inputs.forEach(([n,t],i)=>{gl.activeTexture(gl.TEXTURE0+i);gl.bindTexture(gl.TEXTURE_2D,t);gl.uniform1i(loc(p,n),i);});Object.entries(uniforms).forEach(([n,v])=>Array.isArray(v)?gl.uniform2i(loc(p,n),v[0],v[1]):gl.uniform1i(loc(p,n),v?1:0));gl.drawArrays(gl.TRIANGLES,0,3);}
 function destroy(){if(fence){gl.deleteSync(fence);fence=null;}for(const x of fbos)gl.deleteFramebuffer(x);for(const x of textures)gl.deleteTexture(x);for(const x of programs)gl.deleteProgram(x);for(const x of shaders)gl.deleteShader(x);if(vao)gl.deleteVertexArray(vao);}
 try{
  vao=gl.createVertexArray();gl.bindVertexArray(vao);gl.disable(gl.DEPTH_TEST);gl.disable(gl.BLEND);gl.disable(gl.DITHER);gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL,true);gl.pixelStorei(gl.UNPACK_PREMULTIPLY_ALPHA_WEBGL,false);
  const f=program(fcode),r=program(rcode),e=program(ecode),d=program(displayCode),raw=texture(gl.LINEAR),features=texture(gl.NEAREST),residual=texture(gl.NEAREST),exp=[texture(gl.NEAREST),texture(gl.NEAREST)];
  // Initialize every texture to a valid size so even unused sampler bindings remain complete.
  [raw,features,residual,...exp].forEach(t=>allocate(t,1,1));const fbo=fb(features),rbo=fb(residual),ebo=exp.map(fb);
  function render(v,plan){if(gl.isContextLost())throw Error('GPU context lost');if(fence)throw Error('Previous frame still pending');const {w,h,sr,light}=plan,nw=sr?w*2:w,nh=sr?h*2:h;
   if(ow!==nw||oh!==nh){c.width=nw;c.height=nh;ow=nw;oh=nh;}
   if(iw!==w||ih!==h){gl.activeTexture(gl.TEXTURE0);allocate(features,w,h);allocate(residual,w,h);iw=w;ih=h;exposureFirst=true;}
   gl.activeTexture(gl.TEXTURE0);gl.bindTexture(gl.TEXTURE_2D,raw);gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL,true);
   const vw=v.videoWidth||v.width,vh=v.videoHeight||v.height;
   if(viw!==vw||vih!==vh){gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,gl.RGBA,gl.UNSIGNED_BYTE,v);viw=vw;vih=vh;}else gl.texSubImage2D(gl.TEXTURE_2D,0,0,0,gl.RGBA,gl.UNSIGNED_BYTE,v);
   if(sr){draw(f,fbo,w,h,[['rawVideo',raw]],{size:[w,h]});draw(r,rbo,w,h,[['features',features]],{size:[w,h]});}
   if(light){const next=1-exposureIndex;draw(e,ebo[next],1,1,[['rawVideo',raw],['previous',exp[exposureIndex]]],{first:exposureFirst});exposureIndex=next;exposureFirst=false;}
   draw(d,null,nw,nh,[['rawVideo',raw],['residual',residual],['exposure',exp[exposureIndex]]],{size:[nw,nh],superRes:sr,lowLight:light});
   fence=gl.fenceSync(gl.SYNC_GPU_COMMANDS_COMPLETE,0);if(!fence)throw Error('GPU sync unavailable');gl.flush();
  }
  function ready(){if(!fence)return true;const s=gl.clientWaitSync(fence,0,0);if(s===gl.WAIT_FAILED)throw Error('GPU sync failed');if(s===gl.ALREADY_SIGNALED||s===gl.CONDITION_SATISFIED){gl.deleteSync(fence);fence=null;return true;}return false;}
  return {render,ready,destroy,resetExposure(){exposureFirst=true;}};
 }catch(err){destroy();throw err;}
}
// Receiver-only state. No modifications to the peer connection, sender tracks or audio elements.
let wanted=false,original=false,track=null,renderer=null,frameHandle=null,frameKind='',pollHandle=null,generation=0,pending=false,avg=0,samples=0,slow=0,drops=0,totalDrops=0,cap=640,lastTime=-1,lastVideoTime=-1,lastDisplay=0,finished=0,windowStart=0,fps=0,lastReport=0,blocked=false,activePlan=null;
function hide(){canvas.hidden=true;}
function message(s){if(note.textContent!==s)note.textContent=s;}
function cancelFrame(){if(frameHandle!==null){if(frameKind==='video')video.cancelVideoFrameCallback?.(frameHandle);else cancelAnimationFrame(frameHandle);}frameHandle=null;}
function resetStats(){avg=0;samples=0;slow=0;drops=0;totalDrops=0;lastTime=-1;lastVideoTime=-1;lastDisplay=0;finished=0;windowStart=performance.now();fps=0;lastReport=0;activePlan=null;}
function halt(){generation++;cancelFrame();if(pollHandle!==null)clearTimeout(pollHandle);pollHandle=null;pending=false;hide();if(renderer){try{renderer.destroy();}catch{}renderer=null;}resetStats();}
function fallback(why){halt();blocked=true;wanted=false;toggle.textContent='Enable AI';toggle.setAttribute('aria-pressed','false');compare.disabled=true;message(why+' Original live video continues.');}
function eligible(){return wanted&&!original&&!blocked&&track&&track.readyState!=='ended'&&!track.muted&&!document.hidden&&!video.paused&&video.readyState>=2&&video.videoWidth>0&&video.videoHeight>0;}
function choosePlan(vw,vh,which,limit){const useSR=which==='sharp'||(which==='auto'&&Math.max(vw,vh)<=960);const light=which==='night'||which==='auto';const bound=useSR?Math.min(limit,640):Math.min(limit*2,960);const scale=Math.min(1,bound/Math.max(vw,vh));return {w:Math.max(2,Math.round(vw*scale)),h:Math.max(2,Math.round(vh*scale)),sr:useSR,light};}
function schedule(){if(frameHandle!==null||!wanted||original||blocked||!track||document.hidden)return;const gen=generation;const cb=(now,meta)=>{frameHandle=null;if(gen!==generation)return;frame(now,meta);schedule();};if(typeof video.requestVideoFrameCallback==='function'){frameKind='video';frameHandle=video.requestVideoFrameCallback(cb);}else{frameKind='raf';frameHandle=requestAnimationFrame(cb);}}
function finish(gen,started,plan){if(gen!==generation||!renderer)return;try{const elapsed=performance.now()-started;if(!renderer.ready()){if(elapsed>90){fallback('AI GPU stalled.');return;}pollHandle=setTimeout(()=>finish(gen,started,plan),4);return;}pollHandle=null;pending=false;if(!eligible()){hide();return;}samples++;avg=samples===1?elapsed:avg*.8+elapsed*.2;finished++;const now=performance.now();if(now-windowStart>=1000){fps=finished*1000/(now-windowStart);finished=0;windowStart=now;}if(samples>3){if(elapsed>30||avg>24||drops>=2)slow++;else slow=Math.max(0,slow-1);if(slow>=3){if(cap>320){cap=cap>480?480:320;slow=0;drops=0;avg=0;samples=0;hide();message('AI adapting to a lower processing resolution…');return;}fallback('AI exceeded its real-time budget on this device.');return;}}drops=0;lastDisplay=now;canvas.hidden=false;if(now-lastReport>=750||samples===1){lastReport=now;const method=(plan.sr?'2× CNN':'Original scale')+(plan.light?' + learned exposure':'');message('AI active · '+method+' · '+video.videoWidth+'×'+video.videoHeight+' → '+canvas.width+'×'+canvas.height+' · '+avg.toFixed(1)+' ms approx. GPU completion'+(fps?' · '+fps.toFixed(0)+' enhanced FPS':'')+(totalDrops?' · '+totalDrops+' skipped':'') );}}catch(e){fallback('AI GPU error.');}}
function frame(now,meta){if(!eligible()){hide();return;}const time=meta?.mediaTime??video.currentTime;if(time===lastVideoTime)return;lastVideoTime=time;if(pending){drops++;totalDrops++;if(now-lastDisplay>65)hide();return;}if(now-lastTime<25)return;lastTime=now;try{if(!renderer)renderer=makeRenderer(canvas);const plan=choosePlan(video.videoWidth,video.videoHeight,mode.value,cap);if(!plan.sr&&!plan.light){hide();return;}if(activePlan&&activePlan.light!==plan.light)renderer.resetExposure();activePlan=plan;pending=true;const gen=generation,started=performance.now();renderer.render(video,plan);finish(gen,started,plan);}catch(e){fallback('AI unavailable on this device.');}}
function activate(){if(!wanted||!track||track.muted||original||blocked||document.hidden)return;message('AI warming up locally…');schedule();}
function onTrackMute(){halt();if(wanted)message('AI paused · Waiting for incoming video.');}
function onTrackUnmute(){activate();}
function onTrackEnded(){setTrack(null);}
function detachTrack(){if(track){track.removeEventListener?.('mute',onTrackMute);track.removeEventListener?.('unmute',onTrackUnmute);track.removeEventListener?.('ended',onTrackEnded);}track=null;}
function setTrack(t){if(track===t){activate();return;}halt();detachTrack();track=t||null;controls.hidden=!track;if(!track){message('AI off · Incoming video only.');return;}track.addEventListener?.('mute',onTrackMute);track.addEventListener?.('unmute',onTrackUnmute);track.addEventListener?.('ended',onTrackEnded);if(wanted&&!blocked)activate();else message('Original live video · AI optional.');}
function stop(){halt();detachTrack();controls.hidden=true;wanted=false;blocked=false;original=false;compare.disabled=true;compare.textContent='Show original';toggle.textContent='Enable AI';toggle.setAttribute('aria-pressed','false');message('AI off · Incoming video only.');}
function start(t){setTrack(t);}
toggle.addEventListener('click',()=>{if(wanted){wanted=false;original=false;halt();toggle.textContent='Enable AI';toggle.setAttribute('aria-pressed','false');compare.textContent='Show original';compare.disabled=true;message('AI off · Original live video.');return;}wanted=true;blocked=false;cap=640;original=false;toggle.textContent='Disable AI';toggle.setAttribute('aria-pressed','true');compare.disabled=false;compare.textContent='Show original';activate();});
mode.addEventListener('change',()=>{if(!wanted)return;halt();cap=640;original=false;compare.textContent='Show original';activate();});
compare.addEventListener('click',()=>{if(!wanted)return;original=!original;if(original){halt();compare.textContent='Show enhanced';message('Original live video · Comparison mode.');}else{compare.textContent='Show original';activate();}});
video.addEventListener('playing',activate);video.addEventListener('pause',()=>{halt();if(wanted)message('AI paused · Waiting for live video.');});video.addEventListener('emptied',()=>{halt();});
canvas.addEventListener('webglcontextlost',e=>{e.preventDefault();fallback('AI GPU context lost.');});
document.addEventListener('visibilitychange',()=>{if(document.hidden){halt();}else activate();});
window.addEventListener('pagehide',()=>{halt();});
window.UniVideoEnhance={start,stop};
})();

""";
}
