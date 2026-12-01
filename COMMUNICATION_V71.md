# UniSchedule V7.1 – communication reliability patch

## Install
Requires V7 plus its existing Git repository. Commit any unrelated source changes first; the existing generated JAR may be modified and is not staged. The installer checks exact baseline file content (LF/CRLF normalized), patches the existing WebApp in place and retains verification markup. It also retains/applies the same-origin CSP correction. No schema migration, new credentials or new paid service required. A private DB backup is good practice.

From the existing repository run `powershell -NoProfile -ExecutionPolicy Bypass -File <full-path-to-apply_fix.ps1> -Target "$PWD"` in PowerShell, then `.\build.bat`. If it reports a mismatch or error, stop rather than force replacing files.

```powershell
git add src/unischedule/web/WebApp.java src/unischedule/web/CommAssets.java src/unischedule/web/Communication.java src/unischedule/web/CallHub.java src/unischedule/web/CommPool.java test/CommunicationTest.java test/CommLatencyTest.java COMMUNICATION_V71.md
git commit -m "Improve mobile call permissions and chat responsiveness"
git push origin main
```

Verify the new commit is Live in Render. Reload Messages & calls on both devices (close any stale tabs). Use Test microphone and Test camera + mic before starting a call. Tests only open and release devices; they never record media. On Android allow Chrome app permissions, global mic/camera access, and site-level permissions. Keep both pages open during calls. Test first on same Wi-Fi, then different networks. TURN is optional and still requires a reliable separately configured relay when direct connections fail; no TURN service or public credentials have been added. No call media or persistent call history is stored.

## Changes
* Dedicated device tests and specific browser/device error guidance, fallback for constrained camera/mic settings, retry of denied incoming access while still ringing.
* Same-origin JSON API with per-request account and CSRF checks, 4-connection communication-only pool, stale/broken connection handling and idle cleanup. Ordinary academic DB access unchanged.
* Per-user in-memory message-change revisions (durable text remains PostgreSQL); poll after approximately 1.2 s idle / 650 ms in call, plus request processing time; refresh history on change with 15-second reconciliation, no full DOM replacement if unchanged. The sender sees the database-confirmed message from INSERT RETURNING. Avoid duplicate clicks; retain draft on failure. Contact refresh stays periodic.
* Ring timeout 60 s while caller stays connected; transient API errors back off, terminal signaling failures clean up.

## Verification and limitations
88 Java checks passed (80 existing + 8 new mocked connection/revision checks); Java 21 full compilation and Node JS syntax check passed. Live PostgreSQL, Android permissions, PowerShell installer, actual device-to-device media and internet latency not tested here. Chromium external navigation was blocked by environment policy; mock UI attempt did not complete. No claim of zero lag or measured production speedup. Android/Chrome permission decisions cannot be bypassed by code. Free Render cold starts and database/network latency remain. If call media fails after permissions are granted, test another network or configure a trusted TURN service. No changes made to the live service by this ZIP itself.
