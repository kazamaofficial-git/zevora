'use strict';
// Logika lisensi: key, role, device, Energi, dan iklan reward.
const crypto = require('crypto');
const cfg = require('../config');
const db = require('./db');
const { httpError } = require('./http');

const ALPHA = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
const part = () => Array.from(crypto.randomBytes(4), (b) => ALPHA[b % ALPHA.length]).join('');
const normKey = (k) => String(k || '').trim().toUpperCase();
const findKey = (k) => db.data.keys.find((r) => r.key === normKey(k));

function genKey() {
  for (;;) { const k = `ZEV-${part()}-${part()}-${part()}`; if (!findKey(k)) return k; }
}
function addMonths(ts, m) { const d = new Date(ts); d.setMonth(d.getMonth() + m); return d.getTime(); }
function dayKey() { return new Date(Date.now() + cfg.timezoneOffsetHours * 3600e3).toISOString().slice(0, 10); }

function spec(rec) {
  const base = cfg.roles[rec.role];
  return rec.role === 'custom' ? { ...base, ...(rec.custom || {}) } : base;
}
function energyOf(rec) {
  if (!rec.energy || rec.energy.day !== dayKey()) rec.energy = { day: dayKey(), used: 0, bonus: 0, ads: 0, lastAd: 0 };
  return rec.energy;
}
function effStatus(rec) {
  return rec.status === 'active' && rec.expiresAt && Date.now() > rec.expiresAt ? 'expired' : rec.status;
}
function remaining(rec) {
  const s = spec(rec); if (s.unlimited) return -1;
  const e = energyOf(rec);
  return Math.max(0, s.energyPerDay + e.bonus - e.used);
}
const hasDevice = (rec, id) => (rec.devices || []).some((d) => d.deviceId === id);
const hasPending = (rec, id) => (rec.pending || []).some((d) => d.deviceId === id);

// Respons untuk aplikasi
function view(rec, deviceId) {
  const s = spec(rec);
  let status = effStatus(rec);
  if (status === 'active' && !hasDevice(rec, deviceId)) status = 'unbound';
  else if (status === 'pending') status = hasPending(rec, deviceId) ? 'pending' : 'unbound';
  else if (status === 'unused') status = 'unbound';
  const e = energyOf(rec);
  return {
    ok: true, status, role: rec.role, roleLabel: s.label,
    permanent: rec.status === 'active' && !rec.expiresAt, expiresAt: rec.expiresAt || null,
    unlimited: !!s.unlimited, perDay: s.energyPerDay, remaining: remaining(rec),
    permissions: s.permissions, maxGames: s.maxGames,
    devices: { used: (rec.devices || []).length, max: s.maxDevices },
    ads: { reward: cfg.ads.rewardEnergy, left: Math.max(0, cfg.ads.maxPerDay - e.ads), cooldown: cfg.ads.cooldownSeconds },
  };
}

function activate(key, deviceId, deviceName) {
  if (!key || !deviceId) throw httpError(400, 'bad_request', 'Key dan device wajib diisi');
  const rec = findKey(key);
  if (!rec) return { ok: false, error: 'not_found', message: 'License key tidak ditemukan' };
  const st = effStatus(rec);
  if (st === 'revoked') return { ok: false, error: 'revoked', message: 'License key sudah dicabut' };
  if (st === 'rejected') return { ok: false, error: 'rejected', message: 'Aktivasi key ini ditolak admin' };
  if (st === 'expired') return { ok: false, error: 'expired', message: 'License key sudah kedaluwarsa' };
  const s = spec(rec);
  const dev = { deviceId, name: String(deviceName || 'Android').slice(0, 60), at: Date.now() };
  if (hasDevice(rec, deviceId) || hasPending(rec, deviceId)) return view(rec, deviceId);

  if (st === 'unused') {
    rec.status = 'pending'; rec.requestedAt = Date.now(); rec.pending = [dev];
    db.log('request', { key: rec.key, device: dev.name }); db.save();
    return view(rec, deviceId);
  }
  if (st === 'pending') {
    if ((rec.pending || []).length >= s.maxDevices) return { ok: false, error: 'device_limit', message: 'Key ini sedang menunggu persetujuan dari device lain' };
    rec.pending.push(dev); db.log('request', { key: rec.key, device: dev.name }); db.save();
    return view(rec, deviceId);
  }
  // active: key sudah di-accept, tambah device bila masih ada slot
  if ((rec.devices || []).length >= s.maxDevices) {
    return { ok: false, error: 'device_limit', message: 'Key sudah dipakai di device lain. Minta admin menghapus device lama di Admin Console.' };
  }
  rec.devices.push(dev); db.log('bind', { key: rec.key, device: dev.name }); db.save();
  return view(rec, deviceId);
}

function status(key, deviceId) {
  const rec = findKey(key);
  if (!rec) return { ok: false, error: 'not_found', message: 'License key tidak ditemukan' };
  return view(rec, deviceId);
}

function requireActive(key, deviceId) {
  const rec = findKey(key);
  if (!rec) throw httpError(404, 'not_found', 'License key tidak ditemukan');
  if (effStatus(rec) !== 'active') throw httpError(403, 'inactive', 'License belum aktif atau sudah berakhir');
  if (!hasDevice(rec, deviceId)) throw httpError(403, 'unbound', 'Device ini belum terdaftar pada key');
  return rec;
}

function consume(key, deviceId, mode) {
  if (!['gamespace', 'direct'].includes(mode)) throw httpError(400, 'bad_mode', 'Mode tidak valid');
  const rec = requireActive(key, deviceId);
  const s = spec(rec);
  if (!s.permissions.includes('launch_' + mode)) throw httpError(403, 'forbidden', 'Role kamu tidak punya izin untuk mode ini');
  if (!s.unlimited) {
    const cost = cfg.costs[mode];
    if (remaining(rec) < cost) throw httpError(402, 'no_energy', 'Energi tidak cukup. Tonton iklan untuk menambah Energi.');
    energyOf(rec).used += cost; db.save();
  }
  return { ok: true, remaining: remaining(rec) };
}

function reward(key, deviceId) {
  const rec = requireActive(key, deviceId);
  if (spec(rec).unlimited) throw httpError(400, 'unlimited', 'Role kamu sudah memiliki Energi unlimited');
  const e = energyOf(rec);
  if (e.ads >= cfg.ads.maxPerDay) throw httpError(429, 'ad_limit', 'Batas iklan hari ini sudah tercapai');
  const wait = cfg.ads.cooldownSeconds * 1000 - (Date.now() - e.lastAd);
  if (wait > 0) throw httpError(429, 'cooldown', `Tunggu ${Math.ceil(wait / 1000)} detik sebelum klaim berikutnya`);
  e.bonus += cfg.ads.rewardEnergy; e.ads += 1; e.lastAd = Date.now(); db.save();
  return { ok: true, remaining: remaining(rec), adsLeft: cfg.ads.maxPerDay - e.ads, added: cfg.ads.rewardEnergy };
}

// ---------- Admin ----------
function adminView(rec) {
  const s = spec(rec);
  return {
    id: rec.id, key: rec.key, role: rec.role, roleLabel: s.label, note: rec.note || '',
    status: effStatus(rec), months: rec.months || null, permanent: !rec.months,
    createdAt: rec.createdAt, requestedAt: rec.requestedAt || null, activatedAt: rec.activatedAt || null,
    expiresAt: rec.expiresAt || null, devices: rec.devices || [], pending: rec.pending || [],
    maxDevices: s.maxDevices, unlimited: !!s.unlimited, energyPerDay: s.energyPerDay, maxGames: s.maxGames,
    permissions: s.permissions, remaining: remaining(rec), custom: rec.custom || null,
  };
}
const num = (v, lo, hi, d) => { const n = Math.round(Number(v)); return Number.isFinite(n) ? Math.min(hi, Math.max(lo, n)) : d; };

function cleanCustom(c = {}) {
  const base = cfg.roles.custom;
  const perms = Array.isArray(c.permissions) ? c.permissions.filter((p) => p in cfg.permissions) : base.permissions;
  return {
    unlimited: !!c.unlimited, energyPerDay: num(c.energyPerDay, 0, 100000, base.energyPerDay),
    maxDevices: num(c.maxDevices, 1, 50, base.maxDevices), maxGames: num(c.maxGames, 1, 999, base.maxGames),
    permissions: perms,
  };
}

function createKeys({ role, months, count = 1, note = '', custom }) {
  const r = cfg.roles[role];
  if (!r) throw httpError(400, 'bad_role', 'Role tidak dikenal');
  let m = null;
  if (months === 'permanent' || months === 0 || months === null) {
    if (!r.allowPermanent) throw httpError(400, 'no_permanent', `Role ${r.label} tidak tersedia permanen`);
  } else {
    m = Number(months);
    if (!cfg.durations.includes(m)) throw httpError(400, 'bad_duration', 'Durasi harus 1, 3, atau 9 bulan');
  }
  const n = num(count, 1, 50, 1);
  const out = [];
  for (let i = 0; i < n; i++) {
    const rec = {
      id: crypto.randomUUID(), key: genKey(), role, months: m, note: String(note).slice(0, 120),
      status: 'unused', createdAt: Date.now(), devices: [], pending: [],
    };
    if (role === 'custom') rec.custom = cleanCustom(custom);
    db.data.keys.unshift(rec); out.push(rec);
  }
  db.log('create', { role, count: n, months: m }); db.save();
  return out.map(adminView);
}
const byId = (id) => { const r = db.data.keys.find((k) => k.id === id); if (!r) throw httpError(404, 'not_found', 'Key tidak ditemukan'); return r; };

function accept(id) {
  const rec = byId(id);
  if (rec.status !== 'pending') throw httpError(400, 'bad_state', 'Hanya key berstatus pending yang bisa di-accept');
  const s = spec(rec);
  rec.status = 'active'; rec.activatedAt = Date.now();
  rec.expiresAt = rec.months ? addMonths(rec.activatedAt, rec.months) : null;
  rec.devices = (rec.pending || []).slice(0, s.maxDevices); rec.pending = [];
  db.log('accept', { key: rec.key }); db.save(); return adminView(rec);
}
function reject(id) {
  const rec = byId(id);
  if (rec.status !== 'pending') throw httpError(400, 'bad_state', 'Hanya key berstatus pending yang bisa ditolak');
  rec.status = 'rejected'; rec.pending = []; db.log('reject', { key: rec.key }); db.save(); return adminView(rec);
}
function revoke(id) { const rec = byId(id); rec.status = 'revoked'; db.log('revoke', { key: rec.key }); db.save(); return adminView(rec); }
function restore(id) {
  const rec = byId(id);
  if (!['revoked', 'rejected'].includes(rec.status)) throw httpError(400, 'bad_state', 'Key tidak perlu dipulihkan');
  rec.status = rec.activatedAt ? 'active' : 'unused'; db.log('restore', { key: rec.key }); db.save(); return adminView(rec);
}
function extend(id, months) {
  const rec = byId(id);
  if (rec.status !== 'active' || !rec.expiresAt) throw httpError(400, 'bad_state', 'Hanya key aktif berdurasi yang bisa diperpanjang');
  const m = Number(months);
  if (!cfg.durations.includes(m)) throw httpError(400, 'bad_duration', 'Durasi harus 1, 3, atau 9 bulan');
  rec.expiresAt = addMonths(Math.max(rec.expiresAt, Date.now()), m);
  db.log('extend', { key: rec.key, months: m }); db.save(); return adminView(rec);
}
function removeDevice(id, deviceId) {
  const rec = byId(id);
  rec.devices = (rec.devices || []).filter((d) => d.deviceId !== deviceId);
  rec.pending = (rec.pending || []).filter((d) => d.deviceId !== deviceId);
  if (rec.status === 'pending' && !rec.pending.length) rec.status = 'unused';
  db.log('remove_device', { key: rec.key }); db.save(); return adminView(rec);
}
function update(id, { note, custom }) {
  const rec = byId(id);
  if (note !== undefined) rec.note = String(note).slice(0, 120);
  if (custom && rec.role === 'custom') rec.custom = cleanCustom({ ...rec.custom, ...custom });
  db.save(); return adminView(rec);
}
function remove(id) {
  const rec = byId(id);
  db.data.keys = db.data.keys.filter((k) => k.id !== id); db.log('delete', { key: rec.key }); db.save();
}
function list() { return db.data.keys.map(adminView); }
function overview() {
  const c = { unused: 0, pending: 0, active: 0, expired: 0, revoked: 0, rejected: 0 };
  db.data.keys.forEach((k) => { c[effStatus(k)] = (c[effStatus(k)] || 0) + 1; });
  return { total: db.data.keys.length, counts: c, log: db.data.log.slice(0, 40) };
}

module.exports = { activate, status, consume, reward, createKeys, accept, reject, revoke, restore, extend, removeDevice, update, remove, list, overview };
