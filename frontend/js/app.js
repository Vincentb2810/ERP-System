// Seitenübergreifende Kleinigkeiten, die nach dem Shell-Mount laufen.
(function () {
  "use strict";

  function refreshCurrencyDisplays(root) {
    var scope = root || document;
    scope.querySelectorAll(".currency[data-eur]").forEach(function (el) {
      var eur = parseFloat(el.getAttribute("data-eur"));
      if (!isNaN(eur) && window.ErpCurrency) {
        el.textContent = window.ErpCurrency.format(eur);
      }
    });
  }

  // Für Daten aus der API, die per innerHTML eingesetzt werden.
  function escapeHtml(s) {
    return String(s == null ? "" : s).replace(/[&<>"']/g, function (c) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
    });
  }

  window.ErpApp = {
    refreshCurrencyDisplays: refreshCurrencyDisplays,
    escapeHtml: escapeHtml
  };

  document.addEventListener("DOMContentLoaded", function () {
    refreshCurrencyDisplays();
  });

  document.addEventListener("erp:lang-changed", function () {
    refreshCurrencyDisplays(); // Zahlenformat hängt an der Sprache (de-DE vs en-GB)
  });
})();
