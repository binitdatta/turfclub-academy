/* Turf Club ERP Academy - step-by-step demo guides (/demo-guide/turfbot, /demo-guide/workforce).
 *   <div data-demo-guide="turfbot">                 progress is remembered per guide in this browser
 *     <input type="checkbox" data-demo-step="p3">  marks a prompt / step done; its row gets .tc-done
 *     <button data-copy="text">                     copies text to the clipboard
 *     <input data-demo-filter>                      filters [data-demo-text] rows
 *     <input type="checkbox" data-demo-hide-done>   hides finished rows
 *     <button data-demo-reset>                      clears the progress
 *     [data-demo-progress-bar], [data-demo-progress-text]
 */
(function () {
  'use strict';

  var root = document.querySelector('[data-demo-guide]');
  if (!root) {
    return;
  }
  var storageKey = 'tc-demo-' + root.getAttribute('data-demo-guide');
  var checks = Array.prototype.slice.call(root.querySelectorAll('[data-demo-step]'));

  function load() {
    try {
      return JSON.parse(window.localStorage.getItem(storageKey) || '{}') || {};
    } catch (e) {
      return {};
    }
  }

  function save(state) {
    try {
      window.localStorage.setItem(storageKey, JSON.stringify(state));
    } catch (e) {
      /* private window or storage blocked: progress just is not remembered */
    }
  }

  function rowOf(el) {
    return el.closest('[data-demo-row]');
  }

  function refresh() {
    var done = 0;
    checks.forEach(function (c) {
      var row = rowOf(c);
      if (row) {
        row.classList.toggle('tc-done', c.checked);
      }
      if (c.checked) {
        done++;
      }
    });
    var pct = checks.length ? Math.round(100 * done / checks.length) : 0;
    root.querySelectorAll('[data-demo-progress-bar]').forEach(function (bar) {
      bar.style.width = pct + '%';
      bar.setAttribute('aria-valuenow', String(pct));
    });
    root.querySelectorAll('[data-demo-progress-text]').forEach(function (t) {
      t.textContent = done + ' of ' + checks.length + ' done';
    });
    applyFilter();
  }

  var state = load();
  checks.forEach(function (c) {
    c.checked = !!state[c.getAttribute('data-demo-step')];
    c.addEventListener('change', function () {
      var s = load();
      if (c.checked) {
        s[c.getAttribute('data-demo-step')] = true;
      } else {
        delete s[c.getAttribute('data-demo-step')];
      }
      save(s);
      refresh();
    });
  });

  var filter = root.querySelector('[data-demo-filter]');
  var hideDone = root.querySelector('[data-demo-hide-done]');

  function applyFilter() {
    var q = filter ? filter.value.trim().toLowerCase() : '';
    var hide = hideDone ? hideDone.checked : false;
    root.querySelectorAll('[data-demo-row]').forEach(function (row) {
      var text = (row.getAttribute('data-demo-text') || row.textContent || '').toLowerCase();
      var finished = row.classList.contains('tc-done');
      row.classList.toggle('tc-demo-hidden', (q && text.indexOf(q) === -1) || (hide && finished));
    });
  }

  if (filter) {
    filter.addEventListener('input', applyFilter);
  }
  if (hideDone) {
    hideDone.addEventListener('change', applyFilter);
  }

  root.querySelectorAll('[data-demo-reset]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      if (!window.confirm('Clear the progress of this demo guide?')) {
        return;
      }
      save({});
      checks.forEach(function (c) { c.checked = false; });
      refresh();
    });
  });

  function copyText(text, btn) {
    function flash() {
      btn.classList.add('tc-copied');
      var icon = btn.querySelector('.bi');
      if (icon) {
        icon.className = 'bi bi-clipboard-check';
      }
      window.setTimeout(function () {
        btn.classList.remove('tc-copied');
        if (icon) {
          icon.className = 'bi bi-clipboard';
        }
      }, 1200);
    }
    if (navigator.clipboard && window.isSecureContext) {
      navigator.clipboard.writeText(text).then(flash, function () { fallback(text); flash(); });
    } else {
      fallback(text);
      flash();
    }
  }

  function fallback(text) {
    var area = document.createElement('textarea');
    area.value = text;
    area.setAttribute('readonly', '');
    area.style.position = 'fixed';
    area.style.opacity = '0';
    document.body.appendChild(area);
    area.select();
    try {
      document.execCommand('copy');
    } catch (e) {
      /* nothing else to try */
    }
    document.body.removeChild(area);
  }

  root.addEventListener('click', function (event) {
    var btn = event.target.closest('[data-copy]');
    if (btn) {
      event.preventDefault();
      copyText(btn.getAttribute('data-copy'), btn);
    }
  });

  refresh();
})();
