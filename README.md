<div align="center">

<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:8B5CF6,100:25C6FF&height=220&section=header&text=ZEVORA&fontSize=80&fontColor=F4F6FF&animation=twinkling&fontAlignY=38&desc=NEXT%20GENERATION%20GAMING%20SPACE&descAlignY=58&descSize=20"/>

<a href="https://github.com/kazamaofficial-git/zevora">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=22&pause=1000&color=25C6FF&center=true&vCenter=true&random=false&width=650&height=50&lines=Welcome+to+Zevora+%F0%9F%9A%80;PLAY+BEYOND+LIMITS.+%F0%9F%8E%AE;Premium+%7C+Innovative+%7C+Exclusive+%7C+Modern+%E2%9A%A1" alt="Typing SVG" />
</a>

<br/><br/>

<p align="center">
  <a href="https://github.com/kazamaofficial-git/zevora/releases/latest"><img src="https://img.shields.io/github/v/release/kazamaofficial-git/zevora?include_prereleases&style=for-the-badge&color=8B5CF6&label=Release" alt="Release"/></a>
  <a href="https://github.com/kazamaofficial-git/zevora/releases"><img src="https://img.shields.io/github/downloads/kazamaofficial-git/zevora/total?style=for-the-badge&color=25C6FF&label=Downloads" alt="Downloads"/></a>
  <img src="https://img.shields.io/badge/Platform-Android%20(Universal)-080A14?style=for-the-badge&logo=android&logoColor=25C6FF" alt="Platform"/>
  <img src="https://img.shields.io/badge/Status-Beta-F4F6FF?style=for-the-badge&labelColor=080A14" alt="Beta"/>
  <a href="https://t.me/DhilzzKZ"><img src="https://img.shields.io/badge/Telegram-2CA5E0?style=for-the-badge&logo=telegram&logoColor=white" alt="Telegram"/></a>
</p>

</div>

---

# 🌌 Tentang Zevora

**ZEVORA** adalah game booster dan launcher Android yang menggabungkan peluncuran game, pemantauan performa, dan sistem lisensi dalam satu ekosistem.

- 🎮 **Game Space**: dasbor landscape dengan intro Zevora, pilih game lalu luncurkan dengan overlay performa.
- 🧪 **Game-Labs**: Pengatur DNS & Latensi, Monitor Sesi (CPU, RAM, baterai, suhu, jam).
- ⚡ **Energi**: setiap peluncuran memakai Energi. Bisa ditambah dengan menonton iklan.
- 🔑 **License key**: role premium tanpa Google Play, dikelola lewat Admin Console.
- 🌐 **Website**: landing page, SEO lengkap, dan jalur download APK dari GitHub Releases.

> Status: **Beta**. Build hanya untuk Android (Universal APK).

---

# 👑 Role & Akses

| Role | Energi | Akses | Device | Permanen |
|:----:|:------:|:-----:|:------:|:--------:|
| **Basic** | Terbatas (jatah harian + iklan) | Standar | 1 | ❌ |
| **Premium** | Unlimited | Premium | 1 | ❌ |
| **Founder** | Unlimited | Penuh | Banyak | ✅ |
| **Custom** | Bisa disesuaikan | Izin kustom | Banyak | ✅ |

Masa berlaku **1, 3, atau 9 bulan** untuk semua role. Permanen hanya untuk **Founder** dan **Custom**.

| Aksi | Biaya Energi |
|:-----|:------------:|
| Game Space | 80 |
| Buka Langsung | 40 |

<p align="left">
  <a href="https://t.me/DhilzzKZ"><img src="https://img.shields.io/badge/Beli_Role-@DhilzzKZ-2CA5E0?style=for-the-badge&logo=telegram&logoColor=white" alt="Beli Role"/></a>
</p>

---

# 🔐 Alur License Key

```
┌─────────────┐   ┌──────────────┐   ┌─────────────┐   ┌──────────────┐
│ Admin buat  │ → │ User input   │ → │ Admin       │ → │ Role aktif   │
│ key         │   │ key di app   │   │ accept      │   │ + masa aktif │
└─────────────┘   └──────────────┘   └─────────────┘   └──────────────┘
   unused             pending           active
```

- Memasukkan key **tidak langsung** memberi role. Admin harus **Accept** di Admin Console.
- **1 key = 1 device.** Ganti device: admin menghapus device lama dari key.
- Multi-device hanya untuk **Custom** dan **Founder**.
- Energi diperiksa dan dikurangi di **server**, bukan di aplikasi.

---

# 🏗️ Struktur Repo

```
zevora/
├── app/                      # Aplikasi Android (Kotlin + Jetpack Compose)
│   └── src/main/java/.../
│       ├── core/             # API, lisensi, statistik, DNS, overlay, iklan
│       └── ui/               # Lobi, Profil, Game-Labs, Pusat Aktivasi, Game Space, Intro
├── server/                   # Node.js tanpa dependensi
│   ├── config.js             # Semua pengaturan (config in code)
│   ├── src/                  # API lisensi, router, SEO, storage JSON
│   ├── views/ + public/      # Website
│   ├── admin/                # Admin Console
│   └── scripts/selftest.js   # Uji end-to-end
├── docs/DEPLOY.md            # Deploy, HTTPS, Google Search Console, secrets
└── .github/workflows/        # Build & release APK, tes server
```

---

# 💻 Tech Stack

<p align="left">
  <img src="https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Compose"/>
  <img src="https://img.shields.io/badge/node.js-6DA55F?style=for-the-badge&logo=node.js&logoColor=white" alt="Node.js"/>
  <img src="https://img.shields.io/badge/AdMob-EA4335?style=for-the-badge&logo=googleadsense&logoColor=white" alt="AdMob"/>
  <img src="https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=github-actions&logoColor=white" alt="GitHub Actions"/>
</p>

- Server: **Node.js 18+**, HTTP bawaan, penyimpanan **JSON** atomic, tanpa database eksternal.
- Aplikasi: min SDK 26 (Android 8.0), target SDK 34.

---

# 🚀 Mulai Cepat

**Server**

```bash
cd server
npm test            # uji alur lisensi, Energi, iklan, dan SEO
node src/index.js   # password admin pertama dicetak sekali di console
```

Lalu edit `server/config.js` (`siteUrl`) dan `app/.../core/Config.kt` (`API_BASE`). Panduan lengkap ada di [`docs/DEPLOY.md`](docs/DEPLOY.md).

**Rilis APK**

```bash
git tag v0.1.0-beta
git push origin v0.1.0-beta
```

GitHub Actions membangun APK universal, menandatanganinya (keystore dari **GitHub Secrets**), lalu mengunggahnya ke GitHub Releases. Website membaca rilis terbaru itu untuk halaman download.

---

# 🌐 Website & SEO

- ✅ `sitemap.xml` dan `robots.txt` dinamis
- ✅ Title, description, canonical, Open Graph, dan Twitter Card per halaman
- ✅ JSON-LD (`WebSite`, `SoftwareApplication`)
- ✅ Kompresi gzip, favicon, manifest, halaman 404 `noindex`
- ✅ Tag verifikasi Google Search Console (`googleSiteVerification` di config)

---

# 🎨 Brand

| Warna | Hex |
|:------|:---|
| Obsidian Black | `#080A14` |
| Deep Space | `#0D1022` |
| Electric Purple | `#8B5CF6` |
| Electric Blue | `#25C6FF` |
| Metallic White | `#F4F6FF` |
| Muted Steel | `#9AA4C3` |

---

# 🗺️ Roadmap

- [x] Server: lisensi, role, Energi, iklan reward, storage JSON
- [x] Admin Console
- [x] Website + SEO + halaman download
- [x] Aplikasi: Lobi, Profil, Game-Labs, Pusat Aktivasi, Game Space, Intro
- [x] Workflow build & release
- [ ] Verifikasi iklan reward di sisi server (AdMob SSV)
- [ ] FPS dan GPU di Monitor Sesi
- [ ] Dukungan Shizuku dan ADB via OTG

---

<div align="center">

<p align="center">
  <a href="https://t.me/DhilzzKZ"><img src="https://img.shields.io/badge/Telegram-2CA5E0?style=for-the-badge&logo=telegram&logoColor=white" alt="Telegram"/></a>
  <a href="https://t.me/kazamachannel"><img src="https://img.shields.io/badge/Channel-Updates-2CA5E0?style=for-the-badge&logo=telegram&logoColor=white" alt="Channel"/></a>
  <a href="https://github.com/kazamaofficial-git"><img src="https://img.shields.io/badge/GitHub-%23121011.svg?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"/></a>
</p>

<sub><i>ZEVORA — PLAY BEYOND LIMITS. Crafted by <b>Kazama Tech</b> ⚡</i></sub>

</div>
