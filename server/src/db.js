'use strict';
// Penyimpanan JSON (atomic write) + rahasia otomatis. Tanpa database eksternal.
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const DIR = process.env.ZEVORA_DATA || path.join(__dirname, '..', 'data');
const FILE = path.join(DIR, 'db.json');
fs.mkdirSync(DIR, { recursive: true });

function atomicWrite(file, text) {
  const tmp = file + '.tmp';
  fs.writeFileSync(tmp, text, { mode: 0o600 });
  fs.renameSync(tmp, file);
}

let data = { keys: [], log: [] };
if (fs.existsSync(FILE)) {
  try { data = JSON.parse(fs.readFileSync(FILE, 'utf8')); }
  catch (e) { fs.copyFileSync(FILE, FILE + '.corrupt-' + Date.now()); console.error('db.json rusak, dicadangkan.'); }
}
data.keys = data.keys || [];
data.log = data.log || [];

function save() { atomicWrite(FILE, JSON.stringify(data)); }
function log(action, detail = {}) {
  data.log.unshift({ at: Date.now(), action, ...detail });
  if (data.log.length > 500) data.log.length = 500;
}

// ---- rahasia & admin ----
const SECRETS = path.join(DIR, 'secrets.json');
function loadJson(file) { try { return JSON.parse(fs.readFileSync(file, 'utf8')); } catch { return null; } }

let secrets = loadJson(SECRETS);
if (!secrets) { secrets = { tokenSecret: crypto.randomBytes(32).toString('hex') }; atomicWrite(SECRETS, JSON.stringify(secrets)); }

const ADMIN = path.join(DIR, 'admin.json');
function getAdmin() { return loadJson(ADMIN); }
function setAdmin(obj) { atomicWrite(ADMIN, JSON.stringify(obj)); }

module.exports = { get data() { return data; }, save, log, secrets, getAdmin, setAdmin };
