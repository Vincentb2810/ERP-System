// Gemeinsame Helfer für alle Seiten: Escaping, Status-Badges, Datum und Währung.
(function () {
  "use strict";

  // Status aus der API -> Übersetzungsschlüssel und Badge-Farbe
  var STATUS = {
    order: {
      DRAFT: ["status.order.DRAFT", "neutral"],
      CONFIRMED: ["status.order.CONFIRMED", "neutral"],
      SHIPPED: ["status.order.SHIPPED", "warning"],
      INVOICED: ["status.order.INVOICED", "warning"],
      PAID: ["status.order.PAID", "success"],
      CANCELLED: ["status.order.CANCELLED", "danger"]
    },
    invoice: {
      OPEN: ["status.invoice.OPEN", "neutral"],
      PARTIALLY_PAID: ["status.invoice.PARTIALLY_PAID", "warning"],
      PAID: ["status.invoice.PAID", "success"],
      OVERDUE: ["status.invoice.OVERDUE", "danger"]
    },
    stock: {
      IN_STOCK: ["status.stock.IN_STOCK", "success"],
      LOW: ["status.stock.LOW", "warning"],
      OUT_OF_STOCK: ["status.stock.OUT_OF_STOCK", "danger"]
    }
  };

  // Für alle Daten, die per innerHTML eingesetzt werden.
  function escapeHtml(s) {
    return String(s == null ? "" : s).replace(/[&<>"']/g, function (c) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
    });
  }

  function badge(type, status) {
    var entry = STATUS[type][status] || ["", "neutral"];
    return '<span class="badge ' + entry[1] + '" data-i18n="' + entry[0] + '"></span>';
  }

  function locale() {
    return window.ErpI18n.getLang() === "en" ? "en-GB" : "de-DE";
  }

  // "2026-10-21" -> "21.10.2026" bzw. "21/10/2026"
  function formatDate(iso) {
    if (!iso) return "";
    var p = iso.split("-");
    return new Intl.DateTimeFormat(locale(), { timeZone: "UTC" })
      .format(new Date(Date.UTC(Number(p[0]), Number(p[1]) - 1, Number(p[2]))));
  }

  // Betrag als Platzhalter-Zelle; refreshCurrencyDisplays füllt den Text.
  function money(eur, extraClass) {
    return '<span class="currency ' + (extraClass || "") + '" data-eur="' + escapeHtml(eur) + '">—</span>';
  }

  function refreshCurrencyDisplays(root) {
    (root || document).querySelectorAll(".currency[data-eur]").forEach(function (el) {
      var eur = parseFloat(el.getAttribute("data-eur"));
      if (!isNaN(eur) && window.ErpCurrency) el.textContent = window.ErpCurrency.format(eur);
    });
  }

  // Tabelle befüllen; bei leerer Liste bzw. fehlender Berechtigung (null)
  // eine Hinweiszeile anzeigen.
  function fillTable(tbody, rows, colspan, renderRow) {
    if (rows === null) {
      tbody.innerHTML = '<tr><td colspan="' + colspan + '" class="text-faint" data-i18n="common.forbidden"></td></tr>';
    } else if (rows.length === 0) {
      tbody.innerHTML = '<tr><td colspan="' + colspan + '" class="text-faint" data-i18n="common.empty"></td></tr>';
    } else {
      tbody.innerHTML = rows.map(renderRow).join("");
    }
    window.ErpI18n.applyTranslations(tbody);
    refreshCurrencyDisplays(tbody);
  }

  window.ErpApp = {
    escapeHtml: escapeHtml,
    badge: badge,
    formatDate: formatDate,
    money: money,
    locale: locale,
    fillTable: fillTable,
    refreshCurrencyDisplays: refreshCurrencyDisplays
  };

  document.addEventListener("erp:lang-changed", function () { refreshCurrencyDisplays(); });
})();
