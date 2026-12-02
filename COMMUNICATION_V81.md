# UniSchedule Web PRO V8.1 — Smooth Calling

V8.1 is built on top of V8.0 (Local AI Video Enhancement is fully retained). It makes audio/video calls connect faster and keeps them alive through network drops, Wi-Fi ↔ mobile-data switches, short server/database problems and even a server restart. It updates only the communication code (`CommAssets.java`, `CallHub.java`, `Communication.java`, `TurnixIce.java`) plus tests. No database migration, no new account, no payment, no new required environment variable. `WebApp.java`, `VideoEnhanceAssets.java` (AI), Google verification, timetable/attendance modules, the Dockerfile and the Render settings are unchanged.

## What was wrong before (reproduced with real Chrome before fixing)

V8.0 uses the same calling code as V7.7 (it only added the AI display), so the V7.7 results below apply to V8.0 too.

Tested locally with the real Java server, PostgreSQL 16, two real Chrome browsers with fake camera/mic, a local TURN server and network faults injected with `iptables`.

| Situation | V7.7 / V8.0 | V8.1 |
|---|---|---|
| One TURN/STUN route blocked by the network (common on college Wi-Fi) | Connected after **22 s** (waited for full candidate gathering) | **~1.3 s** |
| Direct path blocked, relay needed | **21.4 s** | **~1.3–1.8 s** |
| 20 s media outage, TURN unavailable | **Call ended** ("Reconnection failed: TURNIX_API_TOKEN…") | Survives |
| 20 s media outage on a relayed call | **Call ended** ("no local relay candidate gathered") | Survives |
| 60 s media outage (TURN available) | **Call ended** ("no local relay candidate gathered") | Survives (tested twice in one call) |
| Phone loses all network for 20 s | **Call ended** | Reconnects ~3.3 s after network returns (also tested 45 s) |
| Both devices lose network for 20 s | **Call ended** ("negotiation timed out") | Reconnects ~3 s after network returns |
| 30 s signaling (Render) outage | Survived, but status stuck on "Signaling issue" | Survives, status returns to "Connected" |
| 30 s database (Neon) outage | Survived, status showed "Signaling issue" | Survives, status stays "Connected" |
| Server restart / Render redeploy during a call | **Call ended** | Call continues; hang-up still reaches the other side |
| Hang-up reaching the other side | ~0.5 s | ~0.0–0.1 s |
| Permanent media loss | — | Ends cleanly after ~3 min with a clear reason |

## What changed

- **Trickle ICE ("half-trickle")**: the offer/answer is sent after ~0.6 s with the early candidates; later candidates (including TURN relay) follow in small batches. A slow or blocked TURN/STUN route no longer delays the call by 20 s.
- **Reliable signaling**: every signal is retried for up to 25 s with an idempotency id, so a lost HTTP response or a short outage no longer ends the call. The server ignores duplicates.
- **Recovery ladder instead of "two strikes and out"**: wait for the browser's own self-healing → ICE restart with direct + relay → TURN-only restart → alternate, with back-off. Up to 20 restarts per call, a 3-minute total outage limit, and no wasted attempts while the device is offline. If TURN is unavailable, recovery falls back to direct routes instead of ending the call (the V7.7 bug).
- **Network change detection**: going online / Wi-Fi ↔ mobile data triggers immediate reconnection.
- **No deadlocks or races**: the caller may supersede an unanswered restart; duplicate restart requests from the receiver are harmless; stale answers are ignored.
- **Calls no longer depend on the database every second**: polls and call signals are served from RAM after an account check (re-checked every 15 s; invites, messages and blocking always check the database). A short Neon outage keeps existing calls alive.
- **Server restart survival**: each server start has a boot id. If the server restarts during a connected call, the browsers keep the media running; hang-up is also sent directly between the browsers over a small WebRTC data channel. A revoked session (logout, password change, disabled account) still ends the call as before.
- **Nearest TURN region**: the server now passes the caller's public IP to Turnix (`X-TURN-CLIENT-IP`, as Turnix recommends), so the relay is chosen near the users (India) instead of near the Render server. Optional: set `TURNIX_PREFERRED_REGION` in Render to a Turnix region slug.
- **Clear TURN diagnostics**: e.g. "TURN rejected the credentials (401)" or "TURN unreachable on N route(s) from this network", taken from the browser's own ICE errors.
- **Quality and data use**: "Network: Good/Fair/Poor · RTT · loss" indicator; audio gets network priority; video is capped at 450 kbps when relayed (saves Turnix quota) and 750 kbps direct; after a relayed recovery the caller checks once whether a direct route works again.
- Faster polling only while a call is being set up or recovered (350 ms), 1 s while connected, 1.2 s idle.
- Retained: separate remote audio/video, Restore sound, Reconnect microphone, camera flip, wake lock, Force TURN test checkbox, route label, no recording, no browser storage.

Note: "Force TURN recovery" during a call restarts ICE with TURN only. If the direct route is still healthy, Chrome keeps it (the label stays honest and says so); TURN then acts as a ready backup. To test TURN deliberately, use the **Force TURN for outgoing calls** checkbox before calling.

## Installation (Windows PowerShell)

See the step list in the chat or below. End active calls first and extract the ZIP into Downloads.

```powershell
cd "C:\Users\sm\Downloads\UniSchedule_Web_Upgrade\UniSchedule_Web"
git checkout main
git pull origin main
git status
$installer = Get-ChildItem "$env:USERPROFILE\Downloads\UniSchedule_Web_V8_1_Smooth_Calling" -Recurse -Filter apply_v81.ps1 | Select-Object -First 1
$installer.FullName
powershell -NoProfile -ExecutionPolicy Bypass -File $installer.FullName -Target "$PWD"
.\build.bat
git add src/unischedule/web/CommAssets.java src/unischedule/web/CallHub.java src/unischedule/web/Communication.java src/unischedule/web/TurnixIce.java test/TurnixTest.java test/CallRecoveryTest.java COMMUNICATION_V81.md
git diff --cached --stat
git commit -m "V8.1: smooth calling - trickle ICE, reliable signaling, auto reconnect"
git push origin main
```

The installer checks: `main` branch, no uncommitted changes to tracked files (generated JAR and untracked files are ignored), the V7.1 security setup in `WebApp.java`, that V8.0's `VideoEnhanceAssets.java` exists, and that the four communication files are exactly V8.0 as committed on GitHub (commit 36e6c59) or already V8.1. It refuses anything else without changing files. Render builds from source (Dockerfile), so pushing is enough; wait for the deploy to be **Live**, then reload **both** browsers (Ctrl+F5 on laptop).

Manual alternative: copy the 7 files listed in `git add` above from the ZIP into the same paths in your repo, then build and commit. Do not use the earlier V7.8 ZIP: it predates V8.0 and would remove the AI integration.

Rollback: `git revert <V8.1 commit id>` then `git push origin main` (returns to V8.0).

## Test after deployment

1. Two accounts, two devices (e.g. laptop on Wi-Fi + phone on mobile data). Both open Messages & calls.
2. Normal audio call, then video call. Expect connection within a few seconds. Watch the route label and the Network indicator.
3. Switch the phone from Wi-Fi to mobile data (or turn on airplane mode for ~10 s and back) during a call: the call should reconnect by itself.
4. Optional TURN check: tick **Force TURN for outgoing calls**, make a short call, expect "TURN relay · Uses free quota" and a new session in Turnix → Sessions. Untick afterwards (it uses quota). If it fails, the message now says why (e.g. 401 = token/credentials problem).
5. Hang up on one side: the other side should close immediately.
6. AI enhancement (V8.0) works as before: Enable AI on the receiving device during a video call.

Limits: no system can promise zero interruptions — if a network is down for more than 3 minutes the call ends with a reason; phones may pause browsers in the background (keep the page open, use Keep screen awake); Turnix free quota and Render/Neon free-tier limits still apply. Real phone hardware, the live Turnix service and the Windows installer could not be executed in the test environment.
