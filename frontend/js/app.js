function formatEUR(n) {
  var parts = n.toFixed(2).split('.');
  parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  return parts.join(',') + ' €';
}

function logout() {
  localStorage.removeItem('erpSession');
  window.location.href = 'login.html';
}

function showSession() {
  var session = JSON.parse(localStorage.getItem('erpSession') || 'null');
  var el = document.getElementById('session-info');
  if (session && el) {
    el.textContent = 'Angemeldet als ' + session.firma;
  }
}
