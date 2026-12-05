// Konfigurasi Zevora. Semua pengaturan non-rahasia ada di sini (config in code).
// Rahasia (secret token & password admin) dibuat otomatis di data/ dan tidak masuk git.
module.exports = {
  port: 3000,
  siteUrl: 'https://zevora.example.com', // GANTI dengan domain asli (dipakai sitemap, canonical, Open Graph)
  googleSiteVerification: '', // isi kode dari Google Search Console (metode tag HTML) untuk verifikasi
  timezoneOffsetHours: 7, // Energi harian reset pukul 00:00 WIB

  github: {
    owner: 'kazamaofficial-git',
    repo: 'zevora',
    token: '', // opsional: isi jika repo privat / kena rate limit (read-only)
    cacheMinutes: 5,
  },

  telegram: { username: 'DhilzzKZ', channel: 'kazamachannel' },

  // Biaya Energi sekali peluncuran
  costs: { gamespace: 80, direct: 40 },

  // Tambah Energi dengan menonton iklan reward
  ads: { rewardEnergy: 40, maxPerDay: 10, cooldownSeconds: 30 },

  // Masa berlaku (bulan). Permanen hanya untuk role dengan allowPermanent.
  durations: [1, 3, 9],

  permissions: {
    launch_gamespace: 'Peluncuran mode Game Space',
    launch_direct: 'Peluncuran Buka Langsung',
    labs_monitor: 'Game-Labs: Monitor Sesi',
    labs_dns: 'Game-Labs: Pengatur DNS & Latensi',
  },

  roles: {
    basic: {
      label: 'Basic', unlimited: false, energyPerDay: 240, maxDevices: 1, maxGames: 10,
      permissions: ['launch_gamespace', 'launch_direct', 'labs_monitor'], allowPermanent: false,
    },
    premium: {
      label: 'Premium', unlimited: true, energyPerDay: 0, maxDevices: 1, maxGames: 30,
      permissions: ['launch_gamespace', 'launch_direct', 'labs_monitor', 'labs_dns'], allowPermanent: false,
    },
    founder: {
      label: 'Founder', unlimited: true, energyPerDay: 0, maxDevices: 3, maxGames: 999,
      permissions: ['launch_gamespace', 'launch_direct', 'labs_monitor', 'labs_dns'], allowPermanent: true,
    },
    custom: {
      label: 'Custom', unlimited: false, energyPerDay: 500, maxDevices: 1, maxGames: 20,
      permissions: ['launch_gamespace', 'launch_direct'], allowPermanent: true,
    },
  },
};
