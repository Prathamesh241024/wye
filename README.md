[Django]

wye — Android RAT & C2 Framework

Telegram-controlled Android RAT with GitHub-backed C2, notification capture, and remote device control.

Built by wYE
Instagram: @anoxx.24
Email: helixsaintlauren24@gmail.com

This project was built purely for fun, curiosity, and educational purposes. It is now fully abandoned. Source code is free to use at your will — just give credits.

Features

· Telegram bot control panel (inline buttons + commands)
· GitHub repo used as C2 — no server needed
· Persistent foreground service with boot receiver
· Captures and forwards all incoming notifications
· SMS, contacts, call logs, location, camera, shell
· Accessibility UI automation (/grapy)
· File upload/download via GitHub
· Wake/Sleep flag and device heartbeat
· Works on Android 10 – 14

Setup

1. Create a bot with @BotFather and copy the token
2. Message @userinfobot and copy your numeric chat ID
3. Create a private GitHub repo named wye
4. Generate a fine-grained PAT with Contents: Read and write
5. Put active in flag/wake.flag and never in flag/last_seen.txt
6. Fill config/agent.json with token, chat ID, PAT, owner, and repo
7. Do the same in agent/agent.py and the Android Kotlin config

Build

cd android
./gradlew assembleDebug
zipalign -f 4 app-debug.apk app-aligned.apk
apksigner sign --ks ~/.android/debug.keystore --ks-pass pass:android --key-pass pass:android --out wye-signed.apk app-aligned.apk
adb install -r wye-signed.apk

Open the app once, grant all permissions, set battery to Unrestricted, and enable Autostart on Xiaomi/Oppo/Vivo/Huawei.

Commands

/start panel · /commands list · /sysinfo · /sms · /contacts · /cam · /loc · /grapy · /notif · /shell <cmd> · /files · /download <path> · /wake · /sleep

Stop notification spam

Android Settings → Notifications → Device & app notifications → System Update → OFF

Multi-device

One bot token = one poller. For multiple phones, create one bot per device and build a unique APK per device with its own token and chat ID. Never run two APKs on the same token — Telegram returns 409 Conflict and both go silent.

Troubleshooting

· Bot silent → kill any duplicate poller, run deleteWebhook
· Service dies → battery Unrestricted + Autostart + Doze whitelist
· last_seen.txt stays never → wrong token/PAT/repo in the APK; check adb logcat
· 409 Conflict → two pollers on one token, kill one

Credits

Abandoned project — free to use, modify, and distribute for educational purposes. Credit required.

· wYE — original author
· Instagram: @anoxx.24
· Email: helixsaintlauren24@gmail.com

---

