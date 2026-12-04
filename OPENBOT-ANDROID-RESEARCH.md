# Riset: OpenBot Versi Android + Solusi Multi-Agent di HP

**Tanggal riset:** 4 Desember 2026 (semua cek dilakukan live hari ini)
**Konteks user:** HP Android saja, tidak ada laptop/PC, tidak ada uang, non-teknis (tidak bisa baca kode, tidak nyaman dengan terminal).
**Pertanyaan user:** "coba lu carikan solusi untuk android, atau lu pelajari openbot tadi di bikin versi android"
**Aturan riset:** riset saja — tidak ada yang di-build, di-install, atau dijalankan. Tidak ada API key/password yang diminta. Jalan yang butuh kartu/bayar dicatat sebagai blokir, bukan solusi.

---

## Ringkasan eksekutif

**Jawaban singkat:**

1. **OpenBot asli tidak bisa jalan di HP saja.** Aplikasi Android-nya (`run.openbot.mobile`) memang ada di Play Store dan gratis — tapi itu cuma **klien/remote control**. Agent-agentnya tetap jalan di sebuah **host** (komputer desktop atau server) yang harus online terus. Tanpa host, aplikasi Android-nya tidak bisa apa-apa.
2. **Tidak ada jalan gratis tanpa kartu untuk mengadakan host itu.** Server gratisan (Oracle Always Free) wajib kartu kredit/debit untuk verifikasi. Server hosted resmi OpenBot berbayar. VPS berbayar.
3. **Yang paling dekat dengan "OpenBot di HP" sudah ada — tapi bukan multi-agent.** RikkaHub (chat multi-provider + workspace Linux), AiCode dan PolyDev (coding agent + sub-agent), FreeLLMAPI (router model gratis). Tidak satu pun yang punya kepala + delegasi + agent-to-agent seperti OpenBot.
4. **Jalur Termux memang ada** (gateway FreeLLMAPI + CLI Codex/Claude Code bisa jalan di HP) — tapi eksperimental, butuh keahlian terminal, butuh wake lock supaya Android tidak mematikan prosesnya, dan model-modelnya tetap berbayar (kecuali Gemini). **Bukan untuk user non-teknis.**

**Rekomendasi akhir: GABUNGAN — bangun Hub v2, jangan kejar OpenBot server.**
Bangun "OpenBot versi Android" sebagai **Hub APK v2** (pekerja API gratis langsung: Gemini free tier sebagai utama, Groq + OpenRouter model gratis sebagai cadangan; mochi tetap tempel hasil), sambil memakai **aplikasi FreeLLMAPI gratis** sebagai cadangan chat multi-model. RikkaHub opsional sebagai klien chat. Alasan lengkap di bagian 5.

---

## 1. Solusi multi-agent AI yang jalan di Android

### 1.1 FreeLLMAPI — aplikasi Android (Play Store)

**Fakta terverifikasi (halaman Play Store langsung, dicek 4 Des 2026):**

- Nama: **FreeLLMAPI: Every AI Model**, paket `co.freellmapi.app`, oleh Tash A (developer yang sama dengan repo `tashfeenahmed/freellmapi`).
- Rating **3,2/5 dari 99 rating** di halaman Play Store saat dicek. (Catatan: mirror AppBrain sempat menunjukkan 2,5/5 dari 87 rating beberapa hari sebelumnya — angka bergerak; yang dipakai di sini angka Play Store terbaru. Rating segini tergolong biasa saja.)
- Harga: **gratis, tanpa iklan**. Ukuran ~44 MB (AppBrain), Android 7.0+, versi 1.3.3, terakhir update 12 Nov 2026, ~44 ribu install.
- **Gratis: chat dengan model keyless, selamanya.** "Start chatting immediately. Keyless providers work out of the box — no account keys, no credit card." Key sendiri (Google AI Studio, Groq, Cerebras, dll.) bisa ditambahkan untuk membuka lebih banyak model.
- **Premium ($19,99/tahun atau $49,99 lifetime):** semua model, katalog live penuh, **dan LAN API server** — "Flip one switch and your phone exposes an OpenAI- and Anthropic-compatible API on your Wi-Fi. Point your laptop, your IDE, or any SDK at it."

**Penilaian:**

- **Gateway-nya memang bisa jalan di HP** — aplikasi ini adalah router yang jalan di HP, dengan smart routing + failover antar model gratis. Tapi **mode API server-nya (yang bisa dipanggil aplikasi lain, termasuk Hub APK) itu Premium = berbayar → BLOKIR** untuk user ini (tidak ada uang).
- Versi gratisnya hanya chat di dalam aplikasinya sendiri — Hub APK tidak bisa memanggilnya.
- Cara kerja model "keyless" (apakah lewat relay freellmapi.co atau langsung ke provider) **tidak diverifikasi** — jangan jadikan fondasi arsitektur.
- Katalog gratis di instalasi gratis **telat 30 hari** (dari README repo); katalog live $19/tahun.
- **Kegunaan nyata untuk user:** aplikasi chat multi-model gratis yang siap pakai — cadangan yang bagus, bukan komponen hub.

### 1.2 OpenBot di Android — aplikasi + openbot.run/app

**Fakta terverifikasi:**

- **Aplikasi Android ADA dan resmi.** Play Store: `run.openbot.mobile`, oleh Synthetify Labs, **gratis, tanpa iklan, 140,5 MB, v1.4.15, update 28 Nov 2026, rating 4,89/5 dari 451 rating, ~47 ribu install**, tersedia sejak Oktober 2026. APK langsung juga tersedia di `openbot.run/download/android/latest` dan GitHub prereleases. iPhone app juga ada (App Store).
- **Tapi ini klien saja.** Deskripsi Play Store-nya sendiri: *"OpenBot Mobile securely pairs with your OpenBot workspace. Agents run through your connected OpenBot host, while your phone keeps you connected to the work."* Artinya: agent jalan di host, HP hanya remote.
- **Cara sambung:** pairing lewat QR code (`openbot mobile-connect`), kode sekali pakai, kedaluwarsa 2 menit. Aplikasi HP tidak sign-in pakai email.
- **openbot.run/app** adalah klien browser — sama: butuh host yang online + akun yang sama.
- **Host yang dibutuhkan:** aplikasi desktop (macOS/Windows/Linux), atau server headless Ubuntu 24.04/26.04 (`install-server.sh` + `openbot login`), atau Docker (`ghcr.io/nightly-labs/openbot`, linux/amd64 + arm64). Container tidak membuka port dan tidak melayani web interface — ia connect keluar ke account server (Cloudflare Workers + D1/R2), provider, dan Signal/TURN.

**Apakah ada jalan host gratis?**

- **Oracle Cloud Always Free — BLOKIR (butuh kartu).** Terverifikasi dari dokumen Oracle sendiri (FAQ + panduan signup): pendaftaran wajib kartu kredit/debit untuk verifikasi identitas, dengan temporary authorization hold ~$1 (bukan tagihan, tapi kartunya harus ada). Kartu prabayar/virtual/sekali-pakai ditolak. User tidak punya kartu → tertutup.
- **Tidak ada VPS gratis tanpa kartu (klaim sekunder, belum diverifikasi dengan coba daftar).** Riset sekunder menyebut tidak ada free VPS production-grade tanpa kartu di 2026. Dicatat sebagai belum terverifikasi penuh, tapi konsisten dengan syarat Oracle.
- **Hosted server resmi OpenBot = berbayar** (account API-nya punya katalog Stripe; ada penyedia 1-click VPS seperti XVer — berbayar).
- **Bonus jebakan:** kalaupun host ada, model-model di OpenBot kebanyakan berbayar juga — Gemini di OpenBot pakai Antigravity CLI dan butuh paket **Google AI Pro atau Ultra (berbayar)**; Codex/Claude/Grok butuh langganan/API berbayar. Yang gratis: model berlabel Free di OpenCode (tanpa sign-in) dan model gratis Cline (dengan batas). Jadi "OpenBot gratis" tetap butuh uang di ujung provider.

**Kesimpulan 1.2:** OpenBot asli tertutup total untuk user ini — bukan karena aplikasinya tidak ada, tapi karena host-nya tidak ada dan tidak bisa diadakan gratis.

### 1.3 Jalur Termux — gateway + CLI agent di HP

**FreeLLMAPI di Termux (dokumen resmi repo, `docs/en/install/02-android-termux.md`):**

- Status resmi: **"Experimental and community-supported. FreeLLMAPI runs locally on the Android device."**
- Syarat: Android 7+, ~1 GB storage kosong, **Termux dari F-Droid** (build Play Store sudah usang), Node.js 22.13+ (disarankan Node 24 LTS).
- Langkah: `pkg install nodejs-lts git` → `git clone` repo → `npm install` → `npm run dev`. Dashboard di `localhost:5173`, API di `localhost:3001/v1`. Akses LAN via `HOST=0.0.0.0 npm run dev:lan`.
- **Kelemahan khas HP:** Android bisa men-suspend Termux saat layar mati — perlu `termux-wake-lock` + add-on Termux:API + matikan optimasi baterai untuk Termux.
- Ini membuktikan gateway **bisa** jalan di HP — tapi sebagai **dev server (`npm run dev`)**, eksperimental, dan butuh orang yang nyaman dengan terminal.

**CLI agent di Termux (semua dari proyek komunitas, bukan resmi):**

- **Codex CLI — BISA, via wrapper komunitas.** `codex-termux` (rexroze, npm 0.1.4): binary static-musl resmi OpenAI + DNS proxy lokal + TLS bridge, khusus aarch64. Ada juga fork Mcpasi (`@mmmbuto/codex-cli-termux`, Android 10+/API 29+, Node ≥18) dan varian voice camdoherty (diuji di Pixel 6a/9 Android 17, eksperimental). **Tapi:** bukan dukungan resmi OpenAI, dan Codex butuh **langganan ChatGPT atau API key berbayar**.
- **Claude Code — BISA, via proyek komunitas.** `claude-code-termux-musl` (Aarstad): memakai binary `linux-arm64-musl` resmi Anthropic (yang dibuat untuk Alpine), ditambal satu field ELF, launch ~150 ms. `claude-code-android` (ferrumclaudepilgrim/hworr93): Path A native Termux **dipin ke v2.1.112** (v2.1.113+ tidak ada build android-arm64 / binary glibc gagal di bionic), Path B proot-Ubuntu (direkomendasikan), Path C VM Linux via AVF (Pixel 6+, eksperimental). **Tapi:** dokumentasi resmi Anthropic hanya mencantumkan macOS, Windows, Ubuntu, Debian, Alpine — **Android bukan platform yang didukung**. Dan Claude Code butuh **akun Anthropic berbayar**.
- **Gemini CLI — BISA, via panduan komunitas** (Zbrooklyn: `npm i -g @google/gemini-cli` di Termux; dicatat eksplisit bahwa Termux/Android bukan target resmi, perlu workaround). Login Google; free tier Google AI Studio ada — ini satu-satunya CLI dari ketiganya yang punya jalur gratis.
- **OpenCode di Termux** — panduan komunitas menyebut build aarch64 native ("OpenCode for Termux", jangan pakai `npm i -g opencode-ai` biasa). **Klaim ini belum diverifikasi langsung dari sumber resminya.**

**Penilaian 1.3:** Termux itu nyata dan sudah dibuktikan banyak orang — tapi semuanya menuntut: nyaman dengan terminal, mau merawat (pin versi, wake lock, update manual), dan (kecuali Gemini) akun berbayar. **Untuk user non-teknis tanpa uang, jalur ini tidak direkomendasikan sebagai jalur utama.** Nilai risetnya: membuktikan HP sanggup jadi server gateway — relevan sebagai opsi lanjutan suatu hari, bukan sekarang.

### 1.4 Aplikasi Android lain yang sejenis

| Aplikasi | Apa itu | Multi-agent? | Gratis? | Status verifikasi |
|---|---|---|---|---|
| **RikkaHub** | Klien chat Android multi-provider (OpenAI/Google/Anthropic-compatible) + MCP + Workspace Linux via proot + Phone Use | **Bukan.** Satu percakapan, satu agent. Tidak ada kepala/pekerja, delegasi, atau agent-to-agent. | Ya, gratis, AGPL-3.0, tanpa IAP (Play Store `me.rerere.rikkahub` + rikka-ai.com) | Terverifikasi (situs resmi + GitHub ~9.300 stars; commit terakhir 3 Des 2026) |
| **AiCode** | Coding agent Android: container Alpine via Termux+PRoot, terminal, editor, Git, MCP, **sub-agent paralel** (termasuk Explore read-only), 3 mode BUILD/PLAN/AUTO, browser bawaan | **Sebagian.** Sub-agent = pembantu dalam satu model, bukan tim beda provider. | Ya, GPL-3.0, APK di GitHub Releases (BYOK) | Terverifikasi (repo `jieapi/AiCode`) |
| **PolyDev** | IDE Android + AI agent, Alpine via PRoot, sub-agent, bisa menjalankan CLI Claude Code/Codex/Antigravity, BYOK 20+ provider, free tier bawaan | **Sebagian.** Sama seperti AiCode: sub-agent pembantu, fokus coding. | Freemium (free tier bawaan ada) | Terverifikasi (situs resmi polydev.app); beta, butuh 64-bit, RAM 8 GB disarankan |
| **FreeLLMAPI app** | Router/chat multi-model gratis (lihat 1.1) | **Bukan.** Satu chat, satu model per giliran; routing otomatis, bukan orkestrasi tim. | Gratis chat; API server Premium | Terverifikasi (Play Store langsung) |
| **Ollama Local AI** | Gateway LLM di HP + model on-device (llama.cpp/GGUF) + Auto Route model gratis; endpoint OpenAI-compatible di LAN | **Bukan.** Gateway + satu model per request. | Gratis install, ada IAP opsional; Play 4,2 | Verifikasi parsial (situs resminya sendiri) |

**Catatan penting tentang RikkaHub** (yang paling dekat dengan "satu atap" di HP):
- Stack-nya mirip Hub APK: Kotlin + Jetpack Compose + Room + Koin — jadi pola arsitekturnya sudah terbukti di HP.
- Workspace proot-nya memberi agent sebuah Linux userland sungguhan (baca/tulis file, jalankan script) tanpa root.
- Caveat: sponsor di README-nya kebanyakan **relay API pihak ketiga** (middleman yang melihat semua prompt yang lewat relay itu); banyak versi fork beredar (README-nya sendiri memperingatkan soal bocornya privasi di fork); proyek **tidak menerima pull request** dan ada ~297 issue terbuka — perbaikan bergantung pada satu maintainer.
- Phone Use (AI mengoper HP via accessibility service) hanya ada di build website, bukan build Play Store.

**Kesimpulan bagian 1:** Tidak ada aplikasi Android yang sama dengan OpenBot (tim multi-agent dengan kepala, delegasi, dan agent-to-agent). Yang ada terbagi tiga: (a) chat multi-provider — RikkaHub; (b) coding agent + sub-agent — AiCode/PolyDev; (c) router/gateway model gratis — FreeLLMAPI/Ollama Local AI. Semuanya bisa jadi referensi atau pelengkap, tidak satu pun menggantikan hub.

---

## 2. Arsitektur OpenBot (dipelajari dari repo `nightly-labs/openbot`)

Semua poin di bawah dari README repo + dokumen resmi proyek (dicek 4 Des 2026; repo ~14.227 stars, rilis hampir tiap hari).

### 2.1 Bagaimana agent dijalankan

- **Electron main process** adalah otak lokal. Ia men-start tiap provider CLI sebagai **child process**:
  - **Codex** via Codex App Server, protokol **stdio JSONL**.
  - **Claude** via Claude Agent SDK, **stream JSON**.
  - Provider lain via **ACP (Agent Client Protocol)**: OpenCode, Cursor (`cursor-agent acp`), Cline (`cline --acp`), Kimi (`kimi acp`), Devin (`devin acp`), GitHub Copilot (`copilot --acp`), Mistral Vibe (`vibe-acp`), Hermes (`hermes acp`). OpenBot men-download dan men-pin CLI yang dikelola, atau memakai CLI sistem yang sudah terinstall.
- **State:** SQLite `openbot.db` — event log kanonik + read projections untuk agent, percakapan, binding sesi provider, antrean, reaksi, indeks lampiran. Modul kode: `src/main` (lifecycle Electron, IPC), `src/backend` (adapter provider, persistensi, scheduling pesan, transfer, host browser), `src/preload` (API `window.openbot` bertipe), `src/renderer` (UI SolidJS).
- **Workspace:** tiap agent punya direktori persisten sendiri `~/OpenBot/Agents/<agent-id>`, plus folder bersama `~/OpenBot/Shared`. File yang dibagikan antar agent masuk `~/OpenBot/Shared/Transfers` dengan manifest `.openbot-transfer.json` (kepemilikan, penerima, ukuran, SHA-256).
- **Antrean:** FIFO message queue per agent dengan pause/resume/cancel dan persistensi crash-safe.
- **Agent-to-agent:** pesan, balasan, reaksi, gambar, dan transfer file terkelola antar agent; **channel bersama** dengan satu task owner, delegasi eksplisit, histori bersama, dan kontrol Stop / Resume / Reassign / Archive / Restore.
- **Embedded browser:** sandboxed Electron `WebContentsView`, dengan **sesi per agent** (cookie/storage terisolasi antar agent), dan agent bisa membuka, memeriksa, dan mengontrol browser.
- **Computer Use (opsional):** binary `cua-driver` yang di-start sebagai child process — hanya macOS/Windows/Linux.
- **Remote/mobile:** Team API host tetap di loopback. Klien (desktop/mobile/web) terhubung lewat **WebRTC** — Signal hanya membawa pesan setup koneksi; data lewat DataChannel langsung, atau relay **coturn** milik proyek kalau ICE langsung gagal (protokol WebRTC v3 membawa RPC, event, dan file biner). Akun/konfigurasi/membership di Cloudflare Workers + D1/R2 — **tanpa isi chat, file, perintah, atau media remote desktop**.
- **Keamanan:** agent jalan dengan `danger-full-access` + `approvalPolicy: never` — bisa baca/ubah file, jalankan perintah, pakai network, kontrol browser tanpa konfirmasi per aksi (setelah consent awal).
- **Lisensi:** **PolyForm Noncommercial 1.0.0** — source-available, **bukan** open source OSI. Pakai pribadi OK; komersial butuh lisensi terpisah. Artinya: tidak bisa sekadar fork lalu menjadikannya produk komersial.

### 2.2 Inti yang membuat "kepala bisa ngontrol pekerja" di OpenBot

Bukan sulap — ada tiga prasyarat yang semuanya dipenuhi OpenBot dan **tidak ada** di HP user saat ini:

1. **Semua agent hidup dalam satu proses induk** (Electron main) — kepala tidak "menelepon" agent di luar; ia mengirim pesan ke child process yang ia kelola sendiri.
2. **Satu penyimpanan state bersama** (SQLite event log + workspace folder) — semua agent membaca/menulis tempat yang sama.
3. **Satu kanal pengiriman tugas** (antrean + channel + Team API) — tugas, hasil, dan file mengalir lewat jalur yang sama.

Di HP user, prasyarat 1 dan 2 tidak ada untuk DeepSeek/Gemini/mochi (mereka hidup di aplikasi/platform masing-masing). Karena itu Hub v1 jujur memakai tempel hasil — dan v2 hanya bisa menggantikan prasyarat itu untuk agent yang **punya API** (DeepSeek/Gemini), bukan untuk mochi.

---

## 3. Pemetaan ke Android — bisa, mustahil, dan spek minimal

### 3.1 Tabel pemetaan

| Fitur OpenBot | Di Android (APK biasa) | Catatan |
|---|---|---|
| Registry agent (tambah/ubah/hapus, ganti Kepala) | **BISA — sudah ada di Hub v1** | Room + Compose; sudah jalan |
| Composer perintah → Kepala memecah tugas | **BISA — sudah ada (keyword splitter)** | v2 bisa naik kelas: splitter LLM via satu model gratis (Gemini free tier) |
| Papan tugas Antre/Jalan/Selesai/Gagal | **BISA — sudah ada di Hub v1** | — |
| Pekerja berbasis API (DeepSeek/Gemini/Groq/OpenRouter) | **BISA (ini inti v2)** | Panggilan HTTPS langsung dari aplikasi; kunci di EncryptedSharedPreferences/DataStore; fallback antar provider kalau satu kena rate limit |
| Antrean FIFO + persistensi tugas | **BISA** | Room + WorkManager (dengan batasan Doze Android untuk kerja latar) |
| Workspace per agent + berbagi file | **BISA SEBAGIAN** | Folder per agent di penyimpanan internal aplikasi; file hanya dibaca/ditulis sebagai teks/lampiran — **tanpa eksekusi kode** |
| Agent-to-agent messaging | **BISA SEBAGIAN** | Bukan chat langsung antar proses; pola rantai: hasil pekerja A diteruskan kepala sebagai konteks ke pekerja B, semua di dalam aplikasi |
| Perintah siap tempel + share intent (untuk mochi & aplikasi eksternal) | **BISA** | `ACTION_SEND` ke aplikasi DeepSeek/Gemini; tempel hasil balik |
| Embedded browser yang dikontrol agent | **MUSTAHIL** | Butuh Electron + CLI; WebView tidak bisa dikontrol agent dengan cara yang sama. Paling banter: buka link di browser |
| CLI desktop (Codex/Claude/Grok) sebagai child process | **MUSTAHIL di APK biasa** | Tidak ada proses CLI di APK; jalur Termux terpisah, eksperimental, dan butuh akun berbayar |
| Computer Use (klik layar, kendalikan HP) | **MUSTAHIL (dan tidak diinginkan)** | Butuh AccessibilityService — izin yang sangat kuat untuk proyek kecil; RikkaHub saja hanya menaruh Phone Use di build website, bukan Play Store |
| Model lokal on-device | **SULIT, di luar spek** | Model kecil via llama.cpp memungkinkan (Ollama Local AI membuktikannya) tapi RAM HP terbatas dan di luar kebutuhan hub |
| Mochi (agen Muse user) sebagai pekerja | **TETAP TEMPEL HASIL** | Tidak ada API publik Muse; mochi hidup di platform Muse |
| Sinkronisasi server / multi-perangkat | **TIDAK MASUK SPEK** | Butuh server; tidak ada uang/kartu |

### 3.2 Spek minimal "OpenBot versi Android" yang realistis (Hub v2)

1. **Fondasi v1 dipertahankan:** registry, Kepala, papan tugas, data lokal Room.
2. **Pekerja API:** Gemini free tier sebagai utama (gratis, tanpa kartu), Groq free tier + model gratis OpenRouter sebagai cadangan/fallback. DeepSeek API dicatat sebagai **opsional berbayar** (status free tier-nya belum diverifikasi di sesi ini — jangan jadikan andalan gratis).
3. **Kepala memecah tugas:** tetap keyword splitter dulu; opsi splitter LLM via Gemini free tier di tahap berikut.
4. **Rantai antar pekerja:** hasil pekerja A menjadi konteks pekerja B (di dalam aplikasi, tanpa proses latar independen).
5. **Kunci API:** input di layar pengaturan aplikasi, simpan terenkripsi di HP (EncryptedSharedPreferences). **Jangan pernah taruh kunci di chat atau repo.**
6. **Izin internet** (baru di v2; v1 sengaja tidak punya) + WorkManager untuk tugas latar.
7. **Perintah siap tempel + tombol share** untuk mochi dan agent aplikasi eksternal.
8. **Perbaiki bug tombol "Pindah"** yang kepotong jadi dua baris di papan tugas.
9. **Batasan jujur di dalam aplikasi:** tulis di UI bahwa mochi & aplikasi eksternal tetap tempel hasil — jangan biarkan aplikasi berlagak bisa mengontrol yang tidak bisa dikontrol.
10. **Yang TIDAK masuk spek:** CLI, computer use, browser agent, model lokal, sinkronisasi server.

---

## 4. Yang belum terverifikasi / batasan riset

- **Instalasi tidak dicoba.** Sesuai aturan (riset saja), tidak ada yang di-install atau dijalankan: bukan FreeLLMAPI (aplikasi/Termux), bukan OpenBot, bukan RikkaHub/AiCode/PolyDev, bukan CLI Termux. Penilaian atas aplikasi-aplikasi itu berasal dari README/situs resmi + ulasan sekunder, bukan pemakaian langsung.
- **Cara kerja model "keyless" FreeLLMAPI** (apakah lewat relay freellmapi.co atau langsung ke provider) tidak diverifikasi.
- **"Tidak ada VPS gratis tanpa kartu"** adalah klaim riset sekunder, bukan hasil coba daftar. Yang terverifikasi dari sumber primer hanyalah: Oracle wajib kartu.
- **Rating FreeLLMAPI bergerak:** Play Store menunjukkan 3,2/5 (99 rating) saat dicek; mirror AppBrain beberapa hari sebelumnya menunjukkan 2,5/5 (87 rating).
- **Harga hosted server OpenBot** tidak dicek detail — hanya dikonfirmasi berbayar (katalog Stripe di account API).
- **DeepSeek API free tier** belum diverifikasi di sesi ini — jangan jadikan andalan gratis sampai dicek.
- **OpenCode di Termux** (build aarch64 native) hanya klaim panduan komunitas, belum diverifikasi dari sumber resmi OpenCode.

---

## 5. Rekomendasi akhir — GABUNGAN

**Bangun Hub v2 (pekerja API gratis) + pakai aplikasi FreeLLMAPI gratis sebagai pelengkap. Jangan kejar OpenBot server atau Termux.**

Alasannya:

1. **Satu-satunya jalur dengan biaya nol yang jalan di HP saja.** Hub v2 memanggil API gratis langsung dari HP — tanpa host, tanpa kartu, tanpa server, tanpa terminal. Semua jalur lain (OpenBot server, VPS, Termux + CLI berbayar, FreeLLMAPI Premium) mentok di uang, kartu, atau keahlian teknis.
2. **Arsitektur Hub sudah 60% jalan.** Registry, Kepala, papan tugas, dan tempel hasil sudah ada dan sudah diuji di HP user. v2 hanya menambah satu lapisan (pekerja API + kunci terenkripsi), bukan membangun ulang.
3. **Mochi tetap terakomodasi dengan jujur** — perintah siap tempel + share intent, tanpa pura-pura bisa mengontrolnya.
4. **FreeLLMAPI app gratis menutup celah yang tidak ditutup hub:** chat multi-model gratis siap pakai (tanpa setup) sebagai cadangan saat Hub v2 belum jadi atau saat butuh model lain cepat.
5. **RikkaHub opsional, bukan wajib** — sebagai klien chat multi-provider + workspace Linux kalau suatu hari user butuh agent yang bisa menjalankan perintah di HP. Bukan pengganti hub (tidak ada delegasi antar agent).

**Langkah berikut kalau user gas:**

1. Perbaiki bug tombol "Pindah" + tambah izin internet dan layar pengaturan kunci API (terenkripsi).
2. Pekerja pertama: **Gemini free tier** saja dulu (satu provider = paling gampang diuji).
3. Tambah fallback **Groq free tier + model gratis OpenRouter** setelah Gemini jalan stabil.
4. Perintah siap tempel + tombol share untuk mochi.
5. Uji di HP user, satu tugas nyata end-to-end (Kepala → pekerja API → hasil di papan).
6. FreeLLMAPI app dipasang dari Play Store sebagai cadangan (gratis, tanpa setup).

**Yang eksplisit TIDAK dilakukan:** server OpenBot (butuh kartu/uang), Termux (terlalu teknis + rapuh untuk user ini), port OpenBot 1:1 (mustahil di APK), Computer Use / AccessibilityService, dan janji bahwa mochi bisa dikontrol langsung.

---

## Sumber (semua dicek live 4 Des 2026)

- OpenBot repo: https://github.com/nightly-labs/openbot (README: arsitektur, provider ACP, mobile, keamanan, lisensi)
- OpenBot Android (Play Store): https://play.google.com/store/apps/details?id=run.openbot.mobile
- OpenBot Docker/self-hosted: https://github.com/nightly-labs/openbot/blob/main/docs/docker.md
- FreeLLMAPI repo: https://github.com/tashfeenahmed/freellmapi
- FreeLLMAPI Termux guide (resmi): https://github.com/tashfeenahmed/freellmapi/blob/HEAD/docs/en/install/02-android-termux.md
- FreeLLMAPI Android (Play Store): https://play.google.com/store/apps/details?id=co.freellmapi.app
- Oracle Free Tier FAQ (syarat kartu): https://www.oracle.com/europe/cloud/free/faq/
- Oracle signup docs: https://docs.oracle.com/en-us/iaas/Content/GSG/Tasks/signingup_topic-Sign_Up_for_Free_Oracle_Cloud_Promotion.htm
- RikkaHub: https://rikka-ai.com/en dan https://github.com/rikkahub/rikkahub
- AiCode: https://github.com/jieapi/AiCode
- PolyDev: https://polydev.app/
- Ollama Local AI: https://ollamamobile.app/
- Codex di Termux: https://npm.io/package/codex-termux dan https://github.com/mcpasi/codex-termux
- Claude Code di Termux: https://github.com/Aarstad/claude-code-termux-musl dan https://github.com/hworr93/claude-code-android
- CLI agent di Termux (panduan komunitas): https://github.com/zbrooklyn/cli-ai-agents-on-termux-android-gemini-cli-claude-code-codex-cli dan https://codeberg.org/ImL1s/termux-coding-agents
- Hub APK (repo user): https://github.com/pissangxyz/hub-agent-android
