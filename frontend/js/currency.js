// Übergreifende Währungsanzeige. Alle Testdaten sind in EUR hinterlegt;
// hier wird nur die Anzeige umgerechnet (feste Demo-Kurse, kein Live-FX-Call).
(function () {
  "use strict";

  var STORAGE_KEY = "erp.currency";
  var DEFAULT_CURRENCY = "EUR";

  var RATES_FROM_EUR = {
    EUR: 1,
    USD: 1.08,
    GBP: 0.84
  };

  function getCurrency() {
    return localStorage.getItem(STORAGE_KEY) || DEFAULT_CURRENCY;
  }

  function setCurrency(code) {
    localStorage.setItem(STORAGE_KEY, code);
    document.dispatchEvent(new CustomEvent("erp:currency-changed", { detail: { currency: code } }));
    if (window.ErpApp && typeof window.ErpApp.refreshCurrencyDisplays === "function") {
      window.ErpApp.refreshCurrencyDisplays();
    }
  }

  // amountEur: Betrag in Euro (so wie die Testdaten hinterlegt sind)
  function format(amountEur) {
    var code = getCurrency();
    var rate = RATES_FROM_EUR[code] || 1;
    var value = amountEur * rate;
    var lang = (window.ErpI18n && window.ErpI18n.getLang()) || "de";
    var locale = lang === "en" ? "en-GB" : "de-DE";
    try {
      return new Intl.NumberFormat(locale, { style: "currency", currency: code }).format(value);
    } catch (e) {
      return value.toFixed(2) + " " + code;
    }
  }

  document.addEventListener("DOMContentLoaded", function () {
    if (window.ErpApp && typeof window.ErpApp.refreshCurrencyDisplays === "function") {
      window.ErpApp.refreshCurrencyDisplays();
    }
  });

  window.ErpCurrency = {
    getCurrency: getCurrency,
    setCurrency: setCurrency,
    format: format,
    codes: Object.keys(RATES_FROM_EUR)
  };
})();
