# UniSchedule Web PRO V8.0 — Local AI Video Enhancement

Cumulative update for the supplied V7.3–V7.7 versions. V7.7's direct/relay selection, Force TURN diagnostic, front/back camera, audio recovery, and privacy protections are retained. The AI module is receiver-side and optional; it does not change the outgoing tracks or call signaling. It is off by default for each call. No payment, Python installation, training, AI API key, database migration, new hosting account, or change to TURN credentials is needed.

## Install on Windows (PowerShell)

Extract this ZIP into Downloads. Close any running local demo. Open PowerShell:

```powershell
cd "C:\Users\sm\Downloads\UniSchedule_Web_Upgrade\UniSchedule_Web"
git status
$installer = Get-ChildItem "$env:USERPROFILE\Downloads\UniSchedule_Web_V8_AI_Update" -Recurse -Filter apply_v80.ps1 | Select-Object -First 1
$installer.FullName
powershell -NoProfile -ExecutionPolicy Bypass -File $installer.FullName -Target "$PWD"
.\build.bat
```

Stop if any command fails. The installer checks the current branch, communication files, supported source hashes and uncommitted changes. It permits an unstaged/generated `UniScheduleWeb.jar`; do not stage the JAR. No database schema, secrets, WebApp.java, CSP, Google verification, or Dockerfile is overwritten. Before deployment, keep an existing database backup as usual.

Stage only the listed files (some may be unchanged if V7.7 is already installed):

```powershell
git add src/unischedule/web/CommAssets.java src/unischedule/web/VideoEnhanceAssets.java src/unischedule/web/CallHub.java src/unischedule/web/Communication.java test/CommunicationTest.java test/CallReliabilityTest.java test/VideoEnhanceTest.java AI_V8_README.md
git diff --cached --stat
git commit -m "Add local AI video enhancement and retain reliable WebRTC"
git push origin main
```

Open https://dashboard.render.com/ and select the existing unischedule-web service. Wait for the latest deployment to show Live. Refresh the website on both devices (desktop Ctrl+F5). Do not add new Render environment variables. Use the existing TURNIX_API_TOKEN configuration, and rotate any previously exposed token.

## Use during a call

1. Start a normal video call and verify original audio and video first.
2. On receiving the other person's video, the AI video enhancement section appears. Click Enable AI on the device where you want the clearer display. It is independent on each device.
3. Smart Auto applies 2x CNN luminance super-resolution for lower-resolution input plus learned exposure correction. 2x Detail only applies the CNN. Low light only applies learned exposure correction.
4. Show original switches immediately to the normal incoming video; Show enhanced resumes processing.
5. The status shows incoming and processed dimensions, approximate GPU completion time (includes nonblocking polling/queue delay, not network latency or an end-to-end latency measurement), and enhanced FPS when available. The model is initially capped at a 640-pixel long edge (up to 1280 processed); on sustained delay it reduces the cap to 480, then 320, then switches back to original. High-resolution inputs can be downscaled locally to meet the budget. Shader initialization can cause a one-time delay. Unsupported WebGL2 or lost GPU context triggers original-video fallback. No guarantee of real-time enhancement on every device.
6. Original video stays playing beneath the canvas. Only one frame is submitted at a time; frames are skipped instead of queued. Background tabs and muted/stopped video suspend the AI pipeline. Ending the call releases GPU resources and resets AI to off.
7. Test a 5–10 minute call without AI and with AI. If audio or video performance suffers, turn AI off. Existing Force TURN is for connectivity diagnostics; AI does not repair packet loss or network failure.

## Models and implementation

External pretrained FSRCNN/Zero-DCE++ weights could not be downloaded in the build environment. Instead, two small original models were trained offline for this package. You do not train them yourself. `model/weights.json` contains their actual weights and training metrics. `model/train.py` provides reproducibility; it is NOT required on the laptop or in Render.

- **Local SR CNN (188 learned parameters):** two 3x3 convolution layers, four intermediate features, four subpixel residual outputs, 2x pixel shuffle, bilinear residual skip. Luma-only enhancement avoids large RGB networks. Training used blur, downsampling, JPEG compression and mild noise, with simulated RGBA8 quantization.
- **Exposure MLP (41 learned parameters):** frame luminance mean/RMS/bright fraction -> 8 hidden ReLU units -> learned exposure gamma estimate. Bounded, smoothed correction avoids excessive brightening; no separate large neural denoiser or face-restoration model.
- **WebGL2:** bundled trained parameters compiled into GLSL; GPU texture pipeline, no external model/runtime download, no ONNX, WASM or WebGPU dependency in this version. The alternative to unavailable/slow WebGL is the original live video, not fake AI.
- Receiver processing only. No frame readback, transmission, recording, persistent storage, or AI cloud inference in the production module. Existing chat messages still persist as before. A participant may independently record their screen outside this app.

Training and held-out data: scikit-image bundled samples (coffee, chelsea, rocket, coins, text, horse, retina, immunohistochemistry; synthetic textures; astronaut and hubble_deep_field held out). These samples are identified as public domain/CC0 or no known copyright restrictions in scikit-image documentation. No source photos are redistributed. The sample dataset is small and not a real webcam/codec benchmark. Exposure labels come from synthetic gamma degradation, not genuine low-light paired captures. Models are experimental and cannot reconstruct genuinely lost details or guarantee perceptual improvement. Neural enhancement does not automatically reduce network bitrate or TURN data use; it only changes the display. Existing bitrate settings are preserved.

## Validation and rollback

See TEST_RESULTS.txt for actual training results, Java checks, browser lifecycle checks (simulated renderer; WebGL2 creation blocked in Chromium), and GLES3 numerical shader verification with Mesa software rendering. No Android/laptop real call or live Render/Turnix test was performed. Installer was checked structurally and against archive hashes, not executed in Windows PowerShell here.

If the latest deployed commit introduces a problem, turn AI off first. To roll back the software, use `git revert HEAD` only if the V8 commit is still HEAD, then `git push origin main`; or select the earlier known-good Render deployment. This patch does not change the database schema.
