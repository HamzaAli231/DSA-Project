(() => {
  const $ = s => document.querySelector(s);
  const content = $('#pageContent');
  const dialog = $('#recordDialog');
  const form = $('#recordForm');
  let currentPage = 'dashboard';
  let editingId = null;
  let currentRows = [];

  const modules = {
    customers: { title:'Customers', endpoint:'/customers', id:'customerId', fields:[['customerName','Customer name','text'],['customerPhone','Phone','tel'],['customerEmail','Email','email']] },
    stations: { title:'Gaming Stations', endpoint:'/stations', id:'stationId', fields:[['stationType','Station type','select',['PC','PS5']],['stationNumber','Station number','number'],['stationStatus','Status','select',['AVAILABLE','OCCUPIED','MAINTENANCE']],['hourlyRate','Hourly rate','number']] },
    pcs: { title:'PC Management', endpoint:'/pcs', id:'pcId', fields:[['stationId','Station ID','number'],['processor','Processor','text'],['ram','RAM','text'],['gpu','GPU','text']] },
    ps5: { title:'PS5 Management', endpoint:'/ps5', id:'ps5Id', fields:[['stationId','Station ID','number'],['consoleNumber','Console number','number']] },
    sessions: { title:'Sessions', endpoint:'/sessions', id:'sessionId', fields:[['customerId','Customer ID','number'],['staffId','Staff ID','number'],['stationId','Station ID','number'],['sessionStatus','Session status','select',['ACTIVE','COMPLETED','CANCELLED']] ] },
    payments: { title:'Payments', endpoint:'/payments', id:'paymentId', fields:[['sessionId','Session ID','number'],['amount','Amount','number'],['paymentMethod','Payment method','select',['CASH','CARD','ONLINE']],['paymentStatus','Payment status','select',['PAID','PENDING','FAILED']]] },
    staff: { title:'Staff', endpoint:'/staff', id:'staffId', fields:[['staffName','Staff name','text'],['staffEmail','Email','email'],['staffPassword','Password (new/updated only)','password'],['staffRole','Role','select',['ADMIN','STAFF']],['staffPhone','Phone','tel'],['staffStatus','Status','select',['ACTIVE','INACTIVE']]] },
    queue: { title:'Waiting Queue', endpoint:'/queue', id:'queueId', fields:[['customerId','Customer ID','number'],['stationType','Station type','select',['PC','PS5']],['queuePosition','Queue position','number'],['queueStatus','Queue status','select',['WAITING','IN_PROGRESS','COMPLETED','CANCELLED']]] }
  };
  const labels = {dashboard:'Dashboard',customers:'Customers',stations:'Gaming Stations',pcs:'PC Management',ps5:'PS5 Management',sessions:'Sessions',payments:'Payments',staff:'Staff',queue:'Waiting Queue',reports:'Reports'};

  function toast(message, error=false) {
    const el=document.createElement('div'); el.className='toast'+(error?' error':''); el.textContent=message; $('#toastRegion').append(el); setTimeout(()=>el.remove(),4200);
  }
  function esc(value) { return String(value ?? '').replace(/[&<>"']/g, c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
  function pretty(value) { return String(value ?? '—').replaceAll('_',' '); }
  function setConnection(ok) { $('#connectionLabel').textContent=ok?'CONNECTED':'OFFLINE'; $('#connectionLabel').style.color=ok?'var(--green)':'var(--red)'; }
  async function loadDashboard() {
    const endpoints=[['Customers','/customers','♙'],['Stations','/stations','▣'],['PC Systems','/pcs','▤'],['PS5 Consoles','/ps5','◈'],['Sessions','/sessions','◷'],['Payments','/payments','＄'],['Staff','/staff','♟'],['Queue Entries','/queue','☷']];
    const results=await Promise.allSettled(endpoints.map(x=>API.get(x[1])));
    const count=(r)=>Array.isArray(r)?r.length:(r&&Array.isArray(r.data)?r.data.length:0);
    const ok=results.some(r=>r.status==='fulfilled'); setConnection(ok);
    const stats=endpoints.map((x,i)=>({label:x[0],icon:x[2],value:results[i].status==='fulfilled'?count(results[i].value):'—'}));
    content.innerHTML=`<div class="welcome-row"><div><div class="eyebrow">COMMAND CENTER / OVERVIEW</div><h2>Welcome back, Administrator</h2><p>Your gaming lounge at a glance. Live data is fetched from your Spring Boot API.</p></div><button class="button primary" data-action="refresh">↻ &nbsp; Refresh data</button></div>
      <div class="stats-grid">${stats.slice(0,4).map(s=>stat(s)).join('')}</div><div class="stats-grid">${stats.slice(4).map(s=>stat(s)).join('')}</div>
      <div class="dashboard-grid"><section class="panel"><div class="panel-head"><h3>QUICK ACCESS</h3><span>MANAGEMENT MODULES</span></div><div class="quick-grid">${[['customers','Add customer','Register a new player','＋'],['sessions','Start session','Launch a gaming session','▶'],['stations','Manage stations','Availability and hourly rates','▣'],['payments','Record payment','Track customer payments','＄']].map(a=>`<button class="quick-action" data-page="${a[0]}"><em>${a[3]}</em><b>${a[1]}</b><small>${a[2]}</small></button>`).join('')}</div></section><section class="panel"><div class="panel-head"><h3>SYSTEM STATUS</h3><span>LIVE CONNECTION</span></div><div class="system-line"><span>Backend API</span><b class="status ${ok?'':'off'}">${ok?'Reachable':'Unavailable'}</b></div><div class="system-line"><span>API endpoint</span><b>localhost:8080</b></div><div class="system-line"><span>Frontend</span><b class="status">Online</b></div><p class="report-note">If the API is unavailable, start your Spring Boot backend and check the API URL in Settings.</p></section></div>`;
  }
  function stat(s){return `<article class="stat-card"><div class="stat-top"><span>${s.label}</span><span class="stat-icon">${s.icon}</span></div><div class="stat-value">${esc(s.value)}</div><div class="stat-foot">LIVE DATABASE RECORDS</div></article>`;}
  async function loadModule(page) {
    const m=modules[page]; currentPage=page; $('#pageTitle').textContent=labels[page];
    content.innerHTML=`<div class="loading-state">LOADING ${labels[page].toUpperCase()}...</div>`;
    try {
      const data=await API.get(m.endpoint); currentRows=Array.isArray(data)?data:(Array.isArray(data?.data)?data.data:[]); setConnection(true); renderTable(page,currentRows);
    } catch(e) {setConnection(false);content.innerHTML=`<div class="error-banner">Could not load ${labels[page]}: ${esc(e.message)}<br>Check that the backend is running and the API endpoint is correct.</div><button class="button primary" data-action="refresh">Try again</button>`;}
  }
  function renderTable(page,rows) {
    const m=modules[page]; const keys=[m.id,...m.fields.map(f=>f[0])];
    const cols=keys.filter(k=>!(page==='staff'&&k==='staffPassword'));
    content.innerHTML=`<div class="welcome-row"><div><div class="eyebrow">DATABASE / ${page.toUpperCase()}</div><h2>${labels[page]}</h2><p>Manage ${labels[page].toLowerCase()} records connected to your Oracle database.</p></div><button class="button primary" data-action="add">＋ Add ${page==='pcs'?'PC':page==='ps5'?'PS5':page==='queue'?'Queue entry':page==='stations'?'Station':page==='sessions'?'Session':page==='payments'?'Payment':page==='staff'?'Staff member':'Customer'}</button></div>
    <div class="page-toolbar"><div class="search-box"><span>⌕</span><input id="tableSearch" placeholder="Search records..." /></div><button class="button ghost" data-action="refresh">↻ Refresh</button></div>
    <section class="panel"><div class="table-wrap"><table class="data-table"><thead><tr>${cols.map(k=>`<th>${esc(k.replace(/([A-Z])/g,' $1').toUpperCase())}</th>`).join('')}<th>ACTIONS</th></tr></thead><tbody id="tableBody">${rowsHtml(rows,cols,m)}</tbody></table></div></section>`;
    $('#tableSearch').addEventListener('input',e=>{const q=e.target.value.toLowerCase();$('#tableBody').innerHTML=rowsHtml(rows.filter(r=>JSON.stringify(r).toLowerCase().includes(q)),cols,m);});
  }
  function rowsHtml(rows,cols,m) {
    if(!rows.length)return `<tr><td colspan="${cols.length+1}" class="empty-state">No records found.</td></tr>`;
    return rows.map(r=>`<tr>${cols.map(k=>{let v=r[k]; if(/status/i.test(k)&&v!=null)return `<td><span class="status ${/inactive|available|cancelled|completed|failed/i.test(v)?'off':''}">${esc(pretty(v))}</span></td>`;return `<td>${esc(pretty(v))}</td>`;}).join('')}<td><div class="row-actions"><button class="button small ghost" data-action="edit" data-id="${esc(r[m.id])}">Edit</button><button class="button small danger" data-action="delete" data-id="${esc(r[m.id])}">Delete</button>${m.id==='sessionId'&&String(r.sessionStatus).toUpperCase()==='ACTIVE'?`<button class="button small ghost" data-action="complete" data-id="${esc(r[m.id])}">Complete</button>`:''}</div></td></tr>`).join('');
  }
  function openForm(page,row=null) {
    const m=modules[page]; editingId=row?row[m.id]:null; $('#dialogTitle').textContent=(row?'Edit ':'Add ')+labels[page]; $('#formFields').innerHTML=m.fields.map(([key,label,type,opts])=>{
      if(key==='staffPassword'&&row)return '';
      const val=row?.[key]??''; let control=opts?`<select name="${key}"><option value="">Select ${label}</option>${opts.map(o=>`<option ${String(val).toUpperCase()===o?'selected':''}>${o}</option>`).join('')}</select>`:`<input name="${key}" type="${type}" value="${esc(val)}" ${type==='number'?'step="any"':''} ${key==='staffPassword'?'':'required'} placeholder="Enter ${label.toLowerCase()}" />`;
      return `<label class="field"><span>${label}</span>${control}</label>`;
    }).join(''); dialog.dataset.page=page; dialog.showModal();
  }
  function collectForm(page) {
    const m=modules[page], obj={};
    for(const [key,,type] of m.fields){const el=form.elements[key];if(!el)continue;const value=el.value.trim();if(!value)continue;obj[key]=type==='number'?Number(value):value;}
    return obj;
  }
  async function saveForm(e) {
    e.preventDefault(); const page=dialog.dataset.page,m=modules[page],body=collectForm(page);
    try {if(editingId!=null)await API.put(`${m.endpoint}/${editingId}`,body);else await API.post(m.endpoint,body);dialog.close();toast('Record saved successfully.');await loadModule(page);}catch(err){toast(err.message,true);}
  }
  async function handleAction(action,id) {
    if(action==='refresh'){return currentPage==='dashboard'?loadDashboard():loadModule(currentPage);}
    if(action==='add')return openForm(currentPage);
    const m=modules[currentPage],row=currentRows.find(r=>String(r[m.id])===String(id));
    if(action==='edit')return openForm(currentPage,row);
    if(action==='delete') {if(!confirm(`Delete record ${id}? This cannot be undone.`))return;try{await API.delete(`${m.endpoint}/${id}`);toast('Record deleted.');await loadModule(currentPage);}catch(e){toast(e.message,true);}return;}
    if(action==='complete'){if(!confirm(`Complete session ${id}?`))return;try{await API.patch(`/sessions/${id}/complete`);toast('Session completed.');await loadModule('sessions');}catch(e){toast(e.message,true);}}
  }
  async function loadReports() {
    $('#pageTitle').textContent='Reports';content.innerHTML='<div class="loading-state">GENERATING REPORT SUMMARY...</div>';
    const list=[['Customers','/customers'],['Stations','/stations'],['PCs','/pcs'],['PS5 Consoles','/ps5'],['Sessions','/sessions'],['Payments','/payments'],['Staff','/staff'],['Queue','/queue']];
    const data=await Promise.allSettled(list.map(x=>API.get(x[1])));setConnection(data.some(x=>x.status==='fulfilled'));
    const count=x=>Array.isArray(x)?x.length:0;
    content.innerHTML=`<div class="welcome-row"><div><div class="eyebrow">ANALYTICS / OVERVIEW</div><h2>Operational Summary</h2><p>Live totals retrieved from available backend modules.</p></div><button class="button ghost" data-action="refresh">↻ Refresh</button></div><div class="stats-grid">${list.map((x,i)=>stat({label:x[0],icon:'▥',value:data[i].status==='fulfilled'?count(data[i].value):'N/A'})).join('')}</div><div class="panel"><div class="panel-head"><h3>REPORT SCOPE</h3><span>DATA AVAILABILITY</span></div><p class="report-note">This page currently provides live record counts only. Detailed revenue, profit, usage-duration and date-wise reports require report calculations and confirmed business rules. Booking is not included because no Booking API controller was provided.</p></div>`;
  }
  async function navigate(page){document.querySelectorAll('.nav-item').forEach(b=>b.classList.toggle('active',b.dataset.page===page));$('#sidebar').classList.remove('open');currentPage=page;$('#pageTitle').textContent=labels[page];if(page==='dashboard')return loadDashboard();if(page==='reports')return loadReports();return loadModule(page);}

  $('#mainNav').addEventListener('click',e=>{const b=e.target.closest('[data-page]');if(b)navigate(b.dataset.page);});
  content.addEventListener('click',e=>{const p=e.target.closest('[data-page]');if(p){navigate(p.dataset.page);return;}const a=e.target.closest('[data-action]');if(a)handleAction(a.dataset.action,a.dataset.id);});
  form.addEventListener('submit',saveForm);$('#closeDialog').onclick=()=>dialog.close();$('#cancelDialog').onclick=()=>dialog.close();
  $('#mobileMenu').onclick=()=>$('#sidebar').classList.toggle('open');
  $('#settingsButton').onclick=()=>{$('#apiBaseInput').value=window.LEVEL_ZERO_CONFIG.apiBaseUrl;$('#settingsDialog').showModal();};
  $('#closeSettings').onclick=()=>$('#settingsDialog').close();
  $('#saveSettings').onclick=()=>{const value=$('#apiBaseInput').value.trim().replace(/\/$/,'');if(!/^https?:\/\//.test(value)){toast('Enter a valid URL including http:// or https://',true);return;}localStorage.setItem('levelZeroApiBaseUrl',value);window.LEVEL_ZERO_CONFIG.apiBaseUrl=value;$('#settingsDialog').close();toast('API URL saved.');loadDashboard();};
  $('#testConnection').onclick=async()=>{try{await API.get('/customers');setConnection(true);toast('Backend connection successful.');}catch(e){setConnection(false);toast(e.message,true);}};
  setInterval(()=>$('#clock').textContent=new Date().toLocaleString(),1000);
  loadDashboard();
})();
