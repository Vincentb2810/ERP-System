// Dünner Wrapper um fetch() für den künftigen Spring-Boot-Backend-Zugriff
// (Punkt 5: Datenbank-/Backend-Anbindung). Aktuell liefern die Seiten noch
// hart codierte Testdaten; sobald echte Endpunkte stehen, läuft jeder Aufruf
// hier durch und zeigt bei Verbindungsverlust die Fehlerseite statt eines
// stillen Fehlers.
(function () {
  "use strict";

  var BASE_URL = window.ERP_API_BASE || "http://localhost:8080/api";
  var TIMEOUT_MS = 6000;

  function withTimeout(promise, ms) {
    var controller = new AbortController();
    var timer = setTimeout(function () { controller.abort(); }, ms);
    return { controller: controller, promise: promise(controller.signal).finally(function () { clearTimeout(timer); }) };
  }

  function goToConnectionError() {
    var here = encodeURIComponent(location.pathname.split("/").pop() || "index.html");
    location.href = "error.html?reason=connection&from=" + here;
  }

  function request(path, options) {
    options = options || {};
    var url = /^https?:\/\//.test(path) ? path : BASE_URL + path;

    var wrapped = withTimeout(function (signal) {
      return fetch(url, Object.assign({ credentials: "include" }, options, { signal: signal }));
    }, options.timeout || TIMEOUT_MS);

    return wrapped.promise
      .then(function (res) {
       if (res.status === 401) {
         location.href = "login.html";
         throw new Error("not-authenticated");
        }
        if (!res.ok && res.status >= 500) {
         throw new Error("server-error-" + res.status);
       }
       return res;
      })
      .catch(function (err) {
        if (err.message !== "not-authenticated" && !options.silent) goToConnectionError();
        throw err;
      });
  }

  window.ErpApi = {
    BASE_URL: BASE_URL,
    get: function (path, options) { return request(path, Object.assign({ method: "GET" }, options)); },
    post: function (path, body, options) {
      return request(path, Object.assign({
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
      }, options));
    },
    goToConnectionError: goToConnectionError
  };
})();
