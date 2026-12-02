# UniSchedule Web PRO V8.2 — HD Video, Full Screen & Google Search

Built on V8.1 (smooth calling) and V8.0 (local AI enhancement); both are retained. Changes: `CommAssets.java` (call screen + call engine), `WebApp.java` (two small hooks: page head tags and three public routes), new `SiteMeta.java` (search-engine support) and a new test. No database migration, no new account, no payment, no required environment variable.

## 1. Clearer video (the biggest change)

Before V8.2 the camera itself was captured at **640×360** and the sender was capped at **750 kbps**, so the picture could never be sharper than that — no AI filter can restore detail that was never sent. V8.2 fixes the source:

| | V8.1 | V8.2 Auto | V8.2 HD |
|---|---|---|---|
| Camera capture | 640×360, 24 fps | 1280×720, 30 fps | up to 1920×1080, 30 fps |
| Max video bitrate (direct) | 750 kbps | 2 Mbps | 4 Mbps |
| Max video bitrate (TURN relay) | 450 kbps | 1 Mbps | 2 Mbps |
| Codec | VP8 | VP9 preferred (sharper at the same bitrate), VP8/H.264 fallback | same |
| Time to reach 720p after connect (measured) | never (stays 360p) | ~5 s | ~5 s |
| On bad networks | — | balanced (resolution and frame rate both adapt) | keeps resolution, lowers frame rate |

- **Quality selector** on the video (Auto / HD 1080p / Data saver). The choice is sent to the other device over the call's data channel, so the person who wants a clearer picture can choose HD and the sender switches.
- **Start-bitrate hint**: video starts near 1 Mbps instead of ramping up from ~0.3 Mbps, so the picture is sharp within seconds.
- **Busy-device protection**: if a phone cannot encode HD fast enough (browser reports CPU limitation for 10 s), the camera steps down 1080p → 720p → 540p → 360p automatically and tells the user.
- **Live stats** on the video: incoming resolution, fps, bitrate and codec, plus what you are sending and whether it is limited by the network or the device.
- Front-camera self view is mirrored like other video apps.
- HD on a TURN-relayed call uses the Turnix free quota faster; Auto is the recommended default.

Why not a cloud GPU / diffusion model? It would need a paid GPU (free tiers need a card or give only minutes per day), add network delay to every frame, send private video to a third-party server, and diffusion models can invent facial details. Sending real HD detail is clearer, free and private. The optional V8.0 local AI enhancement is still available.

## 2. Full screen and pop-out

- **Full screen** button on the video, **double-click / double-tap** the video, or press **F**. Uses the browser's real full screen; iPhone Safari (which only allows video-element full screen) gets an in-page full-screen layout.
- In full screen the video fills the display, controls float at the bottom and auto-hide after 3.5 s (move the mouse or tap to show them), and the screen is kept awake.
- **Fill / Fit** toggle: fill the screen (crops edges) or show the whole picture.
- **Pop-out** (picture-in-picture) where the browser supports it, to keep watching while using other apps.
- Ending the call always leaves full screen / pop-out.

## 3. Google search

The site already has the Google Search Console verification tag (kept). V8.2 adds what Google needs to index and present it:

- `https://unischedule-web.onrender.com/robots.txt` (allows the home page, blocks private URLs, lists the sitemap)
- `https://unischedule-web.onrender.com/sitemap.xml`
- Home page title "UniSchedule PRO – University Timetable, Attendance & Academic Management", meta description, canonical URL, Open Graph tags, a site icon (`/favicon.svg`) and structured data that names the site **UniSchedule**.
- Visible feature list on the sign-in page (content Google can read).
- All signed-in pages and parameterised URLs are marked `noindex`, so private pages never appear in search.
- If you later add a custom domain, set `SITE_URL` (e.g. `https://www.example.com`) in Render; otherwise nothing to configure.

After deploying, tell Google about the site (only once):

1. Open Google Search Console and select the `unischedule-web.onrender.com` property (already verified).
2. **Sitemaps** → enter `sitemap.xml` → **Submit**.
3. **URL inspection** → paste `https://unischedule-web.onrender.com/` → **Request indexing**.
4. Wait a few days to about two weeks. Search for **UniSchedule PRO** or **unischedule-web** first; the plain word "UniSchedule" may also match other products, and no one can guarantee a ranking position.

Optional: Render's free plan puts the service to sleep after 15 minutes without traffic, and waking takes about a minute — slow for Google's crawler and for the first person who opens the site. A free uptime monitor (for example UptimeRobot or cron-job.org) calling `https://unischedule-web.onrender.com/health` every 10 minutes keeps it awake. This uses Render free instance hours (750 per month per workspace — enough for one always-on service, but shared with any other free services you run).

## Installation (Windows PowerShell)

End active calls first and extract the ZIP into Downloads. Run one command at a time.

```powershell
cd "C:\Users\sm\Downloads\UniSchedule_Web_Upgrade\UniSchedule_Web"
git pull origin main
git status
$installer = Get-ChildItem "$env:USERPROFILE\Downloads\UniSchedule_Web_V8_2_HD_Video" -Recurse -Filter apply_v82.ps1 | Select-Object -First 1
$installer.FullName
powershell -NoProfile -ExecutionPolicy Bypass -File $installer.FullName -Target "$PWD"
.\build.bat
git add src/unischedule/web/CommAssets.java src/unischedule/web/WebApp.java src/unischedule/web/SiteMeta.java test/SiteSearchTest.java COMMUNICATION_V82.md
git diff --cached --stat
git commit -m "V8.2: HD video, full screen, picture-in-picture and Google search support"
git push origin main
```

The installer checks: `main` branch, no uncommitted changes to tracked files (generated JAR and untracked files ignored), the V7.1 security setup, V8.0's `VideoEnhanceAssets.java`, and that `CommAssets.java`, `WebApp.java`, `CallHub.java`, `Communication.java` and `TurnixIce.java` are exactly V8.1 as on GitHub (commit 114cc66) — or already V8.2. Otherwise it stops without changing anything.

Rollback: `git revert <V8.2 commit id>` then `git push origin main` (returns to V8.1).

## Test after deployment

1. Laptop (Ctrl+F5) and phone: open Messages & calls. Make a video call. Within a few seconds the stats on the video should show `Incoming 1280×720` (or close) on a good connection.
2. Choose **HD 1080p** on one side: both sides switch; check the stats again. Try **Data saver** on mobile data.
3. Tap **Full screen** (or double-tap the video), try **Fill/Fit**, then **Exit full screen**. Try **Pop-out** on laptop Chrome.
4. Open `https://unischedule-web.onrender.com/robots.txt` and `/sitemap.xml` in a browser; then do the Search Console steps above.

Limits: video sharpness depends on both cameras, light and the network (on a slow mobile connection WebRTC lowers quality automatically). Laptop webcams are often 720p at most. HD on older phones may step down to 720p/540p to stay smooth. Tested with real Chrome (fake camera), a local TURN server and PostgreSQL; real phones, the live Turnix service and Google indexing could not be tested here.
