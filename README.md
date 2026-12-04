# Hub Agent (Android)

Hub Agent adalah aplikasi Android untuk mengumpulkan agent-agent AI lo di satu
tempat. Lo kasih **satu perintah ke agent Kepala**, Kepala yang memecahnya jadi
tugas dan membagikannya ke agent yang paling cocok berdasarkan keahliannya.
Semua tugas kelihatan di papan tugas, lengkap dengan status dan hasilnya.

Ini rebuild native dari versi web (Muse Space "Hub Agent") — bukan wrapper
web. Datanya tersimpan **hanya di HP** (Room database lokal) dan **tidak
sinkron** dengan versi Space.

## Yang ada di v2 (model OpenBot di Android)

- **Pekerja API langsung dari HP:** tugas untuk agent API (Gemini, Groq,
  OpenRouter) bisa dijalankan dari aplikasi — tanpa ditempel. Rantai
  fallback otomatis: Gemini (gratis, utama) → Groq (gratis) → OpenRouter
  (model gratis) → DeepSeek (opsional, berbayar). Kalau satu gagal (mis.
  kena rate limit), hub otomatis pindah ke berikut.
- **Rantai antar pekerja:** hasil tugas yang selesai lebih dulu diteruskan
  sebagai konteks ke tugas berikut (tombol "Jalankan Semua Tugas API"
  menjalankan tugas berurutan).
- **Pengaturan API key:** key dimasukkan di tab Pengaturan, disimpan
  terenkripsi di HP (EncryptedSharedPreferences + Keystore). Tanpa key pun
  aplikasi tetap jalan penuh dalam mode tempel hasil v1.
- **Perintah siap bagikan:** tombol "Bagikan" di tiap tugas mengirim
  perintah lewat ACTION_SEND ke aplikasi agent-nya (DeepSeek, Gemini,
  mochi, dll.) — hasilnya tetap ditempel balik.
- **Jujur soal batas (ditulis di aplikasi):** mochi & agent aplikasi tidak
  bisa dikontrol langsung dari hub — tidak ada API publik Muse. Aplikasi
  tidak berlagak bisa mengontrol yang tidak bisa dikontrol.
- **Bug v1 diperbaiki:** tombol "Pindah" di papan tugas tidak lagi kepotong
  jadi dua baris.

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
- **Paste-back jujur:** tugas untuk agent eksternal (mochi, Jojo, Agen Muse)
  dijalankan di agent-nya masing-masing, lalu hasilnya ditempel balik ke
  tugas. Sejak v2, agent API bisa jalan langsung kalau API key sudah diisi
  di Pengaturan; tanpa key, aplikasi tidak menelepon API apa pun. Tidak ada
  iklan, tidak ada tracking.

## Cara dapat API key (gratis, tanpa kartu)

- **Gemini:** buka aistudio.google.com → Get API key → Create API key.
  Free tier, tanpa kartu.
- **Groq:** buka console.groq.com → API Keys → Create API Key. Free tier,
  tanpa kartu.
- **OpenRouter:** buka openrouter.ai → Keys → Create Key. Model `:free`
  gratis, tanpa kartu.
- **DeepSeek (opsional, berbayar):** platform.deepseek.com → API keys.
  Pay-per-use — bukan andalan gratis.

Key dimasukkan di tab **Pengaturan** di aplikasi. Key hanya tersimpan di HP,
tidak pernah dikirim ke mana pun kecuali ke provider yang bersangkutan saat
tugas dijalankan.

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
- `api/` — pekerja API: `ApiKeys` (key terenkripsi), `ApiClient`
  (HTTPS + JSON), `ApiChain` (fallback Gemini → Groq → OpenRouter → DeepSeek).
- `work/ApiTaskWorker.kt` — eksekusi tugas di latar (WorkManager).
- `logic/` — `Splitter.kt` (Kepala memecah perintah, kata kunci) +
  `OrderText.kt` (perintah siap bagikan).
- `ui/` — `HubViewModel` + `HubApp` (Compose, Material 3, semua teks
  Bahasa Indonesia).

Ide pengembangan berikut: sinkronisasi antar perangkat, splitter Kepala
pakai LLM (Gemini free tier), notifikasi saat tugas selesai.

Yang sengaja TIDAK dibangun (di luar spek): CLI desktop, computer use /
AccessibilityService, browser yang dikontrol agent, model lokal on-device,
sinkronisasi server.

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
- v2: in-app API workers (Gemini free tier first, then Groq and OpenRouter
  free models as fallback, DeepSeek optional paid). API keys are stored
  encrypted on the phone (EncryptedSharedPreferences). Without keys the app
  still works fully in paste-back mode. External-app agents (e.g. mochi)
  remain paste-back — there is no public Muse API.
- No ads, no tracking. Data lives only on the phone (Room) and is **not synced** with the Muse Space version.
- CI (GitHub Actions) builds a debug APK on every push to `main`; download
  it from the Actions tab (`hub-agent-debug-apk` artifact).
