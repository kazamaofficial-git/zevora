'use strict';
const crypto = require('crypto');
const db = require('./db');
const { httpError } = require('./http');

function hashPassword(pw, salt = crypto.randomBytes(16).toString('hex')) {
  return { salt, hash: crypto.scryptSync(pw, salt, 64).toString('hex') };
}
function checkPassword(pw, rec) {
  const a = Buffer.from(hashPassword(pw, rec.salt).hash, 'hex');
  const b = Buffer.from(rec.hash, 'hex');
  return a.length === b.length && crypto.timingSafeEqual(a, b);
}
const b64 = (b) => Buffer.from(b).toString('base64url');
function sign(payload, ttlMs = 12 * 3600e3) {
  const body = b64(JSON.stringify({ ...payload, exp: Date.now() + ttlMs }));
  const sig = crypto.createHmac('sha256', db.secrets.tokenSecret).update(body).digest('base64url');
  return body + '.' + sig;
}
function verify(token) {
  if (!token || !token.includes('.')) return null;
  const [body, sig] = token.split('.');
  const good = crypto.createHmac('sha256', db.secrets.tokenSecret).update(body).digest('base64url');
  const a = Buffer.from(sig), b = Buffer.from(good);
  if (a.length !== b.length || !crypto.timingSafeEqual(a, b)) return null;
  try { const p = JSON.parse(Buffer.from(body, 'base64url').toString()); return p.exp > Date.now() ? p : null; } catch { return null; }
}
function requireAdmin(ctx) {
  const h = ctx.req.headers.authorization || '';
  const p = verify(h.replace(/^Bearer\s+/i, ''));
  if (!p || p.role !== 'admin') throw httpError(401, 'unauthorized', 'Sesi admin tidak valid, silakan login lagi');
  return p;
}
function ensureAdmin() {
  if (db.getAdmin()) return null;
  const password = crypto.randomBytes(9).toString('base64url');
  db.setAdmin({ username: 'admin', ...hashPassword(password) });
  return { username: 'admin', password };
}
module.exports = { hashPassword, checkPassword, sign, verify, requireAdmin, ensureAdmin };
