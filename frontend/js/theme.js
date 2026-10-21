// Dark/Light-Umschaltung + Live-Anpassung der Akzentfarbe.
(function () {
  "use strict";

  var MODE_KEY = "erp.theme";       // "light" | "dark"
  var ACCENT_KEY = "erp.accent";    // hex string, optional override

  var ACCENT_PRESETS = [
    { id: "blue", light: "#2563EB", dark: "#3B82F6" },
    { id: "forest", light: "#059669", dark: "#34D399" },
    { id: "violet", light: "#7C3AED", dark: "#A78BFA" },
    { id: "brick", light: "#DC2626", dark: "#F87171" }
  ];

  function getMode() {
    var stored = localStorage.getItem(MODE_KEY);
    if (stored === "light" || stored === "dark") return stored;
    return null; // null = folgt Systemeinstellung
  }

  function setMode(mode) {
    if (mode) {
      localStorage.setItem(MODE_KEY, mode);
      document.documentElement.setAttribute("data-theme", mode);
    } else {
      localStorage.removeItem(MODE_KEY);
      document.documentElement.removeAttribute("data-theme");
    }
    applyAccent();
    document.dispatchEvent(new CustomEvent("erp:theme-changed"));
  }

  function effectiveMode() {
    var m = getMode();
    if (m) return m;
    return window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }

  function getAccentId() {
    return localStorage.getItem(ACCENT_KEY) || "blue";
  }

  function setAccentId(id) {
    localStorage.setItem(ACCENT_KEY, id);
    applyAccent();
  }

  function applyAccent() {
    var preset = ACCENT_PRESETS.find(function (p) { return p.id === getAccentId(); }) || ACCENT_PRESETS[0];
    var mode = effectiveMode();
    var hex = mode === "dark" ? preset.dark : preset.light;
    document.documentElement.style.setProperty("--accent", hex);
    document.documentElement.style.setProperty("--accent-hover", hex);
  }

  document.addEventListener("DOMContentLoaded", function () {
    var m = getMode();
    if (m) document.documentElement.setAttribute("data-theme", m);
    applyAccent();
  });

  window.ErpTheme = {
    getMode: getMode,
    setMode: setMode,
    effectiveMode: effectiveMode,
    getAccentId: getAccentId,
    setAccentId: setAccentId,
    presets: ACCENT_PRESETS
  };
})();
