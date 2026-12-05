'use strict';
// Pemakaian: node scripts/set-admin.js <username> <password>
const db = require('../src/db');
const { hashPassword } = require('../src/auth');
const [, , user, pass] = process.argv;
if (!user || !pass || pass.length < 8) { console.error('Pemakaian: node scripts/set-admin.js <username> <password (min 8 karakter)>'); process.exit(1); }
db.setAdmin({ username: user, ...hashPassword(pass) });
console.log('Admin diperbarui:', user);
