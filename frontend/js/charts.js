// Schlichte, abhängigkeitsfreie SVG-Diagramme (kein Chart.js/React, passt
// zum Rest: kein npm, kein Build). Farben laufen über CSS-Variablen
// (var(--accent) usw.), passen sich also automatisch an Dark/Light an,
// ohne dass bei einem Theme-Wechsel neu gezeichnet werden muss.
(function () {
  "use strict";

  var SVG_NS = "http://www.w3.org/2000/svg";

  function svgEl(tag, attrs) {
    var e = document.createElementNS(SVG_NS, tag);
    for (var k in attrs) {
      if (attrs[k] !== undefined && attrs[k] !== null) e.setAttribute(k, attrs[k]);
    }
    return e;
  }

  // Balkendiagramm. opts: { labels:[...], values:[EUR,...], formatTitle(v) }
  function renderBarChart(container, opts) {
    var labels = opts.labels || [];
    var values = opts.values || [];
    var w = container.clientWidth || 420;
    var h = opts.height || 180;
    var padBottom = 22, padTop = 14, padX = 10;
    var max = Math.max.apply(null, values.concat([1]));
    var n = Math.max(values.length, 1);
    var gap = 12;
    var barW = Math.max((w - padX * 2 - gap * (n - 1)) / n, 4);

    var svg = svgEl("svg", { viewBox: "0 0 " + w + " " + h, width: "100%", height: h, role: "img" });

    values.forEach(function (v, i) {
      var barH = max > 0 ? (h - padBottom - padTop) * (v / max) : 0;
      var x = padX + i * (barW + gap);
      var y = h - padBottom - barH;
      var rect = svgEl("rect", {
        x: x.toFixed(1), y: y.toFixed(1), width: barW.toFixed(1), height: Math.max(barH, 1).toFixed(1),
        rx: 3, fill: "var(--accent)"
      });
      if (opts.formatTitle) {
        var title = document.createElementNS(SVG_NS, "title");
        title.textContent = labels[i] + ": " + opts.formatTitle(v);
        rect.appendChild(title);
      }
      svg.appendChild(rect);

      var label = svgEl("text", {
        x: (x + barW / 2).toFixed(1), y: h - 6, "text-anchor": "middle",
        "font-size": "11", fill: "var(--ink-faint)", "font-family": "var(--font-ui)"
      });
      label.textContent = labels[i];
      svg.appendChild(label);
    });

    container.innerHTML = "";
    container.appendChild(svg);
  }

  // Donut-Diagramm. opts: { segments: [{label, value, color}], size }
  function renderDonutChart(container, opts) {
    var segments = (opts.segments || []).filter(function (s) { return s.value > 0; });
    var total = segments.reduce(function (sum, s) { return sum + s.value; }, 0);
    var size = opts.size || 148;
    var cx = size / 2, cy = size / 2, r = size / 2 - 16, strokeW = 20;
    var circumference = 2 * Math.PI * r;

    var svg = svgEl("svg", { viewBox: "0 0 " + size + " " + size, width: size, height: size, role: "img" });
    var group = svgEl("g", { transform: "rotate(-90 " + cx + " " + cy + ")" });

    if (total === 0) {
      group.appendChild(svgEl("circle", { cx: cx, cy: cy, r: r, fill: "none", stroke: "var(--rule)", "stroke-width": strokeW }));
    } else {
      var offset = 0;
      segments.forEach(function (s) {
        var frac = s.value / total;
        var dash = frac * circumference;
        group.appendChild(svgEl("circle", {
          cx: cx, cy: cy, r: r, fill: "none",
          stroke: s.color, "stroke-width": strokeW,
          "stroke-dasharray": dash.toFixed(2) + " " + (circumference - dash).toFixed(2),
          "stroke-dashoffset": (-offset).toFixed(2)
        }));
        offset += dash;
      });
    }
    svg.appendChild(group);

    var centerText = svgEl("text", {
      x: cx, y: cy + 6, "text-anchor": "middle", "font-size": "20", "font-weight": "600",
      fill: "var(--ink)", "font-family": "var(--font-ui)"
    });
    centerText.textContent = total;
    svg.appendChild(centerText);

    var wrap = document.createElement("div");
    wrap.style.cssText = "display:flex;align-items:center;gap:20px;flex-wrap:wrap";
    wrap.appendChild(svg);

    var legend = document.createElement("div");
    segments.forEach(function (s) {
      var row = document.createElement("div");
      row.style.cssText = "display:flex;align-items:center;gap:8px;margin-bottom:6px;font-size:13px;color:var(--ink-muted)";
      var dot = document.createElement("span");
      dot.style.cssText = "width:10px;height:10px;border-radius:100px;flex:none;background:" + s.color;
      row.appendChild(dot);
      var text = document.createElement("span");
      text.textContent = s.label + " (" + s.value + ")";
      row.appendChild(text);
      legend.appendChild(row);
    });
    wrap.appendChild(legend);

    container.innerHTML = "";
    container.appendChild(wrap);
  }

  window.ErpCharts = { renderBarChart: renderBarChart, renderDonutChart: renderDonutChart };
})();