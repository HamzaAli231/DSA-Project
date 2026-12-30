(() => {
  const $ = s => document.querySelector(s);
  const content = $('#pageContent'), dialog = $('#recordDialog'), form = $('#recordForm');
  let currentPage = 'dashboard', editingId = null, currentRows = [], currentUser = null;
  let loginCarouselTimer = null;
  const role = () => String(currentUser?.role || '').trim().toUpperCase();

  function buildLoginScreen() {
    if ($('#levelZeroLogin')) return;

    const style = document.createElement('style');
    style.textContent = `
      #levelZeroLogin{position:fixed;inset:0;z-index:9999;display:grid;grid-template-columns:1.15fr .85fr;background:#050b13;color:#eaf8ff;font-family:Inter,Arial,sans-serif;overflow:hidden}
      #levelZeroLogin *{box-sizing:border-box}
      .lz-scene{position:relative;min-height:100vh;overflow:visible;background:#050b13}
      .lz-right:before{content:'';position:absolute;z-index:3;top:0;bottom:0;left:-40vw;width:40vw;pointer-events:none;background:linear-gradient(90deg,rgba(5,11,19,0) 0%,rgba(5,11,19,.12) 24%,rgba(5,11,19,.48) 58%,#050b13 100%)}
      .lz-game-slide{position:absolute;inset:0;opacity:0;transition:opacity 1.35s ease-in-out,transform 6.5s ease;background-size:cover;background-position:center;transform:scale(1.035)}
      .lz-game-slide.active{opacity:1;transform:scale(1)}
      .lz-game-slide:after{content:'';position:absolute;inset:0;background:linear-gradient(90deg,rgba(3,8,16,.88),rgba(3,8,16,.12)),linear-gradient(0deg,rgba(3,8,16,.72),transparent 55%)}
      .lz-copy{position:absolute;left:9%;top:12%;z-index:4;max-width:76%}
      .lz-kicker{font:10px monospace;letter-spacing:3px;color:#20e5f5}
      .lz-copy h2{font-size:clamp(32px,5vw,66px);line-height:1.02;margin:18px 0;font-weight:900;letter-spacing:-2px;text-shadow:0 4px 25px #000}
      .lz-copy p{color:#d0e1eb;font-size:12px;letter-spacing:2px;text-transform:uppercase}
      .lz-game-meta{position:absolute;left:9%;bottom:11%;z-index:4;color:#eaf8ff}
      .lz-game-name{font:800 clamp(20px,2.4vw,30px) Orbitron,Arial,sans-serif;letter-spacing:1px}
      .lz-game-tag{margin-top:8px;color:#a9c2d0;font:10px monospace;letter-spacing:2px;text-transform:uppercase}
      .lz-game-dots{display:flex;gap:8px;margin-top:18px}
      .lz-game-dot{width:7px;height:7px;border:1px solid #c7e8f2;border-radius:50%;background:transparent;padding:0;cursor:pointer}
      .lz-game-dot.active{background:#20e5f5;border-color:#20e5f5;box-shadow:0 0 10px #20e5f5}
      .lz-scene:before{content:'';position:absolute;inset:0;z-index:1;pointer-events:none;background:linear-gradient(rgba(32,229,245,.025) 1px,transparent 1px),linear-gradient(90deg,rgba(32,229,245,.025) 1px,transparent 1px);background-size:48px 48px}
      .lz-right{position:relative;z-index:2;display:grid;place-items:center;padding:35px 24px;background:#050b13;border:0}
      .lz-card{position:relative;z-index:4;width:min(420px,100%);padding:34px;background:#091522;border:1px solid #20e5f555;border-radius:10px;box-shadow:0 25px 90px #000b}
      .lz-brand{font:800 16px Orbitron,Arial,sans-serif;letter-spacing:2px}
      .lz-brand span{color:#20e5f5}
      .lz-sub{font:9px monospace;letter-spacing:2px;color:#7893a6;margin-top:7px}
      .lz-card h1{font:700 25px Orbitron,Arial,sans-serif;margin:32px 0 8px}
      .lz-card p{font-size:11px;color:#7893a6;line-height:1.7}
      .lz-card label{display:block;font:9px monospace;letter-spacing:1.4px;color:#a9c2d0;margin:18px 0 8px}
      .lz-card input{width:100%;padding:13px;background:#050d16;border:1px solid #234052;border-radius:4px;color:white;outline:none}
      .lz-card input:focus{border-color:#20e5f5;box-shadow:0 0 0 2px #20e5f51c}
      .lz-submit{width:100%;margin-top:22px;padding:14px;border:1px solid #20e5f5;border-radius:4px;background:linear-gradient(100deg,#087fa9,#0874c9);color:white;font-weight:700;letter-spacing:1px;cursor:pointer}
      .lz-error{color:#ff6685!important;min-height:17px}
      .lz-signup-link{margin-top:18px;text-align:center;font-size:11px;color:#7893a6}
      .lz-signup-link a{color:#20e5f5;text-decoration:none;font-weight:700;margin-left:5px}
      .lz-signup-link a:hover{text-decoration:underline}
      .lz-footer{margin-top:25px;padding-top:15px;border-top:1px solid #ffffff12;font:8px monospace;color:#496477;letter-spacing:1px;display:flex;justify-content:space-between}
      .lz-logout{margin-left:8px;padding:8px 11px;border:1px solid #20e5f555;background:#0c1c2b;color:#20e5f5;border-radius:4px;font-size:9px;cursor:pointer}
      @media(max-width:800px){#levelZeroLogin{grid-template-columns:1fr;overflow:auto}.lz-scene{min-height:42vh;overflow:hidden}.lz-right:before{display:none}.lz-scene{overflow:hidden}.lz-copy{top:8%;left:7%}.lz-copy h2{font-size:30px;margin:10px 0}.lz-copy p{font-size:9px}.lz-game-meta{left:7%;bottom:7%}.lz-game-name{font-size:18px}.lz-right{padding:22px 16px}.lz-card{padding:25px}.lz-footer{font-size:7px}}
    `;

    if (!$('#levelZeroLoginStyles')) {
      style.id = 'levelZeroLoginStyles';
      document.head.append(style);
    }

    const root = document.createElement('section');
    root.id = 'levelZeroLogin';

    root.innerHTML = `
      <div class="lz-scene">
        <div class="lz-game-slide active" style="background-image:url('https://cdn.akamai.steamstatic.com/steam/apps/271590/library_hero.jpg')"></div>
        <div class="lz-game-slide" style="background-image:url('https://cdn.akamai.steamstatic.com/steam/apps/1091500/library_hero.jpg')"></div>
        <div class="lz-game-slide" style="background-image:url('https://cdn.akamai.steamstatic.com/steam/apps/578080/library_hero.jpg')"></div>
        <div class="lz-game-slide" style="background-image:url('https://cdn.akamai.steamstatic.com/steam/apps/1245620/library_hero.jpg')"></div>
        <div class="lz-game-slide" style="background-image:url('https://www.rockstargames.com/VI/_next/static/media/Jason_Lucia_Lock_And_Load_landscape.0l9s5w7ih9p~3.jpg')"></div>

        <div class="lz-copy">
          <div class="lz-kicker">LEVEL ZER0 / SYSTEM ACCESS</div>
          <h2>ENTER THE<br>GAME ZONE.</h2>
          <p>YOUR NEXT SESSION STARTS HERE</p>
        </div>

        <div class="lz-game-meta">
          <div class="lz-game-name" id="lzGameName">GRAND THEFT AUTO V</div>
          <div class="lz-game-tag" id="lzGameTag">OPEN WORLD · ACTION</div>
          <div class="lz-game-dots">
            <button class="lz-game-dot active" type="button"></button>
            <button class="lz-game-dot" type="button"></button>
            <button class="lz-game-dot" type="button"></button>
            <button class="lz-game-dot" type="button"></button>
            <button class="lz-game-dot" type="button"></button>
          </div>
        </div>
      </div>

      <div class="lz-right">
        <div class="lz-card">
          <div class="lz-brand">LEVEL <span>ZER0</span></div>
          <div class="lz-sub">GAMING CAFE MANAGEMENT SYSTEM</div>
          <h1>Welcome back.</h1>
          <p>Sign in with your staff or administrator account to access the command center.</p>

          <form id="lzLoginForm">
            <label for="lzEmail">EMAIL ADDRESS</label>
            <input id="lzEmail" type="email" autocomplete="username" placeholder="name@example.com" required>

            <label for="lzPassword">PASSWORD</label>
            <input id="lzPassword" type="password" autocomplete="current-password" placeholder="Enter your password" required>

            <p id="lzLoginError" class="lz-error" role="alert"></p>
            <button class="lz-submit" id="lzLoginButton" type="submit">SIGN IN &nbsp; ↗</button>
          </form>

          <div class="lz-signup-link">
            Don't have an account? <a href="signup.html">CREATE ACCOUNT</a>
          </div>

          <div class="lz-footer">
            <span>SECURE STAFF ACCESS</span>
            <span>GCM / 01</span>
          </div>
        </div>
      </div>
    `;

    document.body.append(root);

    const gameSlides = [...root.querySelectorAll('.lz-game-slide')];
    const gameDots = [...root.querySelectorAll('.lz-game-dot')];

    const gameInfo = [
      ['GRAND THEFT AUTO V', 'OPEN WORLD · ACTION'],
      ['CYBERPUNK 2077', 'SCI-FI RPG · OPEN WORLD'],
      ['PUBG: BATTLEGROUNDS', 'TACTICAL · BATTLE ROYALE'],
      ['ELDEN RING', 'DARK FANTASY · ACTION RPG'],
      ['GRAND THEFT AUTO VI', 'OPEN WORLD · ACTION'],
    ];

    let activeGame = 0;

    function showGame(index) {
      activeGame = (index + gameSlides.length) % gameSlides.length;

      gameSlides.forEach((slide, i) =>
        slide.classList.toggle('active', i === activeGame)
      );

      gameDots.forEach((dot, i) =>
        dot.classList.toggle('active', i === activeGame)
      );

      root.querySelector('#lzGameName').textContent = gameInfo[activeGame][0];
      root.querySelector('#lzGameTag').textContent = gameInfo[activeGame][1];
    }

    gameDots.forEach((dot, i) =>
      dot.addEventListener('click', () => showGame(i))
    );

    if (loginCarouselTimer) clearInterval(loginCarouselTimer);
    loginCarouselTimer = setInterval(() => showGame(activeGame + 1), 6500);

    root.addEventListener('submit', async e => {
      if (e.target.id !== 'lzLoginForm') return;

      e.preventDefault();

      const btn = root.querySelector('#lzLoginButton');
      const err = root.querySelector('#lzLoginError');

      err.textContent = '';
      btn.disabled = true;
      btn.textContent = 'AUTHENTICATING...';

      try {
        const result = await API.post('/auth/login', {
          email: root.querySelector('#lzEmail').value.trim(),
          password: root.querySelector('#lzPassword').value
        });

        if (!result?.token || !result?.role) {
          throw new Error('Login response was incomplete.');
        }

        localStorage.setItem('levelZeroToken', result.token);
        localStorage.setItem('levelZeroUser', JSON.stringify(result));

        enterApp(result);

      } catch (ex) {
        err.textContent = ex.message || 'Unable to sign in.';
      } finally {
        btn.disabled = false;
        btn.innerHTML = 'SIGN IN &nbsp; ↗';
      }
    });
  }

  // Show login immediately.
  buildLoginScreen();

  const loginScreen = $('#levelZeroLogin');
  if (loginScreen) loginScreen.classList.remove('hidden');

  const application = $('#application');
  if (application) application.classList.add('hidden');

  const modules = {
    customers: {
      title: 'Customers',
      endpoint: '/customers',
      id: 'customerId',
      fields: [
        ['customerName', 'Customer name', 'text'],
        ['customerPhone', 'Phone', 'tel'],
        ['customerEmail', 'Email', 'email']
      ]
    },
    stations: {
      title: 'Gaming Stations',
      endpoint: '/stations',
      id: 'stationId',
      fields: [
        ['stationType', 'Station type', 'select', ['PC', 'PS5']],
        ['stationNumber', 'Station number', 'number'],
        ['stationStatus', 'Status', 'select', ['AVAILABLE', 'OCCUPIED', 'MAINTENANCE']],
        ['hourlyRate', 'Hourly rate', 'number']
      ]
    },
    pcs: {
      title: 'PC Systems',
      endpoint: '/pcs',
      id: 'pcId',
      fields: [
        ['stationId', 'Station ID', 'number'],
        ['processor', 'Processor', 'text'],
        ['gpu', 'Graphics card', 'text'],
        ['ram', 'RAM', 'text']
      ]
    },
    ps5: {
      title: 'PS5 Consoles',
      endpoint: '/ps5',
      id: 'ps5Id',
      fields: [
        ['stationId', 'Station ID', 'number'],
        ['consoleNumber', 'Console number', 'text']
      ]
    },
    sessions: {
      title: 'Sessions',
      endpoint: '/sessions',
      id: 'sessionId',
      fields: [
        ['customerId', 'Customer ID', 'number'],
        ['staffId', 'Staff ID', 'number'],
        ['stationId', 'Station ID', 'number']
      ]
    },
    payments: {
      title: 'Payments',
      endpoint: '/payments',
      id: 'paymentId',
      fields: [
        ['sessionId', 'Session ID', 'number'],
        ['amount', 'Amount', 'number'],
        ['paymentMethod', 'Payment method', 'select', ['CASH', 'CARD', 'ONLINE']]
      ]
    },
    staff: {
      title: 'Staff',
      endpoint: '/staff',
      id: 'staffId',
      fields: [
        ['staffName', 'Staff name', 'text'],
        ['staffEmail', 'Email', 'email'],
        ['staffPassword', 'Password', 'password'],
        ['staffRole', 'Role', 'select', ['STAFF', 'ADMIN']]
      ]
    },
    queue: {
      title: 'Waiting Queue',
      endpoint: '/queue',
      id: 'queueId',
      fields: [
        ['customerId', 'Customer ID', 'number'],
        ['stationType', 'Station type', 'select', ['PC', 'PS5']],
        ['queuePosition', 'Queue position', 'number'],
        ['queueStatus', 'Status', 'select', ['WAITING', 'ASSIGNED', 'CANCELLED']]
      ]
    }
  };

  const labels = {
    dashboard: 'Dashboard',
    customers: 'Customers',
    stations: 'Gaming Stations',
    pcs: 'PC Systems',
    ps5: 'PS5 Consoles',
    sessions: 'Sessions',
    bookings: 'Booking Requests',
    payments: 'Payments',
    staff: 'Staff Management',
    queue: 'Waiting Queue',
    reports: 'Reports'
  };

  function esc(value) {
    return String(value ?? '').replace(/[&<>"']/g, c => ({
      '&': '&amp;',
      '<': '&lt;',
      '>': '&gt;',
      '"': '&quot;',
      "'": '&#39;'
    })[c]);
  }

  function toast(message, error = false) {
    const region = $('#toastRegion');
    if (!region) return;

    const item = document.createElement('div');
    item.className = 'toast' + (error ? ' error' : '');
    item.textContent = message;
    region.append(item);

    setTimeout(() => item.remove(), 3500);
  }

  function setConnection(connected) {
    const label = $('#connectionLabel');
    if (label) label.textContent = connected ? 'CONNECTED' : 'DISCONNECTED';
  }

  function enterApp(user) {
    currentUser = user;

    if (loginCarouselTimer) {
      clearInterval(loginCarouselTimer);
      loginCarouselTimer = null;
    }

    const app = $('#application');
    if (app) {
      app.style.display = '';
      app.classList.remove('hidden');
    }

    const login = $('#levelZeroLogin');
    if (login) login.remove();

    $('#userName').textContent = user.name || user.email || 'User';
    $('#userRole').textContent = user.role || 'USER';
    $('#workspaceRole').textContent = user.role || 'WORKSPACE';
    $('#brandRole').textContent = 'GAMING CAFE / ' + (user.role || 'USER');

    $('#userAvatar').textContent =
      (user.name || user.email || 'U').charAt(0).toUpperCase();

    document.querySelectorAll('.admin-only').forEach(el => {
      el.style.display = String(user.role || '').trim().toUpperCase() === 'ADMIN' ? '' : 'none';
    });

    if (String(user.role || '').trim().toUpperCase() === 'CUSTOMER') {
      $('#mainNav').style.display = 'none';
    } else {
      $('#mainNav').style.display = '';
    }

    loadDashboard();
  }


  async function loadCustomerPortal() {
    currentPage = 'dashboard';
    $('#pageTitle').textContent = 'Player Portal';
    content.innerHTML = '<div class="loading-state">LOADING GAMING STATIONS...</div>';
    try {
      const [stations, pcs, ps5s, myBookings] = await Promise.all([
        API.get('/stations'), API.get('/pcs'), API.get('/ps5'), API.get('/bookings/my')
      ]);
      const pcRows = Array.isArray(pcs) ? pcs : [];
      const ps5Rows = Array.isArray(ps5s) ? ps5s : [];
      const stationRows = Array.isArray(stations) ? stations : [];
      const bookings = Array.isArray(myBookings) ? myBookings : [];
      const today = new Date();
      const localDate = new Date(today.getTime() - today.getTimezoneOffset() * 60000).toISOString().slice(0,10);
      content.innerHTML = `
        <style>
          .cp-wrap{display:grid;gap:22px}.cp-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(245px,1fr));gap:14px}
          .cp-card{background:#091522;border:1px solid #20e5f533;border-radius:9px;padding:18px;color:#eaf8ff}
          .cp-card h3{margin:0 0 8px;font-size:16px}.cp-muted{color:#8da7b8;font-size:12px;line-height:1.6}
          .cp-chip{display:inline-block;padding:5px 9px;border-radius:20px;background:#123143;color:#20e5f5;font-size:10px;font-weight:700;margin:5px 5px 8px 0}
          .cp-chip.busy{background:#38202a;color:#ff9eae}.cp-chip.maint{background:#3b3020;color:#ffd18b}
          .cp-form{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:12px;align-items:end;margin-top:14px}
          .cp-form label{display:block;color:#9db4c2;font-size:10px;letter-spacing:1px;margin-bottom:7px}.cp-form input,.cp-form select{width:100%;padding:11px;background:#050d16;border:1px solid #29475a;color:#fff;border-radius:5px}
          .cp-btn{padding:11px 15px;background:#087fa9;border:1px solid #20e5f5;border-radius:5px;color:#fff;font-weight:700;cursor:pointer}.cp-btn:disabled{opacity:.45;cursor:not-allowed}
          .cp-table{width:100%;border-collapse:collapse;font-size:12px}.cp-table th,.cp-table td{text-align:left;padding:11px;border-bottom:1px solid #ffffff12}.cp-table th{color:#8da7b8;font-size:10px}
          .cp-message{min-height:18px;color:#20e5f5;font-size:12px;margin-top:10px}.cp-error{color:#ff8299}.cp-section-head{display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap}
          @media(max-width:650px){.cp-table{min-width:650px}.cp-table-wrap{overflow:auto}}
        </style>
        <div class="cp-wrap">
          <div class="welcome-row"><div><div class="eyebrow">PLAYER PORTAL / LEVEL ZER0</div><h2>Welcome, ${esc(currentUser.name || 'Player')}</h2><p>Choose a gaming station and reserve your time.</p></div><button class="button ghost" id="cpRefresh">↻ Refresh</button></div>
          <section class="panel"><div class="cp-section-head"><div><h3>AVAILABLE GAMING STATIONS</h3><p class="cp-muted">Select a PC or PS5 station to check its schedule and book a slot.</p></div></div>
            <div class="cp-grid" id="cpStations">${stationRows.map(st => {
              const pc = pcRows.find(x => Number(x.stationId) === Number(st.stationId));
              const ps = ps5Rows.find(x => Number(x.stationId) === Number(st.stationId));
              const status = String(st.stationStatus || '').toUpperCase();
              const chip = status === 'MAINTENANCE' ? 'maint' : status === 'OCCUPIED' ? 'busy' : '';
              const details = pc ? `CPU: ${esc(pc.processor || 'N/A')} · RAM: ${esc(pc.ram || 'N/A')} · GPU: ${esc(pc.gpu || 'N/A')}` : ps ? `Console: ${esc(ps.consoleNumber || 'PS5')}` : 'Specifications not added';
              return `<article class="cp-card"><div class="cp-section-head"><h3>${esc(st.stationType)} #${esc(st.stationNumber)}</h3><span class="cp-chip ${chip}">${esc(status)}</span></div><p class="cp-muted">${details}</p><p><strong>PKR ${Number(st.hourlyRate || 0).toLocaleString()} / hour</strong></p><button class="cp-btn cp-select" data-station="${esc(st.stationId)}" ${status === 'MAINTENANCE' ? 'disabled' : ''}>SELECT STATION</button></article>`;
            }).join('') || '<p class="cp-muted">No gaming stations found.</p>'}</div>
          </section>
          <section class="panel"><h3>RESERVE YOUR SLOT</h3><p class="cp-muted">Bookings must be at least 30 minutes and no longer than 12 hours. Availability is checked again by the server when you confirm.</p>
            <form id="cpBookingForm" class="cp-form">
              <div><label for="cpStation">STATION</label><select id="cpStation" required><option value="">Select station</option>${stationRows.filter(x => String(x.stationStatus).toUpperCase() !== 'MAINTENANCE').map(st => `<option value="${esc(st.stationId)}">${esc(st.stationType)} #${esc(st.stationNumber)} — PKR ${Number(st.hourlyRate || 0)}/hr</option>`).join('')}</select></div>
              <div><label for="cpDate">DATE</label><input id="cpDate" type="date" min="${localDate}" value="${localDate}" required></div>
              <div><label for="cpStart">START TIME</label><input id="cpStart" type="time" step="1800" required></div>
              <div><label for="cpDuration">DURATION</label><select id="cpDuration"><option value="0.5">30 minutes</option><option value="1">1 hour</option><option value="1.5">1.5 hours</option><option value="2">2 hours</option><option value="3">3 hours</option><option value="4">4 hours</option><option value="5">5 hours</option><option value="6">6 hours</option><option value="8">8 hours</option><option value="10">10 hours</option><option value="12">12 hours</option></select></div>
              <div><label>ESTIMATED TOTAL</label><div id="cpPrice" class="cp-chip">PKR 0</div></div>
              <div><button class="cp-btn" type="submit">CONFIRM BOOKING</button></div>
            </form><div id="cpBookingMessage" class="cp-message" role="status"></div>
            <div id="cpDayBookings" class="cp-muted" style="margin-top:12px">Choose a station and date to view booked times.</div>
          </section>
          <section class="panel"><div class="cp-section-head"><h3>MY BOOKINGS</h3><span class="cp-chip">${bookings.length} RECORD(S)</span></div>
            <div class="cp-table-wrap"><table class="cp-table"><thead><tr><th>BOOKING</th><th>STATION</th><th>START</th><th>END</th><th>AMOUNT</th><th>STATUS</th><th>ACTION</th></tr></thead><tbody>${bookings.map(b => {
              const st = stationRows.find(x => Number(x.stationId) === Number(b.stationId));
              return `<tr><td>#${esc(b.bookingId)}</td><td>${st ? esc(st.stationType)+' #'+esc(st.stationNumber) : 'Station '+esc(b.stationId)}</td><td>${esc(String(b.startTime || '').replace('T',' '))}</td><td>${esc(String(b.endTime || '').replace('T',' '))}</td><td>PKR ${Number(b.totalAmount || 0).toLocaleString()}</td><td>${esc(b.bookingStatus)}</td><td>${['PENDING','CONFIRMED'].includes(String(b.bookingStatus).toUpperCase()) && new Date(b.startTime) > new Date() ? `<button class="cp-btn cp-cancel" data-booking="${esc(b.bookingId)}">CANCEL</button>` : '—'}</td></tr>`;
            }).join('') || '<tr><td colspan="7" class="cp-muted">You have no bookings yet.</td></tr>'}</tbody></table></div>
          </section>
        </div>`;

      const stationSelect = $('#cpStation');
      const dateInput = $('#cpDate');
      const startInput = $('#cpStart');
      const durationInput = $('#cpDuration');
      const price = $('#cpPrice');
      const message = $('#cpBookingMessage');
      const booked = $('#cpDayBookings');
      function selectedStation() { return stationRows.find(x => String(x.stationId) === stationSelect.value); }
      function updatePrice() { const st=selectedStation(); price.textContent = `PKR ${(Number(st?.hourlyRate || 0) * Number(durationInput.value || 0)).toLocaleString(undefined,{maximumFractionDigits:2})}`; }
      async function loadDayBookings() {
        if (!stationSelect.value || !dateInput.value) { booked.textContent='Choose a station and date to view booked times.'; return; }
        try {
          const rows = await API.get(`/bookings/availability?stationId=${encodeURIComponent(stationSelect.value)}&date=${encodeURIComponent(dateInput.value)}`);
          booked.innerHTML = rows.length ? `<strong>Already reserved:</strong> ${rows.map(b => `${esc(String(b.startTime).slice(11,16))}–${esc(String(b.endTime).slice(11,16))} (${esc(b.bookingStatus)})`).join(' · ')}` : 'No reservations for this station on this date.';
        } catch (ex) { booked.textContent = ex.message; }
      }
      stationSelect.addEventListener('change', () => { updatePrice(); loadDayBookings(); });
      dateInput.addEventListener('change', loadDayBookings);
      durationInput.addEventListener('change', updatePrice);
      content.querySelectorAll('.cp-select').forEach(btn => btn.addEventListener('click', () => { stationSelect.value=btn.dataset.station; updatePrice(); loadDayBookings(); document.querySelector('#cpBookingForm').scrollIntoView({behavior:'smooth'}); }));
      $('#cpRefresh').addEventListener('click', loadCustomerPortal);
      $('#cpBookingForm').addEventListener('submit', async e => {
        e.preventDefault(); message.classList.remove('cp-error'); message.textContent='Submitting booking...';
        const station=selectedStation();
        if (!station || !startInput.value) { message.textContent='Select a station and start time.'; message.classList.add('cp-error'); return; }
        const start = new Date(`${dateInput.value}T${startInput.value}:00`);
        const end = new Date(start.getTime() + Number(durationInput.value)*60*60*1000);
        const pad = n => String(n).padStart(2,'0');
        const localIso = d => `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:00`;
        try {
          const result = await API.post('/bookings', {stationId:Number(station.stationId), startTime:localIso(start), endTime:localIso(end)});
          message.textContent = `Booking #${result.bookingId} created. Total: PKR ${Number(result.totalAmount).toLocaleString()}. Status: ${result.bookingStatus}.`;
          await loadCustomerPortal();
        } catch (ex) { message.textContent=ex.message; message.classList.add('cp-error'); await loadDayBookings(); }
      });
      content.querySelectorAll('.cp-cancel').forEach(btn => btn.addEventListener('click', async () => {
        if (!confirm(`Cancel booking #${btn.dataset.booking}?`)) return;
        try { await API.patch(`/bookings/${btn.dataset.booking}/cancel`); toast('Booking cancelled.'); await loadCustomerPortal(); }
        catch(ex) { toast(ex.message,true); }
      }));
      updatePrice();
    } catch (ex) {
      content.innerHTML = `<div class="error-banner">Could not load player portal: ${esc(ex.message)}<br><button class="button primary" id="cpRetry">Try again</button></div>`;
      $('#cpRetry')?.addEventListener('click', loadCustomerPortal);
    }
  }

  function stat({ label, value }) {
    return `
      <div class="stat-card">
        <div class="stat-label">${esc(label)}</div>
        <div class="stat-value">${esc(value)}</div>
      </div>
    `;
  }

  async function loadDashboard() {
    currentPage = 'dashboard';
    $('#pageTitle').textContent = 'Dashboard';
    content.innerHTML = '<div class="loading-state">LOADING DASHBOARD...</div>';

    if (role() === 'CUSTOMER') {
      return loadCustomerPortal();
    }

    const requests = [
      ['Customers', '/customers'],
      ['Stations', '/stations'],
      ['PC Systems', '/pcs'],
      ['PS5 Consoles', '/ps5'],
      ['Sessions', '/sessions'],
      ['Payments', '/payments'],
      ['Waiting Queue', '/queue']
    ];

    if (role() === 'ADMIN') requests.push(['Staff', '/staff']);

    const results = await Promise.allSettled(
      requests.map(item => API.get(item[1]))
    );

    const count = result =>
      Array.isArray(result) ? result.length : 0;

    const visible = requests;

    content.innerHTML = `
      <div class="welcome-row">
        <div>
          <div class="eyebrow">CONTROL CENTER / OVERVIEW</div>
          <h2>Welcome to LEVEL ZER0</h2>
          <p>Manage your gaming cafe operations.</p>
        </div>
        <button class="button primary" data-action="refresh">↻ Refresh data</button>
      </div>

      ${role() === 'ADMIN' ? `
        <section class="panel" style="margin:16px 0;">
          <div class="panel-head">
            <h3>STAFF LOGIN ACTIVITY</h3>
            <span class="status">DATABASE TRIGGER</span>
          </div>
          <p class="report-note">Staff login notifications are read from the STAFF table. The Oracle trigger updates LAST_LOGIN after a successful login.</p>
          <div class="table-wrap">
            <table class="data-table">
              <thead><tr><th>Staff ID</th><th>Staff Name</th><th>Status</th><th>Last Login</th></tr></thead>
              <tbody>
                ${(Array.isArray(results[7]?.value) ? results[7].value : []).map(staff => `
                  <tr>
                    <td>${esc(staff.staffId ?? '—')}</td>
                    <td>${esc(staff.staffName ?? '—')}</td>
                    <td><span class="status ${String(staff.staffStatus || '').toUpperCase() === 'LOGGED_IN' ? 'active' : ''}">${esc(staff.staffStatus || '—')}</span></td>
                    <td>${esc(staff.lastLogin ? String(staff.lastLogin).replace('T', ' ') : 'No login recorded')}</td>
                  </tr>
                `).join('') || '<tr><td colspan="4">No staff records available.</td></tr>'}
              </tbody>
            </table>
          </div>
        </section>
      ` : ''}

      <div class="stats-grid">
        ${visible.map((item, i) =>
          stat({
            label: item[0],
            value: results[i].status === 'fulfilled'
              ? count(results[i].value)
              : '—'
          })
        ).join('')}
      </div>

      <div class="dashboard-grid">
        <section class="panel">
          <div class="panel-head">
            <h3>QUICK ACCESS</h3>
            <span>MANAGEMENT MODULES</span>
          </div>

          <div class="quick-grid">
            ${[
              ['customers', 'Customers', 'Manage player records', '○'],
              ['sessions', 'Sessions', 'Start or complete sessions', '▶'],
              ['stations', 'Stations', 'Check availability', '□'],
              ['payments', 'Payments', 'View and record payments', '×']
            ].map(item => `
              <button class="quick-action" data-page="${item[0]}">
                <em>${item[3]}</em>
                <b>${item[1]}</b>
                <small>${item[2]}</small>
              </button>
            `).join('')}
          </div>
        </section>

        <section class="panel">
          <div class="panel-head">
            <h3>SYSTEM STATUS</h3>
            <span>LIVE CONNECTION</span>
          </div>

          <div class="system-line">
            <span>Backend API</span>
            <b class="status">Connected</b>
          </div>

          <div class="system-line">
            <span>Signed in as</span>
            <b>${esc(role())}</b>
          </div>

          <div class="system-line">
            <span>Payment permissions</span>
            <b>${role() === 'ADMIN' ? 'Full access' : 'View + record only'}</b>
          </div>
        </section>
      </div>
    `;
  }

  async function loadModule(page) {
    const m = modules[page];
    currentPage = page;
    $('#pageTitle').textContent = labels[page];
    content.innerHTML = `<div class="loading-state">LOADING ${labels[page].toUpperCase()}...</div>`;

    try {
      const data = await API.get(m.endpoint);
      currentRows = Array.isArray(data) ? data : [];
      setConnection(true);
      renderTable(page, currentRows);
    } catch (e) {
      setConnection(false);
      content.innerHTML = `
        <div class="error-banner">Could not load ${labels[page]}: ${esc(e.message)}</div>
        <button class="button primary" data-action="refresh">Try again</button>
      `;
    }
  }

  function renderTable(page, rows) {
    const m = modules[page];
    const cols = [m.id, ...m.fields.map(f => f[0])].filter(k => k !== 'staffPassword');
    const isStaff = role() === 'STAFF';
    // Payments are view-only for both Admin and Staff.
    const canEdit = page !== 'payments' && (page !== 'staff' || role() === 'ADMIN');

    content.innerHTML = `
      <div class="welcome-row">
        <div>
          <div class="eyebrow">DATABASE / ${page.toUpperCase()}</div>
          <h2>${labels[page]}</h2>
          <p>Manage records connected to your Oracle database.</p>
        </div>

        ${page === 'payments' ? '' : `
          <button class="button primary" data-action="add">
            ＋ Add ${page === 'pcs' ? 'PC' : page === 'ps5' ? 'PS5' : page === 'queue' ? 'Queue entry' : page === 'stations' ? 'Station' : page === 'sessions' ? 'Session' : page === 'payments' ? 'Payment' : page === 'staff' ? 'Staff member' : 'Customer'}
          </button>
        `}
      </div>

      <div class="page-toolbar">
        <div class="search-box">
          <span>⌕</span>
          <input id="tableSearch" placeholder="Search records...">
        </div>
        <button class="button ghost" data-action="refresh">↻ Refresh</button>
      </div>

      <section class="panel">
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                ${cols.map(k => `<th>${esc(k.replace(/([A-Z])/g, ' $1').toUpperCase())}</th>`).join('')}
                <th>ACTIONS</th>
              </tr>
            </thead>
            <tbody id="tableBody">${rowsHtml(rows, cols, m, canEdit)}</tbody>
          </table>
        </div>
      </section>

      ${page === 'payments'
        ? '<p class="report-note">Payments are view-only. Payments will be generated automatically when a session is completed.</p>'
        : ''}
    `;

    $('#tableSearch').placeholder = `Search by ${m.id} (primary key)...`;
    $('#tableSearch').addEventListener('input', e => {
      const query = e.target.value.trim();
      // Every module searches ONLY its own primary key. Use exact equality
      // so a search for ID 3 returns only record 3, never a matching FK.
      const filteredRows = query === ''
        ? rows
        : rows.filter(r => String(r[m.id] ?? '').trim() === query);

      $('#tableBody').innerHTML = rowsHtml(filteredRows, cols, m, canEdit);
    });
  }

  function rowsHtml(rows, cols, m, canEdit) {
    if (!rows.length) {
      return `<tr><td colspan="${cols.length + 1}" class="empty-state">No records found.</td></tr>`;
    }

    return rows.map(r => `
      <tr>
        ${cols.map(k => `<td>${esc(r[k])}</td>`).join('')}
        <td>
          <div class="row-actions">
            ${canEdit
              ? `
                <button class="button small ghost" data-action="edit" data-id="${esc(r[m.id])}">Edit</button>
                <button class="button small danger" data-action="delete" data-id="${esc(r[m.id])}">Delete</button>
              `
              : '<span class="status">VIEW ONLY</span>'}

            ${m.id === 'sessionId' && String(r.sessionStatus).toUpperCase() === 'ACTIVE'
              ? `<button class="button small ghost" data-action="complete" data-id="${esc(r[m.id])}">Complete</button>`
              : ''}
          </div>
        </td>
      </tr>
    `).join('');
  }

  function openForm(page, row = null) {
    const m = modules[page];
    editingId = row ? row[m.id] : null;
    $('#dialogTitle').textContent = (row ? 'Edit ' : 'Add ') + labels[page];

    $('#formFields').innerHTML = m.fields.map(([key, label, type, opts]) => {
      if (key === 'staffPassword' && row) return '';

      const val = row?.[key] ?? '';

      const control = opts
        ? `
          <select name="${key}">
            <option value="">Select ${label}</option>
            ${opts.map(o => `
              <option value="${o}" ${String(val).toUpperCase() === o ? 'selected' : ''}>${o}</option>
            `).join('')}
          </select>
        `
        : `
          <input name="${key}" type="${type}" value="${esc(val)}"
            ${type === 'number' ? 'step="any"' : ''}
            ${key === 'staffPassword' ? '' : 'required'}
            placeholder="Enter ${label.toLowerCase()}">
        `;

      return `<label class="field"><span>${label}</span>${control}</label>`;
    }).join('');

    dialog.dataset.page = page;
    dialog.showModal();
  }

  function collectForm(page) {
    const obj = {};

    for (const [key, , type] of modules[page].fields) {
      const el = form.elements[key];
      if (!el) continue;

      const value = el.value.trim();
      if (value) obj[key] = type === 'number' ? Number(value) : value;
    }

    return obj;
  }

  async function saveForm(e) {
    e.preventDefault();

    const page = dialog.dataset.page;
    const m = modules[page];
    const body = collectForm(page);

    try {
      if (editingId != null) {
        await API.put(`${m.endpoint}/${editingId}`, body);
      } else {
        await API.post(m.endpoint, body);
      }

      dialog.close();
      toast('Record saved successfully.');
      await loadModule(page);

    } catch (ex) {
      toast(ex.message, true);
    }
  }

  async function action(a, id, eventStatus) {
    if (a === 'refresh') {
      if (currentPage === 'dashboard') return loadDashboard();
      if (currentPage === 'bookings') return loadBookings();
      return loadModule(currentPage);
    }

    if (a === 'add') return openForm(currentPage);

    if (a === 'booking-status') {
      const status = eventStatus;
      const label = status === 'CONFIRMED' ? 'confirm' : 'reject';
      if (!confirm(`Are you sure you want to ${label} booking #${id}?`)) return;
      try {
        await API.patch(`/bookings/${id}/status`, { status });
        toast(`Booking #${id} ${status.toLowerCase()}.`);
        await loadBookings();
      } catch (e) {
        toast(e.message, true);
      }
      return;
    }

    const m = modules[currentPage];
    const row = currentRows.find(r => String(r[m.id]) === String(id));

    if (a === 'edit') return openForm(currentPage, row);

    if (a === 'delete') {
      if (!confirm(`Delete record ${id}?`)) return;

      try {
        await API.delete(`${m.endpoint}/${id}`);
        toast('Record deleted.');
        loadModule(currentPage);
      } catch (e) {
        toast(e.message, true);
      }
    }

    if (a === 'complete') {
      try {
        await API.patch(`/sessions/${id}/complete`);
        toast('Session completed.');
        loadModule('sessions');
      } catch (e) {
        toast(e.message, true);
      }
    }
  }

  async function loadBookings() {
    currentPage = 'bookings';
    $('#pageTitle').textContent = 'Booking Requests';
    content.innerHTML = '<div class="loading-state">LOADING BOOKING REQUESTS...</div>';

    try {
      const rows = await API.get('/bookings/manage');
      currentRows = Array.isArray(rows) ? rows : [];
      setConnection(true);
      const isAdmin = role() === 'ADMIN';
      const pending = currentRows.filter(b => String(b.bookingStatus).toUpperCase() === 'PENDING').length;

      content.innerHTML = `
        <div class="welcome-row">
          <div>
            <div class="eyebrow">OPERATIONS / BOOKINGS</div>
            <h2>Booking Requests</h2>
            <p>${isAdmin ? 'Review all customer reservations and process pending requests.' : 'View the complete booking history. Confirm or reject bookings that are still pending.'}</p>
          </div>
          <button class="button ghost" data-action="refresh">↻ Refresh</button>
        </div>
        <div class="stats-grid">
          ${stat({label:'TOTAL SHOWN',value:currentRows.length,icon:'▤'})}
          ${stat({label:'PENDING REQUESTS',value:pending,icon:'◷'})}
          ${stat({label:'CONFIRMED',value:currentRows.filter(b=>String(b.bookingStatus).toUpperCase()==='CONFIRMED').length,icon:'✓'})}
        </div>
        <div class="page-toolbar">
          <div class="search-box"><span>⌕</span><input id="bookingSearch" placeholder="Search booking, customer or station..."></div>
        </div>
        <section class="panel">
          <div class="table-wrap">
            <table class="data-table">
              <thead><tr><th>BOOKING</th><th>CUSTOMER</th><th>STATION</th><th>START</th><th>END</th><th>AMOUNT</th><th>STATUS</th><th>ACTIONS</th></tr></thead>
              <tbody id="bookingTableBody">${bookingRowsHtml(currentRows)}</tbody>
            </table>
          </div>
        </section>
        <p class="report-note">All bookings remain in the history after processing. Only PENDING bookings show Confirm and Reject actions.</p>
      `;

      $('#bookingSearch').addEventListener('input', e => {
        const q = e.target.value.toLowerCase();
        const filtered = currentRows.filter(b => JSON.stringify(b).toLowerCase().includes(q));
        $('#bookingTableBody').innerHTML = bookingRowsHtml(filtered);
      });
    } catch (ex) {
      setConnection(false);
      content.innerHTML = `<div class="error-banner">Could not load booking requests: ${esc(ex.message)}</div><button class="button primary" data-action="refresh">Try again</button>`;
    }
  }

  function bookingRowsHtml(rows) {
    if (!rows.length) return '<tr><td colspan="8" class="empty-state">No booking requests found.</td></tr>';
    return rows.map(b => {
      const pending = String(b.bookingStatus).toUpperCase() === 'PENDING';
      const station = b.stationType ? `${b.stationType} #${b.stationNumber ?? ''}` : `Station ${b.stationId}`;
      const customer = b.customerName ? `${b.customerName} (#${b.customerId})` : `Customer #${b.customerId}`;
      return `<tr>
        <td>#${esc(b.bookingId)}</td>
        <td>${esc(customer)}</td>
        <td>${esc(station)}</td>
        <td>${esc(String(b.startTime || '').replace('T',' '))}</td>
        <td>${esc(String(b.endTime || '').replace('T',' '))}</td>
        <td>PKR ${Number(b.totalAmount || 0).toLocaleString()}</td>
        <td><span class="status-pill">${esc(String(b.bookingStatus).toUpperCase() === 'REJECTED' ? 'REJECTED' : b.bookingStatus)}</span></td>
        <td><div class="row-actions">${pending ? `<button class="button small primary" data-action="booking-status" data-status="CONFIRMED" data-id="${esc(b.bookingId)}">Confirm</button><button class="button small danger" data-action="booking-status" data-status="REJECTED" data-id="${esc(b.bookingId)}">Reject</button>` : '—'}</div></td>
      </tr>`;
    }).join('');
  }

  async function reports() {
    const list = [
      ['Customers', '/customers'],
      ['Stations', '/stations'],
      ['PCs', '/pcs'],
      ['PS5', '/ps5'],
      ['Sessions', '/sessions'],
      ['Payments', '/payments'],
      ['Staff', '/staff'],
      ['Queue', '/queue']
    ];

    const d = await Promise.allSettled(list.map(x => API.get(x[1])));

    content.innerHTML = `
      <div class="welcome-row">
        <div>
          <div class="eyebrow">ANALYTICS / OVERVIEW</div>
          <h2>Operational Summary</h2>
          <p>Live record counts from the API.</p>
        </div>
      </div>

      <div class="stats-grid">
        ${list.map((x, i) =>
          stat({
            label: x[0],
            value: d[i].status === 'fulfilled' && Array.isArray(d[i].value)
              ? d[i].value.length
              : 'N/A'
          })
        ).join('')}
      </div>

      <p class="report-note">Summary counts only. Detailed revenue analytics and booking reports need additional backend calculations.</p>
    `;
  }

  async function navigate(page) {
    if (role() === 'CUSTOMER') return loadDashboard();

    if (page === 'staff' && role() !== 'ADMIN') {
      toast('Admin permission required.', true);
      return;
    }

    if (page === 'reports' && role() !== 'ADMIN') {
      toast('Admin permission required.', true);
      return;
    }

    document.querySelectorAll('.nav-item').forEach(b =>
      b.classList.toggle('active', b.dataset.page === page)
    );

    $('#mainNav').classList.remove('open');
    currentPage = page;

    if (page === 'dashboard') return loadDashboard();

    if (page === 'bookings') return loadBookings();

    if (page === 'reports') {
      $('#pageTitle').textContent = 'Reports';
      return reports();
    }

    return loadModule(page);
  }

  $('#mainNav').addEventListener('click', e => {
    const b = e.target.closest('[data-page]');
    if (b) navigate(b.dataset.page);
  });

  content.addEventListener('click', e => {
    const p = e.target.closest('[data-page]');
    if (p) return navigate(p.dataset.page);

    const a = e.target.closest('[data-action]');
    if (a) action(a.dataset.action, a.dataset.id, a.dataset.status);
  });

  form.addEventListener('submit', saveForm);

  $('#closeDialog').onclick = () => dialog.close();
  $('#cancelDialog').onclick = () => dialog.close();
  $('#mobileMenu').onclick = () => $('#mainNav').classList.toggle('open');

  $('#settingsButton').onclick = () => {
    $('#apiBaseInput').value = window.LEVEL_ZERO_CONFIG.apiBaseUrl;
    $('#settingsDialog').showModal();
  };

  $('#closeSettings').onclick = () => $('#settingsDialog').close();

  $('#saveSettings').onclick = () => {
    const v = $('#apiBaseInput').value.trim().replace(/\/$/, '');

    if (!/^https?:\/\//.test(v)) {
      return toast('Enter a valid API URL.', true);
    }

    localStorage.setItem('levelZeroApiBaseUrl', v);
    window.LEVEL_ZERO_CONFIG.apiBaseUrl = v;
    $('#settingsDialog').close();
    toast('API URL saved.');
  };

  $('#testConnection').onclick = async () => {
    try {
      await API.get('/staff');
      toast('API connection successful.');
    } catch (e) {
      toast(e.message, true);
    }
  };

  setInterval(() => {
    const clock = $('#clock');
    if (clock) clock.textContent = new Date().toLocaleTimeString();
  }, 1000);

  const headerActions = $('.header-actions');

  if (headerActions && !$('#levelZeroLogout')) {
    const logoutButton = document.createElement('button');

    logoutButton.id = 'levelZeroLogout';
    logoutButton.className = 'lz-logout';
    logoutButton.textContent = 'LOG OUT';

    logoutButton.onclick = async () => {
      // Try to invalidate the backend session. Local logout still proceeds
      // if the endpoint is unavailable or the request fails.
      try {
        await API.post('/auth/logout', {});
      } catch (_) {}

      localStorage.removeItem('levelZeroToken');
      localStorage.removeItem('levelZeroUser');

      currentUser = null;
      currentPage = 'dashboard';
      editingId = null;
      currentRows = [];

      // Hide the application.
      const app = $('#application');
      if (app) {
        app.classList.add('hidden');
        app.style.display = 'none';
      }

      // enterApp() removes the login element, so recreate it on logout.
      const oldLogin = $('#levelZeroLogin');
      if (oldLogin) oldLogin.remove();

      buildLoginScreen();

      const login = $('#levelZeroLogin');
      if (login) {
        login.classList.remove('hidden');
        login.style.display = 'grid';
      }
    };

    headerActions.append(logoutButton);
  }

})();