(function () {
  'use strict';
  var dl = document.getElementById('dl');
  var hero = document.getElementById('hero-version');
  if (!dl && !hero) return;

  function fmtSize(b) { return b > 1048576 ? (b / 1048576).toFixed(1) + ' MB' : Math.round(b / 1024) + ' KB'; }
  function fmtDate(s) { try { return new Date(s).toLocaleDateString('id-ID', { day: 'numeric', month: 'long', year: 'numeric' }); } catch (e) { return ''; } }

  fetch('/api/release/latest').then(function (r) { return r.json(); }).then(function (d) {
    if (!d.ok) throw new Error('no release');
    if (hero) hero.textContent = 'Versi ' + d.version + ' · Android 8.0 ke atas · APK universal';
    if (!dl) return;
    document.getElementById('dl-version').textContent = 'Zevora ' + d.version + (d.prerelease ? ' (beta)' : '');
    var info = [];
    if (d.publishedAt) info.push('Dirilis ' + fmtDate(d.publishedAt));
    if (d.asset) info.push(fmtSize(d.asset.size));
    document.getElementById('dl-info').textContent = info.join(' · ');
    if (!d.asset) { document.getElementById('dl-btn').setAttribute('href', d.pageUrl); }
    var notes = document.getElementById('dl-notes');
    if (notes && d.notes) notes.textContent = d.notes.replace(/[#*`>]/g, '').trim().slice(0, 600);
    dl.dataset.state = 'ready';
  }).catch(function () {
    if (!dl) return;
    document.getElementById('dl-version').textContent = 'Belum ada rilis';
    document.getElementById('dl-info').textContent = 'Rilis pertama akan muncul di sini setelah dipublikasikan di GitHub.';
    dl.dataset.state = 'empty';
  });
})();
