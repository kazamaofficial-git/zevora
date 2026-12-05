'use strict';
// Router HTTP mini tanpa dependensi.
const http = require('http');
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const MIME = {
  '.html': 'text/html; charset=utf-8', '.css': 'text/css; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8', '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml', '.png': 'image/png', '.jpg': 'image/jpeg', '.ico': 'image/x-icon',
  '.webmanifest': 'application/manifest+json', '.txt': 'text/plain; charset=utf-8',
  '.xml': 'application/xml; charset=utf-8', '.woff2': 'font/woff2',
};

class App {
  constructor() { this.routes = []; this.statics = []; this.notFound = null; this.extraHeaders = {}; }

  add(method, pattern, handler) {
    const keys = [];
    const re = new RegExp('^' + pattern.replace(/:([a-zA-Z]+)/g, (_, k) => { keys.push(k); return '([^/]+)'; }) + '/?$');
    this.routes.push({ method, re, keys, handler });
  }
  get(p, h) { this.add('GET', p, h); }
  post(p, h) { this.add('POST', p, h); }
  patch(p, h) { this.add('PATCH', p, h); }
  delete(p, h) { this.add('DELETE', p, h); }
  static(prefix, dir) { this.statics.push({ prefix, dir: path.resolve(dir) }); }

  async handle(req, res) {
    res.setHeader('X-Content-Type-Options', 'nosniff');
    res.setHeader('Referrer-Policy', 'strict-origin-when-cross-origin');
    res.setHeader('X-Frame-Options', 'DENY');
    for (const [k, v] of Object.entries(this.extraHeaders)) res.setHeader(k, v);
    const url = new URL(req.url, 'http://localhost');
    const ctx = {
      req, res, url, query: Object.fromEntries(url.searchParams), params: {}, body: {},
      ip: (req.headers['x-forwarded-for'] || req.socket.remoteAddress || '').split(',')[0].trim(),
    };
    try {
      for (const r of this.routes) {
        if (r.method !== req.method) continue;
        const m = r.re.exec(url.pathname);
        if (!m) continue;
        r.keys.forEach((k, i) => { ctx.params[k] = decodeURIComponent(m[i + 1]); });
        if (req.method !== 'GET') ctx.body = await readBody(req);
        return await r.handler(ctx);
      }
      if (req.method === 'GET' || req.method === 'HEAD') {
        for (const s of this.statics) {
          if (url.pathname.startsWith(s.prefix)) {
            const rel = decodeURIComponent(url.pathname.slice(s.prefix.length));
            if (serveFile(res, s.dir, rel)) return;
          }
        }
      }
      if (this.notFound) return await this.notFound(ctx);
      send(res, 404, 'Tidak ditemukan', 'text/plain; charset=utf-8');
    } catch (e) {
      if (e && e.status) return json(res, e.status, { ok: false, error: e.code || 'error', message: e.message });
      console.error(e);
      json(res, 500, { ok: false, error: 'server', message: 'Terjadi kesalahan server' });
    }
  }

  listen(port, cb) { return http.createServer((q, s) => this.handle(q, s)).listen(port, cb); }
}

function readBody(req) {
  return new Promise((resolve, reject) => {
    let size = 0; const chunks = [];
    req.on('data', (c) => {
      size += c.length;
      if (size > 200 * 1024) { reject(httpError(413, 'too_large', 'Body terlalu besar')); req.destroy(); return; }
      chunks.push(c);
    });
    req.on('end', () => {
      if (!chunks.length) return resolve({});
      try { resolve(JSON.parse(Buffer.concat(chunks).toString('utf8'))); }
      catch { reject(httpError(400, 'bad_json', 'JSON tidak valid')); }
    });
    req.on('error', reject);
  });
}

function serveFile(res, dir, rel) {
  const full = path.resolve(dir, '.' + path.sep + rel);
  if (!full.startsWith(dir + path.sep) && full !== dir) return false;
  let st; try { st = fs.statSync(full); } catch { return false; }
  if (!st.isFile()) return false;
  const ext = path.extname(full).toLowerCase();
  const type = MIME[ext] || 'application/octet-stream';
  const headers = { 'Content-Type': type, 'Cache-Control': ext === '.html' ? 'no-cache' : 'public, max-age=3600' };
  if (canGzip(res, type) && st.size > 1024) {
    res.writeHead(200, { ...headers, 'Content-Encoding': 'gzip', Vary: 'Accept-Encoding' });
    fs.createReadStream(full).pipe(zlib.createGzip()).pipe(res);
  } else {
    res.writeHead(200, { ...headers, 'Content-Length': st.size });
    fs.createReadStream(full).pipe(res);
  }
  return true;
}

const COMPRESSIBLE = /^(text\/|application\/(json|xml|javascript)|image\/svg)/;
function canGzip(res, type) {
  const ae = (res.req && res.req.headers['accept-encoding']) || '';
  return /\bgzip\b/.test(ae) && COMPRESSIBLE.test(type);
}
function send(res, code, body, type = 'text/html; charset=utf-8', headers = {}) {
  if (body && body.length > 1024 && canGzip(res, type)) {
    const z = zlib.gzipSync(body);
    res.writeHead(code, { 'Content-Type': type, 'Content-Encoding': 'gzip', Vary: 'Accept-Encoding', 'Content-Length': z.length, ...headers });
    return res.end(z);
  }
  res.writeHead(code, { 'Content-Type': type, ...headers });
  res.end(body);
}
function json(res, code, obj) { send(res, code, JSON.stringify(obj), 'application/json; charset=utf-8', { 'Cache-Control': 'no-store' }); }
function httpError(status, code, message) { const e = new Error(message); e.status = status; e.code = code; return e; }

const hits = new Map();
function rateLimit(ctx, bucket, max, windowMs = 60000) {
  const k = bucket + ':' + ctx.ip; const now = Date.now();
  const arr = (hits.get(k) || []).filter((t) => now - t < windowMs);
  arr.push(now); hits.set(k, arr);
  if (arr.length > max) throw httpError(429, 'rate_limited', 'Terlalu banyak permintaan, coba lagi sebentar');
}
setInterval(() => { const now = Date.now(); for (const [k, v] of hits) if (!v.some((t) => now - t < 60000)) hits.delete(k); }, 60000).unref();

module.exports = { App, send, json, httpError, rateLimit };
