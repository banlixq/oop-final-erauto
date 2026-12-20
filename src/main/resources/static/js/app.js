// common code for all pages: api, header, footer, car card, map with route
const PHONE = '+996 703 111 361';
const PHONE_LINK = '+996703111361';
const EMAIL = 'erhan2006tima@gmail.com';
const SOM = 87.45; // som for 1 dollar
const CENTER = [42.8746, 74.6122]; // Bishkek center

const $ = (id) => document.getElementById(id);

// fetch json from our spring boot api, error text comes from GlobalExceptionHandler
async function api(url, method = 'GET', body) {
  const headers = body ? { 'Content-Type': 'application/json' } : {};
  const token = sessionStorage.getItem('adminToken'); // set after admin login
  if (token) headers['X-Admin-Token'] = token;
  const userToken = localStorage.getItem('userToken'); // set after customer login
  if (userToken) headers['X-User-Token'] = userToken;
  const res = await fetch(url, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (res.status === 401 && window.onAdminLogout) window.onAdminLogout();
  if (!res.ok) throw new Error(tv(data.message || data.error) || 'Error ' + res.status);
  return data;
}

const money = (n) => '$' + Math.round(n).toLocaleString('ru-RU');
const som = (usd) => Math.round(usd * SOM).toLocaleString('ru-RU') + (LANG === 'en' ? ' som' : ' сом');
const km = (c) => (c.mileage ? c.mileage.toLocaleString('ru-RU') + ' ' + t('km') : t('card.new'));
const engine = (c) => c.engineVolume.toFixed(1) + ' ' + t('l');
const carName = (c) => `${c.brandName} ${c.model}`;
// same formula as CreditService: 30% first payment, 36 months, 16%
const monthly = (price) => { const p = price * 0.7, r = 0.16 / 12, n = 36; return p * r / (1 - Math.pow(1 + r, -n)); };
// car without photos yet: grey box with the ERAUTO logo instead of a broken picture
const noPhotoHtml = () => `<div class="no-photo"><b>ERAUTO<i>.</i></b><span>${t('car.noPhoto')}</span></div>`;
function noPhoto() { const d = document.createElement('div'); d.innerHTML = noPhotoHtml(); return d.firstChild; }
const statusTag = (s) => `<span class="tag ${s === 'В наличии' ? 'green' : s === 'Продана' ? 'grey' : s === 'Отклонено' ? 'red' : 'amber'}">${tv(s)}</span>`;
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (ch) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[ch]));

const ICON = {
  pin: '<svg viewBox="0 0 24 24"><path d="M12 22s7-6.2 7-12a7 7 0 1 0-14 0c0 5.8 7 12 7 12z"/><circle cx="12" cy="10" r="2.5"/></svg>',
  phone: '<svg viewBox="0 0 24 24"><path d="M5 4h4l2 5-2.5 1.5a11 11 0 0 0 5 5L15 13l5 2v4a2 2 0 0 1-2 2A16 16 0 0 1 3 6a2 2 0 0 1 2-2"/></svg>',
  heart: '<svg viewBox="0 0 24 24"><path d="M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z"/></svg>',
  road: '<svg viewBox="0 0 24 24"><path d="M6 20 9 4M18 20 15 4M12 6v2M12 11v2M12 16v2"/></svg>',
  fuel: '<svg viewBox="0 0 24 24"><path d="M4 20V5a1 1 0 0 1 1-1h8a1 1 0 0 1 1 1v15M3 20h12M14 9h2a2 2 0 0 1 2 2v5a1.5 1.5 0 0 0 3 0V8l-3-3M7 8h4"/></svg>',
  gear: '<svg viewBox="0 0 24 24"><path d="M6 4v16M12 4v16M18 4v8M6 12h12"/></svg>',
  calendar: '<svg viewBox="0 0 24 24"><rect x="4" y="5" width="16" height="15" rx="2"/><path d="M4 10h16M9 3v4M15 3v4"/></svg>',
  check: '<svg viewBox="0 0 24 24"><path d="m5 12 4 4 10-10"/></svg>',
  locate: '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="4"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3"/></svg>',
  left: '<svg viewBox="0 0 24 24"><path d="m15 5-7 7 7 7"/></svg>',
  right: '<svg viewBox="0 0 24 24"><path d="m9 5 7 7-7 7"/></svg>',
  engine: '<svg viewBox="0 0 24 24"><path d="M4 10h2V8h4V6h4v2h3l2 3v5h-2v2H8l-2-2H4z"/></svg>',
};

// the admin tab is shown only after adminerhan logs in
const isAdmin = () => !!sessionStorage.getItem('adminToken');

function header(active) {
  const l = (href, key, k) => `<a href="${href}" class="${active === k ? 'on' : ''}">${t(key)}</a>`;
  const lang = (k, txt) => `<button class="${LANG === k ? 'on' : ''}" onclick="setLang('${k}')">${txt}</button>`;
  return `<header class="top"><div class="wrap top-in">
    <a href="index.html" class="logo">ERAUTO<b>.</b></a>
    <nav>${l('index.html#catalog', 'nav.cat', 'cat')}${l('map.html', 'nav.map', 'map')}${l('index.html#credit', 'nav.credit', 'credit')}${l('sell.html', 'nav.sell', 'sell')}${isAdmin() ? l('admin.html', 'nav.adm', 'adm') : ''}</nav>
    <div class="langs">${lang('ru', 'RU')}${lang('en', 'EN')}${lang('ky', 'KG')}</div>
    <a href="tel:${PHONE_LINK}" class="phone">${ICON.phone}<span>${PHONE}</span></a>
    <a href="account.html" class="btn sm acc" id="accBtn">${t('acc.login')}</a>
  </div></header>`;
}

function footer(showrooms, brands) {
  return `<footer class="foot"><div class="wrap foot-in">
    <div><a href="index.html" class="logo">ERAUTO<b>.</b></a><p>${t('foot.about')}</p></div>
    <div><h4>${t('nav.map')}</h4>${showrooms.map((s) => `<a href="map.html?sr=${s.id}">${esc(s.name)}</a>`).join('')}</div>
    <div><h4>${t('brands.title')}</h4>${brands.map((b) => `<a href="index.html?brandId=${b.id}#catalog">${esc(b.name)}</a>`).join('')}</div>
    <div><h4>${t('foot.contacts')}</h4><a href="tel:${PHONE_LINK}">${PHONE}</a><a href="https://wa.me/${PHONE_LINK.slice(1)}" target="_blank">WhatsApp</a><a href="mailto:${EMAIL}">${EMAIL}</a><span>${t('foot.hours')}</span></div>
  </div><div class="wrap foot-bottom"><span>${t('foot.study')}</span><span>${t('foot.photos')}</span></div></footer>`;
}

function tabbar(active) {
  const l = (href, key, k) => `<a href="${href}" class="${active === k ? 'on' : ''}">${t(key)}</a>`;
  return `<nav class="tabbar">${l('index.html', 'nav.cat', 'cat')}${l('map.html', 'nav.mapShort', 'map')}${l('sell.html', 'nav.sell', 'sell')}${l('account.html', 'acc.short', 'acc')}${isAdmin() ? l('admin.html', 'nav.adm', 'adm') : ''}</nav>`;
}

// header + footer + tabbar for a page
async function layout(active) {
  $('h').innerHTML = header(active);
  if ($('t')) $('t').innerHTML = tabbar(active);
  applyI18n();
  loadMe();
  if ($('f')) {
    const [showrooms, brands] = await Promise.all([api('/api/showrooms'), api('/api/brands')]);
    $('f').innerHTML = footer(showrooms, brands);
  }
}

// ---------- customer account ----------
let ME = null; // logged in customer or null
let FAVS = new Set(); // ids of favorite cars

// name, unread notifications and favorites of the logged in customer
async function loadMe() {
  if (isAdmin() && $('accBtn')) { $('accBtn').textContent = 'Эрхан'; } // admin: profile page has "open admin" and "log out"
  if (!localStorage.getItem('userToken')) return null;
  try {
    ME = await api('/api/account/me');
    const [list, favs] = await Promise.all([api('/api/account/notifications'), api('/api/account/favorites')]);
    FAVS = new Set(favs.map((c) => c.id));
    document.querySelectorAll('[data-fav]').forEach((b) => b.classList.toggle('on', FAVS.has(+b.dataset.fav)));
    const unread = list.filter((n) => !n.seen).length;
    if ($('accBtn')) $('accBtn').innerHTML = `${esc(ME.name || ME.login)}${unread ? `<em class="bell">${unread}</em>` : ''}`;
  } catch (e) {
    localStorage.removeItem('userToken'); ME = null; // token is old, server was restarted
  }
  return ME;
}

// heart on a car: add to favorites or remove (saved in the database)
async function toggleFav(e, carId) {
  e.preventDefault(); e.stopPropagation();
  if (needLogin()) return;
  const on = FAVS.has(carId);
  await api('/api/account/favorites/' + carId, on ? 'DELETE' : 'POST');
  if (on) FAVS.delete(carId); else FAVS.add(carId);
  document.querySelectorAll(`[data-fav="${carId}"]`).forEach((b) => b.classList.toggle('on', !on));
  toast(t(on ? 'fav.removed' : 'fav.added'));
}

// requests need an account: go to the login page and come back after
function needLogin() {
  if (localStorage.getItem('userToken')) return false;
  location.href = 'account.html?back=' + encodeURIComponent(location.pathname.slice(1) + location.search);
  return true;
}

function carCard(c) {
  return `<a class="card" href="car.html?id=${c.id}">
    <div class="pic">${c.mainPhoto ? `<img src="${esc(c.mainPhoto)}" alt="${esc(carName(c))}" loading="lazy" onerror="this.replaceWith(noPhoto())">` : noPhotoHtml()}
      <span class="cond ${c.mileage ? 'used' : 'new'}">${c.mileage ? t('card.used') : t('card.new')}</span>
      ${c.status !== 'В наличии' ? statusTag(c.status) : ''}
      <button class="fav ${FAVS.has(c.id) ? 'on' : ''}" data-fav="${c.id}" onclick="toggleFav(event, ${c.id})" aria-label="favorite">${ICON.heart}</button></div>
    <div class="body">
      <h3>${esc(carName(c))}</h3>
      <div class="specs-row"><span>${ICON.calendar}${c.releaseYear}</span><span>${ICON.road}${km(c)}</span><span>${ICON.fuel}${tv(c.fuel)} ${engine(c)}</span></div>
      <div class="price-row"><div><b class="price">${money(c.price)}</b><span class="som">${som(c.price)}</span></div><span class="credit">${t('car.from')} ${money(monthly(c.price))}${t('card.month')}</span></div>
      <div class="where">${c.sellerId ? ICON.phone + t('car.private') + ' · ' + esc(c.sellerName || '') : ICON.pin + esc(c.showroomName)}</div>
    </div></a>`;
}

function toast(text) {
  let el = $('toast');
  if (!el) { el = document.createElement('div'); el.id = 'toast'; el.className = 'toast'; document.body.appendChild(el); }
  el.textContent = text; el.style.display = 'block';
  clearTimeout(el.timer); el.timer = setTimeout(() => { el.style.display = 'none'; }, 2500);
}

// ---------- map ----------
function tileLayers() {
  const osm = 'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
  const attr = '© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>';
  return {
    light: L.tileLayer(osm, { attribution: attr, maxZoom: 19 }),
    dark: L.tileLayer(osm, { attribution: attr, maxZoom: 19, className: 'dark-tiles' }),
    sat: L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}', { attribution: '© Esri', maxZoom: 19 }),
  };
}

const pinIcon = (on, text) => L.divIcon({ className: '', html: `<div class="pin ${on ? 'on' : ''}"><i>${text}</i></div>`, iconSize: [40, 40], iconAnchor: [20, 40], popupAnchor: [0, -38] });
const kmTo = ([a, b], [c, d]) => { const r = Math.PI / 180, x = (d - b) * r * Math.cos((a + c) / 2 * r), y = (c - a) * r; return 6371 * Math.hypot(x, y); };

// map with a route: start = my location or a point clicked on the map
// box has: div.map, .route-ctrl buttons, .route-info
function routeMap(box, opts) {
  box.innerHTML = `<div class="map ${opts.mapClass || 'big-map'}"></div>
    <div class="route-ctrl">
      <button class="btn sm ghost" data-r="my">${ICON.locate}${t('route.my')}</button>
      <button class="btn sm ghost" data-r="pick">${ICON.pin}${t('route.pick')}</button>
      <span class="route-hint">${t('route.hint')}</span>
    </div>
    <div class="layers"><button data-k="light" class="on">${t('map.light')}</button><button data-k="dark">${t('map.dark')}</button><button data-k="sat">${t('map.sat')}</button></div>
    <div class="route-info"></div>`;
  const el = box.querySelector('.map');
  const map = L.map(el, { zoomControl: false, scrollWheelZoom: opts.scroll !== false }).setView(CENTER, 13);
  map.attributionControl.setPrefix(false);  // no Leaflet link, only the map data credit
  L.control.zoom({ position: 'bottomright' }).addTo(map);
  const tiles = tileLayers();
  let cur = tiles.light.addTo(map);
  box.querySelectorAll('.layers button').forEach((b) => b.onclick = () => {
    map.removeLayer(cur); cur = tiles[b.dataset.k].addTo(map);
    box.querySelectorAll('.layers button').forEach((x) => x.classList.toggle('on', x === b));
  });

  const state = { map, start: null, target: null, startMarker: null, route: null, picking: false };
  const hint = box.querySelector('.route-hint');
  const info = box.querySelector('.route-info');

  function setStart(pos, label) {
    state.start = pos;
    if (state.startMarker) map.removeLayer(state.startMarker);
    state.startMarker = L.marker(pos, { draggable: true, icon: L.divIcon({ className: '', html: `<div class="${label === 'me' ? 'me' : 'start-pin'}"></div>`, iconSize: [22, 22], iconAnchor: [11, 11] }) })
      .addTo(map).bindTooltip(label === 'me' ? t('route.youHere') : t('route.start'));
    state.startMarker.on('dragend', () => { state.start = [state.startMarker.getLatLng().lat, state.startMarker.getLatLng().lng]; draw(); });
    if (opts.onStart) opts.onStart(pos);
    draw();
  }

  // road route from the free OSRM server, straight line if it does not answer
  async function draw() {
    if (!state.start || !state.target) return;
    const s = state.target, me = state.start;
    if (state.route) map.removeLayer(state.route);
    let pts = [me, [s.lat, s.lng]], dist = kmTo(me, pts[1]), min = dist / 30 * 60;
    try {
      const r = await fetch(`https://router.project-osrm.org/route/v1/driving/${me[1]},${me[0]};${s.lng},${s.lat}?overview=full&geometries=geojson`).then((x) => x.json());
      pts = r.routes[0].geometry.coordinates.map(([x, y]) => [y, x]);
      dist = r.routes[0].distance / 1000; min = r.routes[0].duration / 60;
    } catch (e) { /* straight line */ }
    state.route = L.layerGroup([L.polyline(pts, { color: '#fff', weight: 9, opacity: 0.9 }), L.polyline(pts, { color: '#e0322b', weight: 5 })]).addTo(map);
    map.fitBounds(L.latLngBounds(pts), { paddingTopLeft: [40, 70], paddingBottomRight: [40, 90] });
    info.style.display = 'flex';
    info.innerHTML = `<div><b>${dist.toFixed(1)} ${t('km')}</b> <span>· ~${Math.round(min)} ${t('route.min')}</span><br><span>${t('route.to')} ${esc(s.name)}</span></div>
      <a class="btn sm" target="_blank" href="https://www.google.com/maps/dir/?api=1&origin=${me[0]},${me[1]}&destination=${s.lat},${s.lng}&travelmode=driving">${t('route.open')}</a>`;
  }

  box.querySelector('[data-r="my"]').onclick = () => {
    stopPick();
    const fallback = () => { toast(t('route.noGeo')); setStart(CENTER, 'me'); };
    if (!navigator.geolocation) return fallback();
    navigator.geolocation.getCurrentPosition(
      (p) => { const pos = [p.coords.latitude, p.coords.longitude]; kmTo(pos, CENTER) < 60 ? setStart(pos, 'me') : fallback(); },
      fallback, { enableHighAccuracy: true, timeout: 8000 });
  };
  const pickBtn = box.querySelector('[data-r="pick"]');
  function stopPick() { state.picking = false; el.classList.remove('picking'); hint.style.display = 'none'; pickBtn.classList.remove('on'); }
  pickBtn.onclick = () => {
    state.picking = !state.picking;
    el.classList.toggle('picking', state.picking); pickBtn.classList.toggle('on', state.picking);
    hint.style.display = state.picking ? 'inline-block' : 'none';
  };
  map.on('click', (e) => { if (state.picking) { stopPick(); setStart([e.latlng.lat, e.latlng.lng], 'pick'); } });

  state.setTarget = (s) => { state.target = s; draw(); };
  state.setStart = setStart;
  return state;
}
