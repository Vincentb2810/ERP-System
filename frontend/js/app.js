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

  window.ErpApp = {
    refreshCurrencyDisplays: refreshCurrencyDisplays
  };

  document.addEventListener("DOMContentLoaded", function () {
    refreshCurrencyDisplays();
  });

  document.addEventListener("erp:lang-changed", function () {
    refreshCurrencyDisplays(); // Zahlenformat hängt an der Sprache (de-DE vs en-GB)
  });
})();
