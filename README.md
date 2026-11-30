# Jonli Fon — Windows 7 (32-bit x86) & Android

Ushbu loyiha ikkita to'liq yechimni o'z ichiga oladi:
1. **Android ilova (`app/`)**: 300 ta fon (100 Jonli Fon + 100 Statik Fon Rasm + 100 Animatsiya), ekranga bosish animatsiyalari, qorli fonlarda ikonkalar ustida qor to'planishi, in-app ikonka studiyasi va haqiqiy Android `WallpaperService`.
2. **Windows 7 32-bit `.exe` (`windows_app/` + `.github/workflows/build_win7_x86.yml`)**:
   - 300 ta fon (100 Jonli + 100 Statik + 100 Animatsiya)
   - `WorkerW` orqali Windows 7 ish stoli orqasida jonli fon
   - Sichqoncha bilan ish stoliga bosganda real vaqt animatsiyalari (`WH_MOUSE_LL`)
   - `SysListView32` orqali haqiqiy Windows 7 ikonkalarining ustiga qor yog'ib to'planishi
   - Ish stolidagi `.lnk` dastur ikonkalarini ilovadan o'zgartirish

## GitHub orqali `.exe` olish yo'riqnomasi
1. ZIP faylni GitHub repozitoriyangizga yuklang (`git push`).
2. GitHub'da **Actions** bo'limini oching.
3. **Build Windows 7 32-bit EXE** workflow tugagach, **Artifacts** bo'limidan `JonliFon-Win7-32bit-EXE` ni yuklab oling — ichida tayyor `JonliFon_Win7_32bit.exe` bo'ladi.
