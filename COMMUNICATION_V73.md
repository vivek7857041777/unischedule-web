# UniSchedule V7.3 — Turnix + recovery

Requires the V7.1 communication fix, optionally with V7.2 call popup. Preserves WebApp.java, PostgreSQL schema/data and Google verification. No recording or permanent call history added.

1. Revoke the token exposed in the earlier screenshot, create a new Turnix API token and save it as TURNIX_API_TOKEN in Render Environment. Never commit or share it. The existing token may have already been rotated; if so, no need to repeat.
2. Extract the ZIP in Downloads. In the existing repository, run `git status --short`. Back up or commit any source edits first. The updater accepts exact V7.1/V7.2 source, checks hashes, and tolerates a generated JAR modification only.
3. In PowerShell run:
```
$installer = Get-ChildItem "$env:USERPROFILE\Downloads\UniSchedule_Web_V7_3_Update" -Recurse -Filter apply_v73.ps1 | Select-Object -First 1
powershell -NoProfile -ExecutionPolicy Bypass -File $installer.FullName -Target "$PWD"
.\build.bat
git add src/unischedule/web/CallHub.java src/unischedule/web/Communication.java src/unischedule/web/CommAssets.java src/unischedule/web/TurnixIce.java test/TurnixTest.java COMMUNICATION_V73.md
git commit -m "Add Turnix relay and WebRTC recovery"
git push origin main
```
4. Render latest commit deploys, applying saved environment variable. Login again on both devices; open Messages & calls and run device tests. Keep pages open. First test same Wi-Fi, then phone mobile data. Check call status (Direct route / TURN relay when browser statistics available). Turnix statistics confirm relay usage; direct route can leave usage at zero. Check token, quota or network on failure. Never paste the API token into console, source or screenshots.

## Design
Backend calls the documented https://turnix.io/api/v1/credentials/ice endpoint with bearer token and TTL 3600. No token sent to the browser. Only participants with an accepted call and matching tab can request credentials, three requests per participant per call (initial plus two retries). No named participant labels or forwarded client IP sent to Turnix; region selection therefore follows backend egress and free-plan availability. Turnix may retain credentials and connection metadata. The browser uses provider UDP/TCP/TLS URLs plus existing STUN configuration; direct route remains preferred by ICE. On provider errors falls back to existing configuration with warning. ICE candidates gathered into offer/answer SDP for each generation (bounded 7.5 seconds); this reduces candidate ordering problems at the cost of potentially slower setup or missing late candidates. Two caller-led restart negotiations, with receiver restart request support. Existing no-recording design preserved. No external SDK or new database table. No always-on/background calling added.

## Verification
Java 21 compilation, 101 existing/new assertions, mocked provider HTTP, and JavaScript syntax passed. No real Turnix token used; live TURN allocation, phone calls, Windows updater and deployed integration untested. Network restrictions, free quota, relay region, browser permissions and cold starts can still affect results. Rollback: git revert the V7.3 commit and push (no schema rollback needed).
