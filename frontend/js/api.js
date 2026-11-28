// Zugriff auf die REST-API des Backends. Frontend und API laufen auf demselben
// Server, daher reichen relative Pfade und das Session-Cookie wird automatisch
// mitgeschickt.
//
// - 401 (nicht angemeldet): Weiterleitung zur Anmeldung
// - 403 (keine Berechtigung): wird an die Seite durchgereicht
// - Netzwerkfehler / 5xx: Weiterleitung auf die Fehlerseite
(function () {
  "use strict";

  var BASE_URL = "/api";
  var TIMEOUT_MS = 8000;

  // CSRF-Schutz: Spring legt das Token im Cookie XSRF-TOKEN ab, bei POST muss
  // es als Header X-XSRF-TOKEN zurückkommen.
  function readCsrfCookie() {
    var match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
    return match ? decodeURIComponent(match[1]) : null;
  }

  function csrfToken() {
    var token = readCsrfCookie();
    if (token) return Promise.resolve(token);
    return fetch(BASE_URL + "/auth/csrf")
      .then(function (res) { return res.json(); })
      .then(function (data) { return readCsrfCookie() || data.token; });
  }

  // Promise, das nie erfüllt wird: Die Seite wird gerade verlassen, die
  // aufrufende Seite soll nichts mehr rendern.
  function leavePage(url) {
    location.href = url;
    return new Promise(function () {});
  }

  function request(path, options) {
    options = options || {};
    var controller = new AbortController();
    var timer = setTimeout(function () { controller.abort(); }, TIMEOUT_MS);

    return fetch(BASE_URL + path, Object.assign({}, options, { signal: controller.signal }))
      .finally(function () { clearTimeout(timer); })
      .then(function (res) {
        if (res.status === 401 && !options.allowUnauthorized) return leavePage("login.html");
        if (res.status >= 500) return Promise.reject(new Error("server-error-" + res.status));
        return res;
      })
      .catch(function () {
        var here = encodeURIComponent(location.pathname.split("/").pop() || "index.html");
        return leavePage("error.html?from=" + here);
      });
  }

  // GET, liefert das JSON bzw. null bei 403 (keine Berechtigung) und 404.
  function getJson(path) {
    return request(path).then(function (res) {
      if (res.status === 403 || res.status === 404) return null;
      return res.json();
    });
  }

  // POST als Formular (Login/Logout), mit CSRF-Token.
  function postForm(path, fields, options) {
    return csrfToken().then(function (token) {
      return request(path, Object.assign({
        method: "POST",
        headers: { "X-XSRF-TOKEN": token },
        body: new URLSearchParams(fields || {})
      }, options));
    });
  }

  window.ErpApi = {
    request: request,
    getJson: getJson,
    postForm: postForm
  };
})();
