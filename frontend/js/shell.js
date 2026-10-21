// App-Shell: Sidebar, Einstellungen, Login-Guard.
// Wird auf jeder ERP-Seite (außer login.html / error.html) eingebunden.
// Anordnung bewusst wie im vorherigen Frontend: schlichte Sidebar mit
// Textlinks, Seitentitel steht im Content statt in einer eigenen Topbar.
// Reine DOM-Erzeugung per JS, kein fetch() von Partial-Dateien, damit das
// Ganze sowohl per "python3 -m http.server" als auch per Doppelklick läuft
// (fetch von lokalen Dateien scheitert unter file:// an CORS).
(function () {
  "use strict";

  var AUTH_KEY = "erp.auth"; // { company, email, tutorial }

  var NAV = [
    { id: "dashboard", href: "index.html", labelKey: "nav.dashboard" },
    { id: "kunden", href: "kunden.html", labelKey: "nav.kunden" },
    { id: "produkte", href: "produkte.html", labelKey: "nav.produkte" },
    { id: "auftraege", href: "auftraege.html", labelKey: "nav.auftraege" },
    { id: "rechnungen", href: "rechnungen.html", labelKey: "nav.rechnungen" },
    { id: "benutzer", href: "benutzer.html", labelKey: "nav.benutzer" }
  ];

  function getAuth() {
    try { return JSON.parse(localStorage.getItem(AUTH_KEY) || "null"); } catch (e) { return null; }
  }

  function requireAuth() {
    var page = document.body.getAttribute("data-page");
    if (page === "login" || page === "error") return;
    if (!getAuth()) {
      location.href = "login.html";
    }
  }

  function logout() {
    localStorage.removeItem(AUTH_KEY);
    location.href = "login.html";
  }

  function buildSidebar() {
    var activePage = document.body.getAttribute("data-page");
    var auth = getAuth();

    var html = '<nav class="sidebar" id="erp-sidebar" aria-label="Hauptnavigation">';
    html += '<div class="sidebar-brand">Mini-ERP</div>';
    html += '<div class="nav">';
    NAV.forEach(function (item) {
      var active = item.id === activePage ? " navlink-active" : "";
      html += '<a class="navlink' + active + '" href="' + item.href + '" data-i18n="' + item.labelKey + '"></a>';
    });
    html += '</div>';

    html += '<div class="sidebar-utility">';
    if (auth) {
      html += '<div class="sidebar-session">' + escapeHtml(auth.company) +
        (auth.email ? ' · ' + escapeHtml(auth.email) : '') + '</div>';
    }
    html += '<button class="navlink" id="erp-settings-btn" data-i18n="topbar.settings"></button>';
    html += '<button class="navlink" id="erp-logout-btn" data-i18n="topbar.logout"></button>';
    html += '</div>';

    html += '</nav>';
    return html;
  }

  function escapeHtml(s) {
    return String(s || "").replace(/[&<>"']/g, function (c) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
    });
  }

  function buildSettingsPanel() {
    var accent = (window.ErpTheme && window.ErpTheme.getAccentId()) || "blue";
    var mode = (window.ErpTheme && window.ErpTheme.getMode()) || null;
    var lang = (window.ErpI18n && window.ErpI18n.getLang()) || "de";
    var currency = (window.ErpCurrency && window.ErpCurrency.getCurrency()) || "EUR";

    var swatches = (window.ErpTheme ? window.ErpTheme.presets : []).map(function (p) {
      var sel = p.id === accent ? " selected" : "";
      return '<span class="swatch' + sel + '" data-accent="' + p.id + '" style="background:' + p.light + '"></span>';
    }).join("");

    var html = '<div class="settings-overlay" id="erp-settings-overlay">';
    html += '<div class="settings-panel">';
    html += '<div class="row" style="justify-content:space-between;margin-bottom:24px"><h2 data-i18n="settings.title"></h2>' +
      '<button class="ctl-btn icon-only" id="erp-settings-close" aria-label="Schließen">&times;</button></div>';

    html += '<div class="settings-section"><h3 data-i18n="settings.appearance"></h3>';
    html += '<div class="mode-row">';
    html += '<button class="ctl-btn' + (mode === "light" ? " selected" : "") + '" id="erp-mode-light" data-i18n="settings.appearance.light"></button>';
    html += '<button class="ctl-btn' + (mode === "dark" ? " selected" : "") + '" id="erp-mode-dark" data-i18n="settings.appearance.dark"></button>';
    html += '</div></div>';

    html += '<div class="settings-section"><h3 data-i18n="settings.accent"></h3><div class="swatch-row">' + swatches + '</div></div>';

    html += '<div class="settings-section"><h3 data-i18n="settings.language"></h3>';
    html += '<div class="mode-row">';
    html += '<button class="ctl-btn' + (lang === "de" ? " selected" : "") + '" id="erp-lang-de">Deutsch</button>';
    html += '<button class="ctl-btn' + (lang === "en" ? " selected" : "") + '" id="erp-lang-en">English</button>';
    html += '</div></div>';

    html += '<div class="settings-section"><h3 data-i18n="settings.currency"></h3>';
    html += '<div class="mode-row">';
    (window.ErpCurrency ? window.ErpCurrency.codes : ["EUR"]).forEach(function (code) {
      html += '<button class="ctl-btn erp-currency-btn' + (code === currency ? " selected" : "") + '" data-currency="' + code + '">' + code + '</button>';
    });
    html += '</div></div>';

    html += '</div></div>';
    return html;
  }

  function wireEvents() {
    var logoutBtn = document.getElementById("erp-logout-btn");
    if (logoutBtn) logoutBtn.addEventListener("click", logout);

    var settingsBtn = document.getElementById("erp-settings-btn");
    var overlay = document.getElementById("erp-settings-overlay");
    var closeBtn = document.getElementById("erp-settings-close");
    if (settingsBtn && overlay) {
      settingsBtn.addEventListener("click", function () { overlay.classList.add("open"); });
    }
    if (closeBtn && overlay) {
      closeBtn.addEventListener("click", function () { overlay.classList.remove("open"); });
      overlay.addEventListener("click", function (e) { if (e.target === overlay) overlay.classList.remove("open"); });
    }

    var modeLight = document.getElementById("erp-mode-light");
    var modeDark = document.getElementById("erp-mode-dark");
    if (modeLight) modeLight.addEventListener("click", function () { window.ErpTheme.setMode("light"); refreshSettingsPanel(); });
    if (modeDark) modeDark.addEventListener("click", function () { window.ErpTheme.setMode("dark"); refreshSettingsPanel(); });

    document.querySelectorAll(".swatch").forEach(function (sw) {
      sw.addEventListener("click", function () {
        window.ErpTheme.setAccentId(sw.getAttribute("data-accent"));
        refreshSettingsPanel();
      });
    });

    var langDe = document.getElementById("erp-lang-de");
    var langEn = document.getElementById("erp-lang-en");
    if (langDe) langDe.addEventListener("click", function () { window.ErpI18n.setLang("de"); refreshSettingsPanel(); });
    if (langEn) langEn.addEventListener("click", function () { window.ErpI18n.setLang("en"); refreshSettingsPanel(); });

    document.querySelectorAll(".erp-currency-btn").forEach(function (btn) {
      btn.addEventListener("click", function () {
        window.ErpCurrency.setCurrency(btn.getAttribute("data-currency"));
        refreshSettingsPanel();
      });
    });
  }

  function refreshSettingsPanel() {
    var old = document.getElementById("erp-settings-overlay");
    var wasOpen = old && old.classList.contains("open");
    if (old) old.outerHTML = buildSettingsPanel();
    var fresh = document.getElementById("erp-settings-overlay");
    if (wasOpen && fresh) fresh.classList.add("open");
    window.ErpI18n.applyTranslations();
    wireEvents();
  }

  function mount() {
    requireAuth();
    var page = document.body.getAttribute("data-page");
    if (page === "login" || page === "error") return;

    var shellMount = document.getElementById("erp-shell-mount");
    if (!shellMount) return;

    var titleKey = document.body.getAttribute("data-title-key") || "";
    var subKey = document.body.getAttribute("data-sub-key") || "";
    var contentHtml = shellMount.innerHTML; // bereits vorhandener Seiteninhalt

    var titleHtml = '<h1 data-i18n="' + titleKey + '"></h1>' +
      (subKey ? '<p class="subtitle" data-i18n="' + subKey + '"></p>' : '');

    shellMount.innerHTML =
      '<div class="app-shell">' +
        buildSidebar() +
        '<div class="main-col"><main class="content">' +
          titleHtml + contentHtml +
        '</main></div>' +
      '</div>' +
      buildSettingsPanel();

    window.ErpI18n.applyTranslations();
    wireEvents();
  }

  document.addEventListener("DOMContentLoaded", mount);

  window.ErpShell = { logout: logout, getAuth: getAuth };
})();
