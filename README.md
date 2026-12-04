# Hub Agent (Android)

Hub Agent adalah aplikasi Android untuk mengumpulkan agent-agent AI lo di satu
tempat. Lo kasih **satu perintah ke agent Kepala**, Kepala yang memecahnya jadi
tugas dan membagikannya ke agent yang paling cocok berdasarkan keahliannya.
Semua tugas kelihatan di papan tugas, lengkap dengan status dan hasilnya.

Ini rebuild native dari versi web (Muse Space "Hub Agent") — bukan wrapper
web. Datanya tersimpan **hanya di HP** (Room database lokal) dan **tidak
sinkron** dengan versi Space.

## Yang ada di v1

- **Registry agent (bisa dikembangin, bukan permanen):** tambah, ubah, hapus
  agent dari halaman Agent. Agent baru tinggal didaftarkan beserta tag
  kemampuannya, dan Kepala bisa diganti kapan saja — siapa pun bisa jadi
  Kepala. Daftar awal: Agen Muse (Kepala, multi-fungsi), DeepSeek, Gemini,
  Jojo (spesialis bug bounty + make.fun).
- **Composer perintah:** ketik satu perintah, Kepala memecahnya jadi tugas
  secara lokal (cocokkan kata kunci ke tag kemampuan agent). Hasil pembagian
  bisa diubah: pindahkan tugas ke agent lain dari papan tugas.
- **Papan tugas:** status Antre / Jalan / Selesai / Gagal, plus hasil tiap
  tugas.
- **Paste-back jujur:** tugas untuk agent eksternal (DeepSeek, Gemini)
  dijalankan di agent-nya masing-masing, lalu hasilnya ditempel balik ke
  tugas. Aplikasi ini **tidak menelepon API apa pun** — tidak ada kunci API,
  tidak ada rahasia, tidak ada iklan, tidak ada tracking. Bahkan aplikasi
  ini tidak meminta permission internet.

## Install APK

1. Buka tab **Actions** di repo ini, pilih run terbaru yang hijau.
2. Download artifact **`hub-agent-debug-apk`** (file ZIP), ekstrak
   `app-debug.apk`.
3. Kirim APK ke HP, izinkan "Install dari sumber tak dikenal" untuk aplikasi
   yang membuka file-nya, lalu install.

> Ini **debug build**, bukan release Play Store. Cukup untuk dipakai sendiri.
> Untuk rilis Play Store perlu signing key dan build release terpisah.

## Cara kerja CI

Setiap push ke `main`, GitHub Actions menjalankan:

1. `setup-java` (JDK 17, Temurin)
2. `setup-android` (Android SDK)
3. `./gradlew assembleDebug`
4. Upload `app/build/outputs/apk/debug/app-debug.apk` sebagai artifact

APK selalu bisa diunduh dari run Actions terbaru.

## Build lokal

Butuh JDK 17 + Android SDK (API 34). Lalu:

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Mengembangkan

Arsitektur sengaja dibuat registry-driven supaya gampang dikembangin:

- `data/` — Room: `Agent`, `Command`, `HubTask` + DAO + `Seed` (4 agent awal).
- `logic/Splitter.kt` — logika Kepala memecah perintah (cocokkan kata kunci
  ke tag kemampuan). Ganti file ini kalau mau pembagian tugas yang lebih
  pintar.
- `ui/` — `HubViewModel` + `HubApp` (Compose, Material 3, semua teks
  Bahasa Indonesia).

Ide pengembangan berikut: sinkronisasi antar perangkat, wiring API agent
(butuh kunci, simpan aman — jangan pernah taruh kunci di repo/chat),
notifikasi saat tugas selesai.

## Lisensi

MIT — lihat `LICENSE`.

---

## English (short)

Hub Agent is an Android app that gathers your own AI agents in one place.
Give **one command to the head agent**; it splits the command into tasks and
assigns each to the best agent by specialty. Tasks show on a board with
status and results.

- Agent registry is extensible (add/edit/delete agents, change the head).
- Task splitting is local and simple (keyword matching against capability
  tags).
- No network calls, no API keys, no ads, no tracking. Data lives only on
  the phone (Room) and is **not synced** with the Muse Space version.
- CI (GitHub Actions) builds a debug APK on every push to `main`; download
  it from the Actions tab (`hub-agent-debug-apk` artifact).
