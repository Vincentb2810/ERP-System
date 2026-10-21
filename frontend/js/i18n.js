// Sprachumschaltung DE/EN.
// Übersetzungen liegen als reine JS-Objekte in locales-de.js / locales-en.js,
// damit alles auch per Doppelklick (file://) funktioniert, ohne fetch().
(function () {
  "use strict";

  var STORAGE_KEY = "erp.lang";
  var DEFAULT_LANG = "de";

  function dict(lang) {
    return lang === "en" ? window.I18N_EN : window.I18N_DE;
  }

  function getLang() {
    return localStorage.getItem(STORAGE_KEY) || DEFAULT_LANG;
  }

  function setLang(lang) {
    localStorage.setItem(STORAGE_KEY, lang);
    document.documentElement.setAttribute("lang", lang);
    applyTranslations();
    document.dispatchEvent(new CustomEvent("erp:lang-changed", { detail: { lang: lang } }));
  }

  function t(key, fallback) {
    var d = dict(getLang());
    if (d && Object.prototype.hasOwnProperty.call(d, key)) return d[key];
    var de = window.I18N_DE;
    if (de && Object.prototype.hasOwnProperty.call(de, key)) return de[key];
    return fallback !== undefined ? fallback : key;
  }

  function applyTranslations(root) {
    var scope = root || document;

    scope.querySelectorAll("[data-i18n]").forEach(function (el) {
      el.textContent = t(el.getAttribute("data-i18n"));
    });
    scope.querySelectorAll("[data-i18n-placeholder]").forEach(function (el) {
      el.setAttribute("placeholder", t(el.getAttribute("data-i18n-placeholder")));
    });
    scope.querySelectorAll("[data-i18n-title]").forEach(function (el) {
      el.setAttribute("title", t(el.getAttribute("data-i18n-title")));
    });
  }

  document.addEventListener("DOMContentLoaded", function () {
    document.documentElement.setAttribute("lang", getLang());
    applyTranslations();
  });

  window.ErpI18n = {
    t: t,
    getLang: getLang,
    setLang: setLang,
    applyTranslations: applyTranslations
  };
})();
