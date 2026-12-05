# Deploy server Zevora

Server hanya butuh **Node.js 18+**. Tidak ada dependensi npm dan tidak ada database eksternal (data di `server/data/db.json`).

## 1. Konfigurasi

Edit `server/config.js`:

- `siteUrl`: domain asli, mis. `https://zevora.domainmu.com`. Dipakai sitemap, canonical, Open Graph, dan JSON-LD.
- `googleSiteVerification`: kode dari Google Search Console (metode tag HTML).
- `github.token`: opsional, hanya jika repo privat.
- Energi, biaya, batas iklan, dan isi tiap role juga diatur di file ini.

Edit `app/src/main/java/com/kazamatech/zevora/core/Config.kt`: ganti `API_BASE` dengan domain yang sama (wajib HTTPS) dan `REWARDED_AD_UNIT` dengan ad unit AdMob-mu.

## 2. Jalankan

```bash
cd server
node src/index.js
```

Saat pertama jalan, username dan password admin dicetak **sekali** di console. Ganti kapan saja:

```bash
npm run set-admin -- <username> <password-min-8-karakter>
```

Admin Console: `https://domainmu/admin`.

## 3. Reverse proxy + HTTPS (Caddy)

```
zevora.domainmu.com {
    reverse_proxy localhost:3000
}
```

## 4. Jalan terus (systemd)

```ini
[Unit]
Description=Zevora server
After=network.target

[Service]
WorkingDirectory=/opt/zevora/server
ExecStart=/usr/bin/node src/index.js
Restart=always
User=zevora

[Install]
WantedBy=multi-user.target
```

Cadangkan folder `server/data/` secara berkala. Isinya database lisensi dan rahasia token.

## 5. Masuk Google Search

1. Pastikan `siteUrl` sudah domain asli dan situs terbuka lewat HTTPS.
2. Buka Google Search Console, tambahkan properti domain/URL-prefix, lalu verifikasi (isi `googleSiteVerification`, restart server, klik Verify).
3. Kirim `https://domainmu/sitemap.xml` di menu Sitemaps.
4. Di URL Inspection, minta indexing untuk `/`, `/download`, dan `/roles`.

Indexing biasanya butuh beberapa hari. Peringkat tidak bisa dijamin.

## 6. Rilis aplikasi

Secrets repo (Settings > Secrets and variables > Actions), semuanya opsional untuk beta:

| Secret | Isi |
|:--|:--|
| `KEYSTORE_BASE64` | Keystore rilis dalam base64 (`base64 -w0 zevora.jks`) |
| `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` | Data keystore |
| `ADMOB_APP_ID` | App ID AdMob (tanpanya dipakai ID uji Google) |

Lalu:

```bash
git tag v0.1.0-beta
git push origin v0.1.0-beta
```
