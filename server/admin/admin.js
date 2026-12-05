(function () {
  'use strict';
  var TOKEN = sessionStorage.getItem('zv_admin') || '';
  var cfg = null, keys = [], tab = 'pending', filter = '', statusFilter = 'all';
  var $ = function (s) { return document.querySelector(s); };
  var view = $('#view');

  function esc(s) { return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]; }); }
  function toast(m) { var t = $('#toast'); t.textContent = m; t.classList.add('show'); clearTimeout(toast.t); toast.t = setTimeout(function () { t.classList.remove('show'); }, 2600); }
  function fmt(ts) { return ts ? new Date(ts).toLocaleString('id-ID', { dateStyle: 'medium', timeStyle: 'short' }) : '-'; }

  async function api(method, path, body) {
    var r = await fetch('/admin/api' + path, { method: method, headers: { 'Content-Type': 'application/json', Authorization: 'Bearer ' + TOKEN }, body: body ? JSON.stringify(body) : undefined });
    var d = await r.json().catch(function () { return {}; });
    if (r.status === 401) { logout(); throw new Error(d.message || 'Sesi berakhir'); }
    if (!r.ok || d.ok === false) throw new Error(d.message || 'Gagal');
    return d;
  }
  function logout() { TOKEN = ''; sessionStorage.removeItem('zv_admin'); $('#app').hidden = true; $('#login').hidden = false; }

  $('#login-form').addEventListener('submit', async function (e) {
    e.preventDefault(); $('#login-err').textContent = '';
    var f = new FormData(e.target);
    try {
      var r = await fetch('/admin/api/login', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: f.get('username'), password: f.get('password') }) });
      var d = await r.json(); if (!d.ok) throw new Error(d.message);
      TOKEN = d.token; sessionStorage.setItem('zv_admin', TOKEN); start();
    } catch (err) { $('#login-err').textContent = err.message; }
  });
  $('#logout').addEventListener('click', logout);
  $('#tabs').addEventListener('click', function (e) { var b = e.target.closest('button[data-tab]'); if (!b) return; tab = b.dataset.tab; render(); });

  async function start() {
    $('#login').hidden = true; $('#app').hidden = false;
    try { cfg = (await api('GET', '/config')); await reload(); } catch (e) { toast(e.message); }
  }
  async function reload() {
    var d = await api('GET', '/keys'); keys = d.keys;
    var o = await api('GET', '/overview'); renderStats(o); render(o);
  }
  function renderStats(o) {
    var c = o.counts; $('#n-pending').textContent = c.pending || 0;
    $('#stats').innerHTML = [['Total', o.total], ['Aktif', c.active], ['Pending', c.pending], ['Belum dipakai', c.unused], ['Kedaluwarsa', c.expired], ['Dicabut', c.revoked]]
      .map(function (x) { return '<div class="stat"><b>' + (x[1] || 0) + '</b><span>' + x[0] + '</span></div>'; }).join('');
  }

  function render(o) {
    document.querySelectorAll('#tabs button').forEach(function (b) { b.classList.toggle('on', b.dataset.tab === tab); });
    if (tab === 'pending') return renderList(keys.filter(function (k) { return k.status === 'pending'; }), 'Tidak ada permintaan yang menunggu persetujuan.');
    if (tab === 'keys') return renderKeys();
    if (tab === 'create') return renderCreate();
    if (tab === 'log') return renderLog(o);
  }

  function keyCard(k) {
    var dur = k.permanent ? 'Permanen' : k.months + ' bulan';
    var energy = k.unlimited ? 'Energi unlimited' : k.energyPerDay + ' Energi/hari (sisa ' + k.remaining + ')';
    var h = '<article class="card" data-id="' + k.id + '"><div class="row between"><span class="key">' + esc(k.key) + '</span><span class="pill ' + k.status + '">' + k.status + '</span></div>';
    h += '<div class="row"><b>' + esc(k.roleLabel) + '</b><span class="muted">' + dur + ' · ' + energy + ' · maks ' + k.maxDevices + ' device</span></div>';
    if (k.note) h += '<div class="muted">Catatan: ' + esc(k.note) + '</div>';
    h += '<div class="muted">Dibuat ' + fmt(k.createdAt) + (k.activatedAt ? ' · Aktif ' + fmt(k.activatedAt) : '') + (k.expiresAt ? ' · Berakhir ' + fmt(k.expiresAt) : '') + '</div>';
    if (k.pending.length) h += '<div class="devs"><span class="muted">Menunggu persetujuan:</span>' + k.pending.map(function (d) { return devRow(k, d); }).join('') + '</div>';
    if (k.devices.length) h += '<div class="devs"><span class="muted">Device terpasang:</span>' + k.devices.map(function (d) { return devRow(k, d); }).join('') + '</div>';
    h += '<div class="row">';
    if (k.status === 'pending') h += '<button class="btn ok" data-act="accept">Accept</button><button class="btn bad" data-act="reject">Tolak</button>';
    if (k.status === 'active') h += '<button class="btn" data-act="extend">Perpanjang</button>';
    if (['active', 'pending', 'unused', 'expired'].indexOf(k.status) > -1) h += '<button class="btn bad" data-act="revoke">Cabut</button>';
    if (['revoked', 'rejected'].indexOf(k.status) > -1) h += '<button class="btn" data-act="restore">Pulihkan</button>';
    h += '<button class="btn" data-act="copy">Salin key</button><button class="btn" data-act="note">Catatan</button>';
    if (k.role === 'custom') h += '<button class="btn" data-act="custom">Atur Custom</button>';
    h += '<button class="btn bad" data-act="delete">Hapus</button></div></article>';
    return h;
  }
  function devRow(k, d) { return '<div class="dev"><span>' + esc(d.name) + ' <span class="muted">' + fmt(d.at) + '</span></span><button class="btn small bad" data-act="deldev" data-dev="' + esc(d.deviceId) + '">Hapus device</button></div>'; }

  function renderList(list, empty) {
    view.innerHTML = list.length ? list.map(keyCard).join('') : '<p class="muted">' + empty + '</p>';
  }
  function renderKeys() {
    view.innerHTML = '<div class="toolbar"><input id="q" placeholder="Cari key / catatan / device" value="' + esc(filter) + '"><select id="sf"><option value="all">Semua status</option>' +
      ['unused', 'pending', 'active', 'expired', 'rejected', 'revoked'].map(function (s) { return '<option ' + (s === statusFilter ? 'selected' : '') + '>' + s + '</option>'; }).join('') + '</select></div><div id="list"></div>';
    function paint() {
      var q = filter.toLowerCase();
      var l = keys.filter(function (k) {
        if (statusFilter !== 'all' && k.status !== statusFilter) return false;
        if (!q) return true;
        return (k.key + ' ' + k.note + ' ' + k.roleLabel + ' ' + k.devices.concat(k.pending).map(function (d) { return d.name; }).join(' ')).toLowerCase().indexOf(q) > -1;
      });
      $('#list').innerHTML = l.length ? l.map(keyCard).join('') : '<p class="muted">Tidak ada key yang cocok.</p>';
    }
    $('#q').addEventListener('input', function (e) { filter = e.target.value; paint(); });
    $('#sf').addEventListener('change', function (e) { statusFilter = e.target.value; paint(); });
    paint();
  }

  function renderCreate() {
    var roles = Object.keys(cfg.roles);
    view.innerHTML = '<form id="cf" class="card"><div class="grid">' +
      '<label>Role<select name="role" id="role">' + roles.map(function (r) { return '<option value="' + r + '">' + esc(cfg.roles[r].label) + '</option>'; }).join('') + '</select></label>' +
      '<label>Masa berlaku<select name="months" id="months"></select></label>' +
      '<label>Jumlah key<input name="count" type="number" min="1" max="50" value="1"></label>' +
      '<label>Catatan (mis. nama pembeli)<input name="note" maxlength="120"></label></div>' +
      '<div id="custom" hidden><div class="grid">' +
      '<label>Energi per hari<input name="energyPerDay" type="number" min="0" value="' + cfg.roles.custom.energyPerDay + '"></label>' +
      '<label>Maks device<input name="maxDevices" type="number" min="1" value="1"></label>' +
      '<label>Maks game di perpustakaan<input name="maxGames" type="number" min="1" value="' + cfg.roles.custom.maxGames + '"></label></div>' +
      '<label class="checks"><span><input type="checkbox" name="unlimited"> Energi unlimited</span></label><div class="checks">' +
      Object.keys(cfg.permissions).map(function (p) { return '<label><input type="checkbox" name="perm" value="' + p + '"' + (cfg.roles.custom.permissions.indexOf(p) > -1 ? ' checked' : '') + '> ' + esc(cfg.permissions[p]) + '</label>'; }).join('') + '</div></div>' +
      '<div class="row"><button class="btn primary" type="submit">Buat key</button></div></form><div id="made"></div>';
    function syncMonths() {
      var r = cfg.roles[$('#role').value];
      $('#months').innerHTML = cfg.durations.map(function (m) { return '<option value="' + m + '">' + m + ' bulan</option>'; }).join('') + (r.allowPermanent ? '<option value="permanent">Permanen</option>' : '');
      $('#custom').hidden = $('#role').value !== 'custom';
    }
    $('#role').addEventListener('change', syncMonths); syncMonths();
    $('#cf').addEventListener('submit', async function (e) {
      e.preventDefault(); var f = e.target, fd = new FormData(f);
      var body = { role: fd.get('role'), months: fd.get('months') === 'permanent' ? 'permanent' : Number(fd.get('months')), count: Number(fd.get('count')), note: fd.get('note') };
      if (body.role === 'custom') body.custom = { energyPerDay: Number(fd.get('energyPerDay')), maxDevices: Number(fd.get('maxDevices')), maxGames: Number(fd.get('maxGames')), unlimited: !!fd.get('unlimited'), permissions: fd.getAll('perm') };
      try {
        var d = await api('POST', '/keys', body); toast(d.keys.length + ' key dibuat'); await reloadKeysOnly();
        $('#made').innerHTML = '<div class="card"><b>Key baru</b>' + d.keys.map(function (k) { return '<div class="row between"><span class="key">' + esc(k.key) + '</span><button class="btn small" data-copy="' + esc(k.key) + '">Salin</button></div>'; }).join('') + '</div>';
      } catch (err) { toast(err.message); }
    });
  }
  async function reloadKeysOnly() { var d = await api('GET', '/keys'); keys = d.keys; var o = await api('GET', '/overview'); renderStats(o); }

  function renderLog(o) {
    api('GET', '/overview').then(function (o2) {
      view.innerHTML = '<div class="card"><table><thead><tr><th>Waktu</th><th>Aksi</th><th>Detail</th></tr></thead><tbody>' +
        o2.log.map(function (l) { return '<tr><td>' + fmt(l.at) + '</td><td>' + esc(l.action) + '</td><td>' + esc(l.key || l.role || '') + ' ' + esc(l.device || '') + '</td></tr>'; }).join('') + '</tbody></table></div>';
    });
  }

  document.addEventListener('click', async function (e) {
    var cp = e.target.closest('[data-copy]'); if (cp) { navigator.clipboard.writeText(cp.dataset.copy); return toast('Key disalin'); }
    var b = e.target.closest('[data-act]'); if (!b) return;
    var card = b.closest('[data-id]'), id = card.dataset.id, k = keys.find(function (x) { return x.id === id; }), act = b.dataset.act;
    try {
      if (act === 'copy') { navigator.clipboard.writeText(k.key); return toast('Key disalin'); }
      if (act === 'accept' || act === 'reject' || act === 'revoke' || act === 'restore') {
        if (act === 'revoke' && !confirm('Cabut key ' + k.key + '?')) return;
        await api('POST', '/keys/' + id + '/' + act); toast('Berhasil');
      }
      if (act === 'extend') { var m = prompt('Tambah berapa bulan? (' + cfg.durations.join(', ') + ')', '1'); if (!m) return; await api('POST', '/keys/' + id + '/extend', { months: Number(m) }); toast('Diperpanjang'); }
      if (act === 'deldev') { if (!confirm('Hapus device ini dari key?')) return; await api('DELETE', '/keys/' + id + '/devices/' + encodeURIComponent(b.dataset.dev)); toast('Device dihapus'); }
      if (act === 'note') { var n = prompt('Catatan', k.note); if (n === null) return; await api('PATCH', '/keys/' + id, { note: n }); }
      if (act === 'custom') {
        var e1 = prompt('Energi per hari (0 = isi unlimited di langkah berikut)', k.energyPerDay); if (e1 === null) return;
        var u = confirm('Energi unlimited? OK = ya, Batal = tidak');
        var d1 = prompt('Maks device', k.maxDevices); if (d1 === null) return;
        var g1 = prompt('Maks game', k.maxGames); if (g1 === null) return;
        var p1 = prompt('Izin (pisahkan koma):\n' + Object.keys(cfg.permissions).join(', '), k.permissions.join(', ')); if (p1 === null) return;
        await api('PATCH', '/keys/' + id, { custom: { energyPerDay: Number(e1), unlimited: u, maxDevices: Number(d1), maxGames: Number(g1), permissions: p1.split(',').map(function (s) { return s.trim(); }).filter(Boolean) } }); toast('Custom diperbarui');
      }
      if (act === 'delete') { if (!confirm('Hapus key ' + k.key + ' permanen?')) return; await api('DELETE', '/keys/' + id); toast('Key dihapus'); }
      await reload();
    } catch (err) { toast(err.message); }
  });

  if (TOKEN) start(); else $('#login').hidden = false;
})();
