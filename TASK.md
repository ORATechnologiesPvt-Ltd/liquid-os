# LIQUID OS — Task Registry
GOAL: Build LIQUID OS v1 (Android liquid-glass customization platform, Kotlin+Compose, no-root) and ship APK via GitHub Actions.

PLAN POINTER: source spec = /data/data/com.termux/files/home/OK.txt

## Steps
- [x] 1. Read spec + confirm creds + pick stack (AGP 8.13.2, Kotlin 2.3.21, Compose BOM 2026.02.00, backdrop 2.0.1)
- [x] 2. UI preview gate (3 directions) -> user picked Apple same-to-same (Crystal Clear direction, iOS-like)
- [x] 3. Scaffold project + Gradle/manifest/CI
- [x] 4. Design system (glass components, theme, color/motion tokens, performance modes)
- [x] 5. Data/prefs layer (DataStore, settings model, backup/restore)
- [x] 6. Home launcher (app grid, dock, search, wallpaper, drag/long-press, set-default)
- [x] 7. Control Centre (tiles + brightness/volume/battery + permission-aware intents)
- [x] 8. Notification viewer (NotificationListenerService + glass cards, local only)
- [x] 9. Volume panel (AudioManager sliders)
- [x] 10. Widgets (glass widget provider)
- [x] 11. Settings dashboard + onboarding/permissions + safe mode/restore
- [ ] 12. QA checklist + push to GitHub + Actions build + release link
- [ ] 13. Verify APK contains key features + report

## Decisions
- No-root, no system-partition mods; honest fallbacks where Android restricts.
- Stack: AGP 8.13.2, Kotlin 2.3.21, Compose BOM 2026.02.00, compileSdk 36, minSdk 26, target 34, backdrop 2.0.1 (with compose excludes + disableCompileSdkChecks).
- DI: lightweight manual (no Hilt) for build reliability.
- Repo: ORATechnologiesPvt-Ltd/liquid-os (public) unless conflict.
- UI direction: Apple iOS-like same-to-same feel (Crystal Clear): frosted white glass, blue accent #0A84FF, clean typography, rounded translucent surfaces, soft blur/refraction.

## NOW
Step 12: CI build running; fix failures until green, then verify APK and report link.
