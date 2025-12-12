<?php
// Front controller / router (serves API under /api/* and a simple UI at root)

require_once __DIR__ . '/../src/DataStore.php';
require_once __DIR__ . '/../src/CompanyController.php';
require_once __DIR__ . '/../src/StocksController.php';
require_once __DIR__ . '/../src/StockController.php';

$ds = new DataStore(__DIR__ . '/../data/mrf_2024.json');
$companyCtrl = new CompanyController($ds);
$stocksCtrl = new StocksController($ds);
$stockCtrl  = new StockController($ds);

$method = $_SERVER['REQUEST_METHOD'];
$uri = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);

// Normalize base if app is not at webroot (assumes server -t public)
$base = '';
$path = $base . $uri;

// If request is for API endpoints, respond JSON; otherwise render UI HTML.
if (strpos($path, '/api/') === 0) {

    header('Content-Type: application/json; charset=utf-8');
    header('Access-Control-Allow-Origin: *');
    header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
    header('Access-Control-Allow-Headers: Content-Type');

    if ($method === 'OPTIONS') {
        http_response_code(204);
        exit;
    }

    if ($path === '/api/company' && $method === 'GET') {
        $companyCtrl->getCompany();
        exit;
    }

    if ($path === '/api/stocks' || $path === '/api/stocks/') {
        if ($method === 'GET') {
            $stocksCtrl->list();
            exit;
        }
        if ($method === 'POST') {
            $stocksCtrl->create();
            exit;
        }
    }

    if (preg_match('#^/api/stocks/([^/]+)$#', $path, $m)) {
        $month = rawurldecode($m[1]);
        if ($method === 'GET')   { $stockCtrl->get($month); exit; }
        if ($method === 'PUT')   { $stockCtrl->update($month); exit; }
        if ($method === 'DELETE'){ $stockCtrl->delete($month); exit; }
    }

    http_response_code(404);
    echo json_encode(['error' => 'unknown endpoint']);
    exit;
}

// Otherwise serve simple HTML UI
?>
<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width,initial-scale=1" />
<title>MRF 2024 Stocks - UI</title>
<style>
  body{font-family:system-ui,Arial;margin:20px}
  table{border-collapse:collapse;width:100%;margin-top:10px}
  th,td{border:1px solid #ddd;padding:8px;text-align:left}
  th{background:#f4f4f4}
  form{margin-top:12px;margin-bottom:12px}
  input,select,button{padding:6px;margin-right:8px}
  .row{display:flex;gap:12px;flex-wrap:wrap;align-items:center}
  .controls{margin-top:12px}
  .action-btn{padding:4px 8px;margin-right:6px}
</style>
</head>
<body>
<h1>MRF 2024 Stocks - UI</h1>

<section id="company">
  <h2>Company</h2>
  <div id="companyInfo">Loading...</div>
</section>

<section id="list">
  <h2>All Months</h2>
  <button id="refreshBtn">Refresh List</button>
  <div id="listContainer">Loading...</div>
</section>

<section id="single">
  <h2>Single Month</h2>
  <div class="row">
    <input type="text" id="monthInput" placeholder="e.g. Jan-2024" />
    <button id="getBtn">Get</button>
    <button id="deleteBtn">Delete</button>
  </div>
  <pre id="singleResult"></pre>
</section>

<section id="create">
  <h2>Create Month</h2>
  <form id="createForm">
    <input name="month" placeholder="Month (e.g. Jun-2024)" required />
    <input name="open" placeholder="open" type="number" step="1" />
    <input name="high" placeholder="high" type="number" step="1" />
    <input name="low" placeholder="low" type="number" step="1" />
    <input name="close" placeholder="close" type="number" step="1" />
    <input name="volume" placeholder="volume" type="number" step="1" />
    <button type="submit">Create</button>
  </form>
  <div id="createResult"></div>
</section>

<section id="update">
  <h2>Update Month</h2>
  <form id="updateForm">
    <input name="month" placeholder="Existing month (e.g. Jun-2024)" required />
    <input name="open" placeholder="open" type="number" step="1" />
    <input name="high" placeholder="high" type="number" step="1" />
    <input name="low" placeholder="low" type="number" step="1" />
    <input name="close" placeholder="close" type="number" step="1" />
    <input name="volume" placeholder="volume" type="number" step="1" />
    <button type="submit">Update</button>
  </form>
  <div id="updateResult"></div>
</section>

<script>
const api = (path, opts) => fetch(path, Object.assign({
  headers: {'Content-Type': 'application/json'}
}, opts)).then(async r => {
  const text = await r.text();
  try { return {ok: r.ok, status: r.status, body: text ? JSON.parse(text) : null}; }
  catch(e){ return {ok: r.ok, status: r.status, body: text}; }
});

async function loadCompany(){
  const res = await api('/api/company');
  const el = document.getElementById('companyInfo');
  if (!res.ok) el.textContent = 'Error loading company: ' + (res.body?.error||res.status);
  else el.innerHTML = '<strong>' + escapeHtml(res.body.name) + '</strong> — ' + escapeHtml(res.body.industry) + ' (' + escapeHtml(res.body.exchange) + ')';
}

async function loadList(){
  const container = document.getElementById('listContainer');
  container.textContent = 'Loading...';
  const res = await api('/api/stocks');
  if (!res.ok) { container.textContent = 'Error: ' + (res.body?.error||res.status); return; }
  const rows = res.body;
  if (!Array.isArray(rows) || rows.length === 0) { container.textContent = 'No data'; return; }

  const table = document.createElement('table');
  const thead = document.createElement('thead');
  thead.innerHTML = '<tr><th>Month</th><th>Open</th><th>High</th><th>Low</th><th>Close</th><th>Volume</th><th>Actions</th></tr>';
  table.appendChild(thead);
  const tbody = document.createElement('tbody');

  rows.forEach(r => {
    const tr = document.createElement('tr');

    const tdMonth = document.createElement('td'); tdMonth.textContent = r.month || ''; tr.appendChild(tdMonth);
    const tdOpen  = document.createElement('td'); tdOpen.textContent = r.open ?? ''; tr.appendChild(tdOpen);
    const tdHigh  = document.createElement('td'); tdHigh.textContent = r.high ?? ''; tr.appendChild(tdHigh);
    const tdLow   = document.createElement('td'); tdLow.textContent = r.low ?? ''; tr.appendChild(tdLow);
    const tdClose = document.createElement('td'); tdClose.textContent = r.close ?? ''; tr.appendChild(tdClose);
    const tdVol   = document.createElement('td'); tdVol.textContent = r.volume ?? ''; tr.appendChild(tdVol);

    const tdActions = document.createElement('td');

    const editBtn = document.createElement('button');
    editBtn.textContent = 'Edit';
    editBtn.className = 'action-btn';
    editBtn.addEventListener('click', () => editRow(r.month));
    tdActions.appendChild(editBtn);

    const delBtn = document.createElement('button');
    delBtn.textContent = 'Delete';
    delBtn.className = 'action-btn';
    delBtn.addEventListener('click', () => deleteRow(r.month));
    tdActions.appendChild(delBtn);

    tr.appendChild(tdActions);
    tbody.appendChild(tr);
  });

  table.appendChild(tbody);
  container.innerHTML = '';
  container.appendChild(table);
}

async function editRow(month){
  if (!month) return;
  const res = await api('/api/stocks/' + encodeURIComponent(month));
  if (!res.ok) return alert('Failed to load month: ' + (res.body?.error || res.status));
  const data = res.body;
  const form = document.getElementById('updateForm');
  form.elements['month'].value = data.month || '';
  form.elements['open'].value  = data.open ?? '';
  form.elements['high'].value  = data.high ?? '';
  form.elements['low'].value   = data.low ?? '';
  form.elements['close'].value = data.close ?? '';
  form.elements['volume'].value= data.volume ?? '';
  document.getElementById('updateResult').textContent = 'Loaded ' + month + ' into update form.';
  form.scrollIntoView({behavior:'smooth'});
}

async function deleteRow(month){
  if (!month) return;
  if (!confirm('Delete ' + month + '?')) return;
  const r = await fetch('/api/stocks/' + encodeURIComponent(month), {method:'DELETE'});
  if (r.status === 204) { alert('Deleted'); loadList(); } else {
    const txt = await r.text();
    alert('Delete failed: ' + txt);
  }
}

document.getElementById('refreshBtn').addEventListener('click', loadList);
document.getElementById('getBtn').addEventListener('click', async () => {
  const month = document.getElementById('monthInput').value.trim();
  if (!month) return alert('Enter month');
  const res = await api('/api/stocks/' + encodeURIComponent(month));
  document.getElementById('singleResult').textContent = res.ok ? JSON.stringify(res.body, null, 2) : 'Error: ' + (res.body?.error||res.status);
});
document.getElementById('deleteBtn').addEventListener('click', async () => {
  const month = document.getElementById('monthInput').value.trim();
  if (!month) return alert('Enter month');
  if (!confirm('Delete ' + month + '?')) return;
  const r = await fetch('/api/stocks/' + encodeURIComponent(month), {method:'DELETE'});
  if (r.status === 204) { alert('Deleted'); loadList(); } else {
    const txt = await r.text();
    alert('Delete failed: ' + txt);
  }
});

document.getElementById('createForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const body = {};
  fd.forEach((v,k)=>{ if (v !== '') body[k]= isNumeric(v) ? Number(v) : v });
  const res = await api('/api/stocks', {method:'POST', body: JSON.stringify(body)});
  document.getElementById('createResult').textContent = res.ok ? 'Created: ' + JSON.stringify(res.body) : 'Error: ' + (res.body?.error||res.status);
  if (res.ok) { loadList(); e.target.reset(); }
});

document.getElementById('updateForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const month = (fd.get('month')||'').trim();
  if (!month) return alert('Provide month to update');
  const body = {};
  ['open','high','low','close','volume'].forEach(k=>{
    const v = fd.get(k);
    if (v !== null && v !== '') body[k] = isNumeric(v) ? Number(v) : v;
  });
  const res = await api('/api/stocks/' + encodeURIComponent(month), {method:'PUT', body: JSON.stringify(body)});
  document.getElementById('updateResult').textContent = res.ok ? 'Updated: ' + JSON.stringify(res.body) : 'Error: ' + (res.body?.error||res.status);
  if (res.ok) loadList();
});

function isNumeric(v){ return !isNaN(v) && v !== ''; }
function escapeHtml(s){ if (!s) return ''; return String(s).replace(/[&<>"']/g, c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }

window.addEventListener('load', ()=>{ loadCompany(); loadList(); });
</script>
</body>
</html>