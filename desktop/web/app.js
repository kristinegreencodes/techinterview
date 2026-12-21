// HireReady for Linux — UI (same content as the Android app)
'use strict';

// ---------- storage (JSON file in the app, localStorage in a browser) ----------
const S = { data: {} };
async function initStore() {
  if (window.native) S.data = (await window.native.getStore()) || {};
  else { try { S.data = JSON.parse(localStorage.getItem('hireready') || '{}'); } catch { S.data = {}; } }
}
function put(key, value) {
  if (value === null || value === undefined) delete S.data[key]; else S.data[key] = value;
  if (window.native) window.native.set(key, value);
  else { try { localStorage.setItem('hireready', JSON.stringify(S.data)); } catch {} }
}
const list = (k) => S.data[k] || [];
const has = (k, id) => list(k).includes(id);
function toggle(k, id) { const l = list(k); const on = !l.includes(id); put(k, on ? [id, ...l] : l.filter((x) => x !== id)); return on; }
function addTo(k, id) { if (!has(k, id)) put(k, [id, ...list(k)]); }
const mapGet = (k, id, d = '') => (S.data[k] || {})[id] ?? d;
const mapSet = (k, id, v) => put(k, { ...(S.data[k] || {}), [id]: v });

const isWatched = (id) => has('watched', id);
const setWatched = (id) => addTo('watched', id);
const isSaved = (id) => has('saved', id);
const isDone = (cid) => has('done', cid);
const pos = (id) => mapGet('pos', id, 0);
const setPos = (id, s) => mapSet('pos', id, Math.floor(s));
function addHistory(id) { put('history', [id, ...list('history').filter((x) => x !== id)].slice(0, 80)); }

// practice progress
const today = () => { const d = new Date(); return Math.floor((d.getTime() - d.getTimezoneOffset() * 60000) / 86400000); };
const xp = () => S.data.xp || 0;
const addXp = (n) => put('xp', xp() + n);
const streak = () => (today() - (S.data.lastDay ?? -10) <= 1 ? S.data.streak || 0 : 0);
const practicedToday = () => S.data.lastDay === today();
function markPracticed() {
  const t = today(), last = S.data.lastDay ?? -10;
  const s = t - last === 0 ? S.data.streak || 0 : t - last === 1 ? (S.data.streak || 0) + 1 : 1;
  put('lastDay', t); put('streak', s); put('bestStreak', Math.max(s, S.data.bestStreak || 0));
}
const lessonDone = (id) => has('lessons', id);
const written = (k) => mapGet('written', k, '');
const setWritten = (k, v) => mapSet('written', k, v);
const practiced = (qid) => has('practicedQ', qid);

// ---------- text to speech ----------
let ttsNative = false;
function speak(text) {
  const t = String(text || '').replace(/<[^>]+>/g, ' ').replace(/&gt;/g, '>').replace(/&lt;/g, '<').replace(/&amp;/g, '&')
    .replace(/•/g, '').replace(/→/g, ', then ').replace(/\s+/g, ' ').trim();
  if (!t) return;
  stopSpeaking();
  if (window.speechSynthesis && speechSynthesis.getVoices().length) {
    const u = new SpeechSynthesisUtterance(t); u.lang = 'en-US'; u.rate = 1; speechSynthesis.speak(u);
  } else if (ttsNative) window.native.speak(t, 1);
  else toast('Read-aloud needs a voice: run  sudo apt install espeak-ng');
}
function stopSpeaking() {
  try { window.speechSynthesis && speechSynthesis.cancel(); } catch {}
  if (ttsNative) window.native.stopSpeaking();
}

// ---------- data ----------
let DB, LESSONS, QB, byVideo = new Map(), byCourse = new Map(), allLessons = [], unitOf = new Map();
async function loadData() {
  const get = async (f, d) => { try { return await (await fetch(f)).json(); } catch { return d; } };
  [DB, LESSONS, QB] = await Promise.all([get('courses.json', { generated: '', categories: [], courses: [] }),
    get('lessons.json', { units: [] }), get('questions.json', { categories: [], questions: [] })]);
  for (const c of DB.courses) {
    byCourse.set(c.id, c); c.videos = [];
    for (const t of c.topics) for (const v of t.videos) {
      v.courseId = c.id; v.topic = t.name; c.videos.push(v);
      if (!byVideo.has(v.id)) byVideo.set(v.id, v);
    }
  }
  for (const u of LESSONS.units) for (const l of u.lessons) { allLessons.push(l); unitOf.set(l.id, u); }
}
const lessonById = (id) => allLessons.find((l) => l.id === id);
const qById = (id) => QB.questions.find((q) => q.id === id);
function unlocked(l) { const u = unitOf.get(l.id); const i = u.lessons.indexOf(l); return i === 0 || lessonDone(u.lessons[i - 1].id); }
const nextLesson = () => allLessons.find((l) => !lessonDone(l.id) && unlocked(l));
const watchedIn = (c) => c.videos.filter((v) => isWatched(v.id)).length;

const TIPS = [
  ['Help desk interviews', ['helpdesk-qa', 'helpdesk-tech', 'helpdesk-scenarios', 'customer-service']],
  ['Tech interview tips', ['tech-interview-tips', 'remote-interviews', 'next-level-roles']],
  ['HR & STAR answers', ['star-method', 'hr-questions', 'closing-interview']],
  ['Mock interviews', ['mock-interviews']],
  ['Cyber interviews', ['cyber-interview', 'cyber-internship']],
];
function tipVideos(group) {
  const ids = (group ? TIPS.filter((g) => g[0] === group) : TIPS).flatMap((g) => g[1]);
  const seen = new Set();
  return ids.map((id) => byCourse.get(id)).filter(Boolean).flatMap((c) => c.videos).filter((v) => !seen.has(v.id) && seen.add(v.id));
}

// ---------- helpers ----------
const $ = (s) => document.querySelector(s);
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const nl = (s) => esc(s).replace(/\n/g, '<br>');
function dur(s) {
  if (!s) return '';
  const h = Math.floor(s / 3600), m = Math.floor((s % 3600) / 60), x = s % 60;
  return h ? `${h}:${String(m).padStart(2, '0')}:${String(x).padStart(2, '0')}` : `${m}:${String(x).padStart(2, '0')}`;
}
function views(v) { if (v >= 1e6) return (v / 1e6).toFixed(1) + 'M views'; if (v >= 1e3) return Math.round(v / 1e3) + 'K views'; return v ? v + ' views' : ''; }
const hours = (sec) => (sec >= 3600 ? Math.round(sec / 3600) + ' hrs' : Math.round(sec / 60) + ' min');
const ytSearch = (q) => 'https://www.youtube.com/results?search_query=' + encodeURIComponent(q);
function openExt(url) { if (window.native) window.native.openExternal(url); else window.open(url, '_blank'); }
const pct = (a, b) => (b ? Math.round((a * 100) / b) : 0);
const shuffle = (a) => { a = [...a]; for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
const clock = (s) => `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`;
function toast(msg) {
  const t = document.createElement('div'); t.textContent = msg;
  t.style.cssText = 'position:fixed;left:50%;top:20px;transform:translateX(-50%);background:#1A2133;border:1px solid #5AA9FF;color:#EEF2FB;padding:10px 18px;border-radius:12px;z-index:99;font-weight:600';
  document.body.appendChild(t); setTimeout(() => t.remove(), 2600);
}
const action = (ic, title, desc, attr) => `<div class="action" ${attr}><div class="ic">${ic}</div><div><b>${esc(title)}</b><small>${esc(desc)}</small></div></div>`;

function videoCard(v, showCourse) {
  const meta = [v.channel, views(v.views), showCourse ? byCourse.get(v.courseId).name : ''].filter(Boolean).join(' · ');
  return `<div class="video" data-v="${v.id}">
    <div class="th"><img loading="lazy" src="https://i.ytimg.com/vi/${v.id}/mqdefault.jpg" alt="">
      ${v.duration ? `<span class="d">${dur(v.duration)}</span>` : ''}
      ${isWatched(v.id) ? '<span class="w">✔ WATCHED</span>' : ''}
      <button class="sv ${isSaved(v.id) ? 'on' : ''}" data-save="${v.id}" title="Save for later">🔖</button></div>
    <div><div class="vt">${esc(v.title)}</div><div class="vm">${esc(meta)}</div></div></div>`;
}
function courseCard(c) {
  const w = watchedIn(c), n = c.videos.length;
  return `<div class="course" data-c="${c.id}">
    <div class="t">${esc(c.name)} ${isDone(c.id) ? '<span>✔ DONE</span>' : ''}</div>
    ${c.cert ? `<div class="chip amber" style="margin-top:6px">🎯 ${esc(c.cert)}</div>` : ''}
    <div class="m">${n} videos · ${hours(c.videos.reduce((a, v) => a + (v.duration || 0), 0))} · ${w} watched</div>
    <div class="bar"><i style="width:${pct(w, n)}%"></i></div></div>`;
}
function qRow(q) {
  const meta = q.cat + (q.star ? ' · ⭐ STAR' : '') + (written('q_' + q.id).trim() ? ' · ✎ your answer saved' : '');
  return `<div class="qrow" data-q="${q.id}"><div class="qt">${esc(q.q)}<small>${esc(meta)}</small></div>${practiced(q.id) ? '<span class="ok">✓</span>' : ''}</div>`;
}

// ---------- sidebar ----------
function renderSide(route) {
  const total = allLessons.length, done = list('lessons').length;
  $('#sideStats').innerHTML = `<b>${practicedToday() ? '🔥' : '🕯️'} ${streak()}-day streak · ⚡ ${xp()} XP</b>
    <span class="muted">${done}/${total} lessons · ${list('practicedQ').length} questions practiced</span>
    <div class="bar"><i style="width:${pct(done, total)}%"></i></div>`;
  document.querySelectorAll('nav a').forEach((a) => a.classList.toggle('on', a.dataset.nav === route.nav));
}

// ================================================================= PRACTICE (lesson path)
function viewPractice() {
  const total = allLessons.length, done = list('lessons').length, next = nextLesson();
  let h = `<div class="wrap"><div class="hero"><div class="big">${practicedToday() ? '🔥' : '🕯️'} ${streak()}-day streak · ⚡ ${xp()} XP</div>
    <div class="muted">${done} / ${total} lessons done · ${list('practicedQ').length} interview questions practiced${practicedToday() ? '' : ' · Do one lesson today to keep your streak!'}</div>
    <div class="bar"><i style="width:${pct(done, total)}%"></i></div></div><div class="actions">`;
  if (next) h += action('▶', done ? 'Continue: ' + next.title : 'Start learning', unitOf.get(next.id).title, `data-lesson="${next.id}"`);
  h += action('🎤', 'Mock interview', 'Timed practice — the interviewer reads questions aloud', 'data-go="#/mock"');
  h += action('🎧', 'Listen to interview tips', 'Play all tip videos like a podcast', 'data-go="#/listen"');
  h += '</div>';
  for (const u of LESSONS.units) {
    const d = u.lessons.filter((l) => lessonDone(l.id)).length;
    h += `<div class="unit"><div class="ic">${u.icon}</div><div class="ut"><b>${esc(u.title)}</b><span class="muted">${esc(u.subtitle)}</span>
      <div class="bar"><i style="width:${pct(d, u.lessons.length)}%"></i></div></div><div class="cnt">${d === u.lessons.length ? '✓ Done' : d + '/' + u.lessons.length}</div></div>`;
    u.lessons.forEach((l, i) => {
      const dn = lessonDone(l.id), op = unlocked(l), nx = !dn && op;
      const qs = l.steps.filter((s) => s.type !== 'learn').length;
      const off = [18, 60, 102, 60][i % 4];
      h += `<div class="lesson ${dn ? 'done' : nx ? 'next' : 'locked'}" data-lesson="${l.id}" style="padding-left:${off}px">
        <div class="node">${dn ? '✓' : nx ? '▶' : '🔒'}</div><div><b>${esc(l.title)}</b>
        <small>${dn ? 'Completed · click to replay' : nx ? `${l.steps.length} cards · ${qs} exercises · START` : 'Finish the lesson above to unlock'}</small></div></div>`;
    });
  }
  return h + '<p class="note">Every lesson: learn → quiz → explanation. Missed questions come back at the end so you master them.</p></div>';
}

// ---------- lesson player ----------
let L = null; // current lesson state
function startLesson(id) {
  const l = lessonById(id); if (!l) return;
  if (!unlocked(l)) { toast('Finish the lesson above first 🔒'); return; }
  L = { l, queue: l.steps.map((_, i) => i), pos: 0, retried: new Set(), seen: new Set(), graded: 0, right: 0, checking: false, sel: -1, placed: [], pool: [], fb: null, finished: false };
  location.hash = '#/lesson/' + id;
}
function lessonStep() { return L.l.steps[L.queue[L.pos]]; }
function viewLesson(id) {
  if (!L || L.l.id !== id) { const l = lessonById(id); if (!l || !unlocked(l)) return viewPractice(); L = null; startLesson(id); }
  return '<div class="lp" id="lp"></div>';
}
function drawLesson() {
  const box = $('#lp'); if (!box || !L) return;
  const p = L.finished ? 100 : Math.round((L.pos * 100) / L.queue.length);
  let h = `<div class="lp-top"><button class="x" data-lquit title="Leave lesson">✕</button><div class="lp-prog"><i style="width:${p}%"></i></div>
    <button class="spk" data-lspeak title="Read aloud">🔊</button></div>`;
  if (L.finished) { box.innerHTML = h + L.doneHtml; return; }
  const s = lessonStep(), idx = L.queue[L.pos];
  const again = L.retried.has(idx) && L.pos >= L.l.steps.length;
  let btn = '', btnCls = 'solid', btnOn = true;
  if (s.type === 'learn') {
    h += `<div class="kicker">Learn</div><h3>${esc(s.title)}</h3><div class="body">${s.body}</div>`;
    btn = 'Continue';
  } else if (s.type === 'mcq') {
    h += `<div class="kicker">${again ? 'Try again' : 'Choose the best answer'}</div><h3>${esc(s.q)}</h3>`;
    s.options.forEach((o, i) => {
      let c = '';
      if (L.checking) { if (i === s.answer) c = 'right'; else if (i === L.sel) c = 'wrong'; } else if (i === L.sel) c = 'sel';
      h += `<button class="opt ${c}" data-opt="${i}">${esc(o)}</button>`;
    });
    btn = 'Check'; btnOn = L.sel >= 0;
  } else if (s.type === 'order') {
    h += `<div class="kicker">${again ? 'Try again' : 'Click the pieces in order'}</div><h3>${esc(s.q)}</h3>
      <div class="muted" style="font-size:13px;font-weight:600">Your order</div>
      <div class="orderbox ${L.checking ? (L.lastRight ? 'right' : 'wrong') : ''}">${L.placed.length ? '' : '<div class="muted" style="padding:10px">Click a piece below to place it here.</div>'}
      ${L.placed.map((t, i) => `<button class="placed" data-unplace="${i}">${i + 1}.&nbsp; ${esc(t)}</button>`).join('')}</div>`;
    if (L.pool.length) h += `<div class="muted" style="font-size:13px;font-weight:600;margin-top:16px">Pieces</div>` + L.pool.map((t, i) => `<button class="piece" data-place="${i}">${esc(t)}</button>`).join('');
    btn = 'Check'; btnOn = L.pool.length === 0;
  } else {
    h += `<div class="kicker">Your turn — write your answer</div><h3>${esc(s.q)}</h3>`;
    if (s.hints && s.hints.length) h += `<div class="muted" style="font-weight:600">Use these prompts:</div>` + s.hints.map((x) => `<div>•&nbsp; ${esc(x)}</div>`).join('');
    h += `<textarea id="lwrite" style="margin-top:12px" placeholder="Type your answer here… (it's saved for later)" ${L.checking ? 'disabled' : ''}>${esc(written(L.l.id + '_' + idx))}</textarea>
      <div class="muted" style="font-size:13px">Tip: say it out loud too — interviews are spoken, not written.</div>`;
    btn = 'Compare with example';
  }
  if (L.fb) {
    h += `<div class="fb ${L.fb.kind}"><b>${esc(L.fb.title)}</b>${nl(L.fb.body)}</div>`;
    btn = 'Continue'; btnOn = true; btnCls = L.fb.kind === 'good' ? 'go' : L.fb.kind === 'bad' ? 'no' : 'solid';
  }
  h += `<div class="lp-act"><button class="btn ${btnCls}" data-lnext ${btnOn ? '' : 'disabled'}>${btn}</button></div>`;
  box.innerHTML = h;
  const ta = $('#lwrite'); if (ta) ta.addEventListener('input', () => setWritten(L.l.id + '_' + idx, ta.value));
  if (L.fb) { const f = box.querySelector('.fb'); f && f.scrollIntoView({ behavior: 'smooth', block: 'nearest' }); }
}
const PRAISE = ['Correct! 🎉', 'Nice work! ✨', 'Exactly right!', 'You got it! 💪', 'Great answer!'];
function grade(right) {
  const idx = L.queue[L.pos];
  if (!L.seen.has(idx)) { L.seen.add(idx); L.graded++; if (right) L.right++; }
  if (!right && !L.retried.has(idx)) { L.retried.add(idx); L.queue.push(idx); }
}
function lessonNext() {
  stopSpeaking();
  if (L.finished) { L = null; location.hash = '#/'; return; }
  const s = lessonStep();
  if (L.checking || s.type === 'learn') { advance(); return; }
  L.checking = true;
  if (s.type === 'mcq') {
    const r = L.sel === s.answer; grade(r);
    L.fb = { kind: r ? 'good' : 'bad', title: r ? PRAISE[Math.floor(Math.random() * PRAISE.length)] : 'Not quite', body: s.explain };
  } else if (s.type === 'order') {
    const r = L.placed.join('\u0000') === s.items.join('\u0000'); grade(r); L.lastRight = r;
    L.fb = { kind: r ? 'good' : 'bad', title: r ? PRAISE[Math.floor(Math.random() * PRAISE.length)] : "Not quite — here's the right order",
      body: r ? s.explain : 'Correct order:\n' + s.items.map((t, i) => `${i + 1}. ${t}`).join('\n') + '\n\n' + s.explain };
  } else {
    L.fb = { kind: 'info', title: 'Compare with this example', body: s.model + '\n\nMake it yours: use your own real story, numbers and words. Your answer is saved.' };
  }
  drawLesson();
}
function advance() {
  L.pos++; L.checking = false; L.sel = -1; L.fb = null; L.placed = []; L.pool = [];
  if (L.pos >= L.queue.length) return finishLesson();
  const s = lessonStep();
  if (s.type === 'order') { let p = shuffle(s.items); if (p.join() === s.items.join() && p.length > 1) p = p.reverse(); L.pool = p; }
  drawLesson(); $('#main').scrollTop = 0;
}
function finishLesson() {
  const was = lessonDone(L.l.id);
  const gained = (was ? 5 : 10) + L.right * 5;
  addTo('lessons', L.l.id); addXp(gained); markPracticed();
  const acc = L.graded ? Math.round((L.right * 100) / L.graded) : 100;
  const msg = acc === 100 ? "Perfect score! You're getting interview-ready." : acc >= 70 ? 'Great job — review the ones you missed before your interview.' : 'Good effort. Replay this lesson tomorrow to lock it in.';
  L.finished = true;
  L.doneHtml = `<div class="done-screen"><div class="emo">🎉</div><h1>Lesson complete!</h1><div class="muted">${esc(L.l.title)}</div>
    <div class="statrow"><div class="stat" style="border-color:var(--amber)"><b style="color:var(--amber)">+${gained}</b>XP</div>
    <div class="stat" style="border-color:var(--good)"><b style="color:var(--good)">${acc}%</b>accuracy</div>
    <div class="stat" style="border-color:var(--accent)"><b style="color:var(--accent)">🔥 ${streak()}</b>day streak</div></div>
    <p>${msg}</p><div class="lp-act" style="justify-content:center"><button class="btn go" data-lnext>Continue</button></div></div>`;
  L.speakText = 'Lesson complete. ' + msg;
  drawLesson(); renderSide(parseRoute());
}
function lessonSpeakText() {
  if (L.finished) return L.speakText;
  if (L.fb) return L.fb.title + '. ' + L.fb.body;
  const s = lessonStep();
  if (s.type === 'learn') return s.title + '. ' + s.body;
  if (s.type === 'mcq') return s.q + '. ' + s.options.map((o, i) => `Option ${i + 1}: ${o}`).join('. ');
  return s.q;
}

// ================================================================= ANSWERS
let answersCat = '';
function viewAnswers() {
  let h = `<div class="wrap"><h1>💬 Interview answers</h1><p class="muted">Click a question to see why they ask it, how to answer, and an example. Write your own version — it's saved on your computer.</p>`;
  h += action('🎤', 'Start a mock interview', 'Answer out loud with a timer, then check yourself', 'data-go="#/mock"');
  h += '<div class="opts">' + ['', ...QB.categories].map((c) => {
    const n = QB.questions.filter((q) => !c || q.cat === c).length;
    return `<button class="btn ${answersCat === c ? 'on' : ''}" data-acat="${esc(c)}">${esc(c || 'All questions')} (${n})</button>`;
  }).join('') + '</div>';
  let last = '';
  for (const q of QB.questions.filter((x) => !answersCat || x.cat === answersCat)) {
    if (q.cat !== last) { h += `<h2>${esc(q.cat)}</h2>`; last = q.cat; }
    h += qRow(q);
  }
  return h + '</div>';
}
function viewQuestion(id) {
  const q = qById(id); if (!q) return '<div class="empty">Question not found.</div>';
  const sec = (t, body, listen = true) => `<div class="sec"><div class="sh"><span>${t}</span>${listen ? `<button data-say="${esc(body)}">🔊 Listen</button>` : ''}</div><div class="card">${nl(body)}</div></div>`;
  const same = QB.questions.filter((x) => x.cat === q.cat), nx = same[same.indexOf(q) + 1] || QB.questions[QB.questions.indexOf(q) + 1];
  return `<div class="wrap qa"><a class="btn" href="#/answers">← All questions</a>
    <div style="margin-top:14px"><span class="chip">${esc(q.cat)}</span>${q.star ? '<span class="chip amber">⭐ Use STAR</span>' : ''}</div>
    <div class="quote">“${esc(q.q)}” <button class="btn" data-say="${esc(q.q)}">🔊</button></div>
    ${sec('Why they ask', q.why, false)}${sec('How to answer', q.how)}
    <div class="sec"><div class="sh"><span>My answer</span><button id="hearMine">🔊 Hear my answer</button></div>
    <textarea id="mine" placeholder="Write your own version first, then compare with the example…">${esc(written('q_' + q.id))}</textarea></div>
    <div id="ex"><button class="btn" id="showEx" style="margin-top:14px">Show example answer</button></div>
    <div class="lp-act" style="justify-content:flex-start;gap:8px">
      <button class="btn solid" data-practiced="${q.id}">${practiced(q.id) ? '✓ Practiced' : 'I practiced this out loud ✓'}</button>
      ${nx ? `<button class="btn" data-q="${nx.id}">Next question →</button>` : ''}</div></div>`;
}
function wireQuestion(id) {
  const q = qById(id); if (!q) return;
  const ta = $('#mine'); ta.addEventListener('input', () => setWritten('q_' + q.id, ta.value));
  $('#hearMine').onclick = () => speak(ta.value);
  $('#showEx').onclick = () => {
    $('#ex').innerHTML = `<div class="sec"><div class="sh"><span>Example answer</span><button data-say="${esc(q.model)}">🔊 Listen</button></div><div class="card">${nl(q.model)}</div></div>
      <p class="muted" style="font-size:13px">Personalize it: swap in your own real stories, numbers and words. Practice until it sounds natural, not memorized.</p>`;
  };
}

// ================================================================= MOCK INTERVIEW
const MODES = [
  ['Help desk interview', ['HR & General', 'Behavioral (STAR)', 'Help Desk Technical', 'Help Desk Scenarios']],
  ['HR & behavioral only', ['HR & General', 'Behavioral (STAR)']],
  ['Technical & scenarios', ['Help Desk Technical', 'Help Desk Scenarios']],
  ['Cybersecurity / SOC', ['Cybersecurity', 'Behavioral (STAR)', 'HR & General']],
  ['Cyber internship', ['Internship', 'Cybersecurity', 'HR & General']],
  ['Everything (random)', []],
];
let M = { phase: 'setup', mode: 0, count: 6, aloud: true };
let mockTick = null;
function viewMock() { return '<div class="wrap lp" id="mock"></div>'; }
function drawMock() {
  const box = $('#mock'); if (!box) return;
  clearInterval(mockTick); mockTick = null;
  if (M.phase === 'setup') {
    box.innerHTML = `<div style="font-size:48px">🎤</div><h1>Practice like it's the real thing</h1>
      <p class="muted">The interviewer asks a question. Answer OUT LOUD (aim for 1–2 minutes), then click Done to see tips and an example answer, and check yourself.</p>
      <h2>Interview type</h2>${MODES.map((m, i) => `<button class="opt ${M.mode === i ? 'sel' : ''}" data-mmode="${i}">${m[0]}</button>`).join('')}
      <h2>How many questions</h2><div class="opts">${[3, 6, 10].map((n) => `<button class="btn ${M.count === n ? 'on' : ''}" data-mcount="${n}">${n}</button>`).join('')}</div>
      <label class="check" style="margin-top:12px"><input type="checkbox" id="maloud" ${M.aloud ? 'checked' : ''}> Interviewer reads each question aloud</label>
      ${S.data.mockCount ? `<p class="muted">Mock interviews done: ${S.data.mockCount} · best score ${S.data.mockBest || 0}%</p>` : ''}
      <div class="lp-act"><button class="btn solid" data-mstart>Start interview ▶</button></div>`;
    $('#maloud').onchange = (e) => { M.aloud = e.target.checked; };
  } else if (M.phase === 'ask') {
    const q = M.set[M.idx];
    box.innerHTML = `<div class="muted">Question ${M.idx + 1} of ${M.set.length}</div><span class="chip">${esc(q.cat)}</span>
      <p class="muted" style="margin-top:18px">Interviewer: <button class="btn" data-say="${esc(q.q)}">🔊 Hear again</button></p>
      <div class="quote" style="font-size:28px;font-weight:700">“${esc(q.q)}”</div>
      ${q.star ? '<p style="color:var(--amber)">⭐ Behavioral — use STAR: Situation, Task, Action, Result</p>' : ''}
      <p class="muted" style="text-align:center;margin-top:36px">Answer out loud now</p>
      <div class="timer" id="mtimer">0:00</div><p class="muted" style="text-align:center">Aim for 1–2 minutes</p>
      <p class="muted">Tip: take a breath before you start. A 2-second pause looks confident, not slow.</p>
      <div class="lp-act"><button class="btn solid" data-mdone>I'm done answering</button></div>`;
    const tick = () => {
      const s = Math.floor((Date.now() - M.started) / 1000), t = $('#mtimer'); if (!t) return;
      t.textContent = clock(s); t.style.color = s < 30 ? 'var(--muted)' : s <= 120 ? 'var(--good)' : 'var(--amber)';
    };
    tick(); mockTick = setInterval(tick, 500);
  } else if (M.phase === 'review') {
    const q = M.set[M.idx], sp = M.spoke;
    const tm = sp < 20 ? `⏱ ${clock(sp)} — that was quick. Could you add a specific example?` : sp <= 120 ? `⏱ ${clock(sp)} — great length!` : `⏱ ${clock(sp)} — a bit long. Try to land it in under 2 minutes.`;
    const items = q.star ? ['Set up the Situation and Task briefly', 'Spend most of the time on what YOU did (Action)', 'End with a clear Result (numbers if possible)', 'Keep it around 1–2 minutes']
      : ['Answer the actual question directly', 'Give a specific example or proof', 'Connect it back to this job', 'Sound calm and confident (no rambling)'];
    box.innerHTML = `<h3>“${esc(q.q)}”</h3><p style="font-weight:700;color:${sp >= 20 && sp <= 120 ? 'var(--good)' : 'var(--amber)'}">${tm}</p>
      <div class="sec"><div class="sh"><span>How to answer</span></div><div class="card">${nl(q.how)}</div></div>
      <div class="sec"><div class="sh"><span>Example answer</span><button data-say="${esc(q.model)}">🔊 Listen</button></div><div class="card">${nl(q.model)}</div></div>
      <h2>Check yourself — did you…</h2>${items.map((t, i) => `<label class="check"><input type="checkbox" class="mchk" ${q.star && i === 3 && sp >= 20 && sp <= 135 ? 'checked' : ''}> ${t}</label>`).join('')}
      <div class="lp-act"><button class="btn go" data-mnext>${M.idx + 1 < M.set.length ? 'Next question ▶' : 'See my results'}</button></div>`;
  } else {
    const total = M.scores.length ? Math.round((M.scores.reduce((a, b) => a + b, 0) * 100) / (M.scores.length * 4)) : 0;
    const msg = total >= 85 ? "You're interview-ready. Keep practicing so it stays natural." : total >= 60 ? 'Solid! Practice the questions with the lowest score again.' : 'Good start. Rework your weakest answers in Answers, then try another mock.';
    box.innerHTML = `<div class="done-screen"><div class="emo">${total >= 75 ? '🏆' : '💪'}</div><h1>Interview score: ${total}%</h1>
      <p style="color:var(--amber);font-weight:700">+${M.gained} XP · 🔥 ${streak()} day streak</p><p>${msg}</p></div>
      <h2>Your answers — click one to rework it</h2>${M.set.map((q, i) => { const s = M.scores[i] || 0; return `<div class="qrow" data-q="${q.id}"><div class="qt">${'★'.repeat(s)}${'☆'.repeat(4 - s)}&nbsp;&nbsp; ${esc(q.q)}</div></div>`; }).join('')}
      <div class="lp-act"><button class="btn solid" data-mreset>Done</button></div>`;
  }
}
function mockStart() {
  const cats = MODES[M.mode][1];
  const pool = shuffle(QB.questions.filter((q) => !cats.length || cats.includes(q.cat)));
  const opener = pool.find((q) => q.q.startsWith('Tell me about yourself'));
  M.set = [...(opener ? [opener] : []), ...pool.filter((q) => q !== opener)].slice(0, M.count);
  M.idx = 0; M.scores = []; mockAsk();
}
function mockAsk() { M.phase = 'ask'; M.started = Date.now(); drawMock(); if (M.aloud) speak(M.set[M.idx].q); $('#main').scrollTop = 0; }

// ================================================================= LISTEN (Interview Tips)
let listenGroup = null;
function viewListen() {
  const vids = tipVideos(listenGroup), all = tipVideos(null);
  const w = all.filter((v) => isWatched(v.id)).length, mins = Math.round(vids.reduce((a, v) => a + (v.duration || 0), 0) / 60);
  const name = listenGroup || 'Interview Tips';
  if (!all.length) return '<div class="wrap"><h1>🎧 Interview Tips</h1><div class="empty">The video list is still loading — update the app after the next build.</div></div>';
  const un = vids.filter((v) => !isWatched(v.id));
  let h = `<div class="wrap"><div class="hero"><div class="big">🎧 ${all.length} interview tip videos</div>
    <div class="muted">${w} watched · about ${Math.floor(mins / 60)} h ${mins % 60} min in this list</div><div class="bar"><i style="width:${pct(w, all.length)}%"></i></div></div>
    <p class="note">Plays like a podcast: one video after another while you use other apps or study in HireReady. Control it from the mini-player, your keyboard's media keys, or your desktop's media controls.</p><div class="actions">`;
  h += action('▶', 'Play all', `${vids.length} videos in order · ${name}`, 'data-lplay="all"');
  h += action('🔀', 'Shuffle play', 'Random order — great for daily listening', 'data-lplay="shuffle"');
  if (un.length && un.length < vids.length) h += action('🆕', 'Play only unwatched', `${un.length} videos you haven't finished`, 'data-lplay="unwatched"');
  h += `</div><h2>Pick a topic</h2><div class="opts"><button class="btn ${!listenGroup ? 'on' : ''}" data-lgroup="">All interview tips (${all.length})</button>`;
  for (const [g] of TIPS) { const n = tipVideos(g).length; if (n) h += `<button class="btn ${listenGroup === g ? 'on' : ''}" data-lgroup="${esc(g)}">${esc(g)} (${n})</button>`; }
  h += `</div><h2>${esc(name)} — click any video to start from it</h2><div class="vgrid">${vids.map((v) => videoCard(v, true).replace('data-v=', 'data-lv=')).join('')}</div></div>`;
  return h;
}

// ================================================================= VIDEOS / SAVED / SEARCH / RESOURCES
function viewVideos() {
  const done = DB.courses.filter((c) => isDone(c.id)).length;
  const last = list('history').map((id) => byVideo.get(id)).find(Boolean);
  let h = `<div class="hero"><h1>🎬 Interview videos</h1><p class="muted">${byVideo.size} videos across ${DB.courses.length} tracks · ${list('watched').length} watched · ${done} tracks finished</p>
    <div class="bar"><i style="width:${pct(done, DB.courses.length)}%"></i></div></div>`;
  h += action('🎧', 'Interview Tips — listen mode', `${tipVideos().length} help desk & tech interview tip videos, played back to back`, 'data-go="#/listen"');
  if (!DB.courses.length) h += '<div class="empty">The video list is still being built.</div>';
  if (last) h += `<h2>▶ Pick up where you left off</h2><div class="vgrid">${videoCard(last, true)}</div>`;
  for (const cat of DB.categories) {
    const cs = DB.courses.filter((c) => c.category === cat);
    if (cs.length) h += `<h2>${esc(cat)}</h2><div class="grid">${cs.map(courseCard).join('')}</div>`;
  }
  if (DB.generated) h += `<p class="muted" style="margin-top:30px">Video list updated ${esc(DB.generated)}.</p>`;
  return h;
}
function viewCourse(id) {
  const c = byCourse.get(id); if (!c) return '<div class="empty">Track not found.</div>';
  const w = watchedIn(c), n = c.videos.length, next = c.videos.find((v) => !isWatched(v.id));
  let h = `<div class="hero"><h1>${esc(c.name)}</h1>${c.cert ? `<span class="chip amber">🎯 ${esc(c.cert)}</span>` : ''}
    <p>${esc(c.description)}</p><p class="muted">${w} / ${n} videos watched · ${hours(c.videos.reduce((a, v) => a + (v.duration || 0), 0))}</p>
    <div class="bar"><i style="width:${pct(w, n)}%"></i></div><br>
    ${next ? `<button class="btn solid" data-v="${next.id}">▶ Play next unwatched video</button>` : ''}
    <button class="btn" data-done="${c.id}">${isDone(c.id) ? '✔ Track finished (click to undo)' : 'Mark this track as finished'}</button></div>`;
  for (const t of c.topics) {
    h += `<h2>${esc(t.name)}</h2>${t.videos.length ? `<div class="vgrid">${t.videos.map((v) => videoCard(v)).join('')}</div>` : '<div class="muted">No videos saved for this topic yet.</div>'}
      <button class="btn" data-ext="${esc(ytSearch(t.query))}">More “${esc(t.name)}” videos on YouTube ↗</button>`;
  }
  return h;
}
function viewSaved() {
  const vs = list('saved').map((id) => byVideo.get(id)).filter(Boolean);
  let h = `<h1>🔖 Saved</h1><h2>Saved videos (${vs.length})</h2>` + (vs.length ? `<div class="vgrid">${vs.map((v) => videoCard(v, true)).join('')}</div>` : '<div class="muted">Click the bookmark on any video to save it here.</div>');
  const mine = QB.questions.filter((q) => written('q_' + q.id).trim());
  if (mine.length) h += `<h2>My written answers (${mine.length})</h2><div class="wrap">${mine.map(qRow).join('')}</div>`;
  const hist = list('history').map((id) => byVideo.get(id)).filter(Boolean).slice(0, 16);
  if (hist.length) h += `<h2>Continue watching</h2><div class="vgrid">${hist.map((v) => videoCard(v, true)).join('')}</div>`;
  return h;
}
function viewSearch(q) {
  const words = q.toLowerCase().split(/\s+/).filter(Boolean);
  const qs = QB.questions.filter((x) => words.every((w) => `${x.q} ${x.cat} ${x.how}`.toLowerCase().includes(w)));
  const ls = allLessons.filter((l) => `${l.title} ${unitOf.get(l.id).title}`.toLowerCase().includes(q.toLowerCase()));
  const cs = DB.courses.filter((c) => `${c.name} ${c.description}`.toLowerCase().includes(q.toLowerCase()));
  const vs = [...byVideo.values()].filter((v) => words.every((w) => `${v.title} ${v.channel} ${v.topic} ${byCourse.get(v.courseId).name}`.toLowerCase().includes(w)))
    .sort((a, b) => b.views - a.views).slice(0, 120);
  let h = `<h1>Search: “${esc(q)}”</h1>`;
  if (qs.length) h += `<h2>Interview questions (${qs.length})</h2><div class="wrap">${qs.map(qRow).join('')}</div>`;
  if (ls.length) h += `<h2>Lessons</h2><div class="wrap">${ls.map((l) => `<div class="qrow" data-lesson="${l.id}"><div class="qt">${esc(l.title)}<small>${esc(unitOf.get(l.id).title)}</small></div>${lessonDone(l.id) ? '<span class="ok">✓</span>' : ''}</div>`).join('')}</div>`;
  if (cs.length) h += `<h2>Video tracks</h2><div class="grid">${cs.map(courseCard).join('')}</div>`;
  h += `<h2>Videos (${vs.length})</h2>` + (vs.length ? `<div class="vgrid">${vs.map((v) => videoCard(v, true)).join('')}</div>` : '<div class="empty">No videos match.</div>');
  return h + `<br><button class="btn" data-ext="${esc(ytSearch(q))}">Search YouTube for “${esc(q)}” ↗</button>`;
}
const RES = [
  ['Find help desk & IT jobs', [
    ['LinkedIn Jobs', 'Search "help desk", "IT support", "service desk" — filter by Remote and Entry level.', 'https://www.linkedin.com/jobs/search/?keywords=help%20desk&f_E=1%2C2&f_WT=2'],
    ['Indeed: remote help desk', 'Remote help desk and IT support listings.', 'https://www.indeed.com/jobs?q=help+desk&l=Remote'],
    ['Dice', 'Tech-focused job board.', 'https://www.dice.com/jobs?q=help%20desk'],
    ['USAJOBS', 'Federal IT jobs, plus Pathways programs for students and recent grads.', 'https://www.usajobs.gov']]],
  ['Cybersecurity internships', [
    ['Handshake', 'Internships for students — many schools (including online ones) give free access.', 'https://joinhandshake.com'],
    ['LinkedIn: cybersecurity intern', 'Live cybersecurity internship listings.', 'https://www.linkedin.com/jobs/search/?keywords=cybersecurity%20intern'],
    ['CyberSeek', 'Map of US cybersecurity jobs and career pathways.', 'https://www.cyberseek.org'],
    ['USAJOBS Pathways for students', 'Federal internships for current students.', 'https://www.usajobs.gov/Help/working-in-government/unique-hiring-paths/students/']]],
  ['Interview practice', [
    ['Google Interview Warmup', 'Answer common interview questions out loud and get feedback.', 'https://grow.google/certificates/interview-warmup/'],
    ['Big Interview', 'Mock interview videos — some schools and libraries give free access.', 'https://www.biginterview.com'],
    ['r/ITCareerQuestions', 'Real people sharing help desk interview questions and job-hunt tips.', 'https://www.reddit.com/r/ITCareerQuestions/'],
    ['r/SecurityCareerAdvice', 'Advice on breaking into cybersecurity.', 'https://www.reddit.com/r/SecurityCareerAdvice/']]],
  ['Build proof for your resume', [
    ['TryHackMe', 'Guided labs (Pre Security, SOC Level 1) you can list as projects.', 'https://tryhackme.com'],
    ['Professor Messer', 'Free CompTIA A+, Network+ and Security+ courses.', 'https://www.professormesser.com'],
    ['ISC2 Certified in Cybersecurity', 'Entry-level security certification with free training.', 'https://www.isc2.org/certifications/cc'],
    ['Microsoft Learn', 'Free training for Microsoft 365, Entra ID and Windows.', 'https://learn.microsoft.com/training/']]],
  ['Resume & pay research', [
    ['Glassdoor salaries', 'Look up typical pay before the salary question.', 'https://www.glassdoor.com/Salaries/help-desk-salary-SRCH_KO0,9.htm'],
    ['BLS: Computer support specialists', 'Official US job outlook and pay data.', 'https://www.bls.gov/ooh/computer-and-information-technology/computer-support-specialists.htm'],
    ['Jobscan', 'Check how well your resume matches a job posting (ATS).', 'https://www.jobscan.co']]],
];
function viewResources() {
  return `<h1>🔗 Resources</h1>` + RES.map(([g, items]) => `<h2>${esc(g)}</h2><div class="links">${
    items.map(([t, d, u]) => `<div class="link" data-ext="${esc(u)}"><b>${esc(t)} ↗</b><span class="muted">${esc(d)}</span></div>`).join('')}</div>`).join('')
    + '<p class="note">Tip: for every job you apply to, copy 3–5 key skills from the posting into your resume (only if you really have them) and prepare one STAR story for each.</p>';
}

// ================================================================= THE PLAYER (one for the whole app)
const P = { yt: null, ready: null, cur: null, queue: null, qName: '', playing: false, failed: false, sleepAt: 0, sleepT: null, tick: null };
function loadYT() {
  if (P.ready) return P.ready;
  P.ready = new Promise((res) => {
    window.onYouTubeIframeAPIReady = () => {
      P.yt = new YT.Player('ytp', {
        playerVars: { autoplay: 1, rel: 0, modestbranding: 1, origin: location.origin },
        events: { onReady: () => res(), onStateChange: onYTState, onError: onYTError },
      });
    };
    const s = document.createElement('script'); s.src = 'https://www.youtube.com/iframe_api'; document.head.appendChild(s);
  });
  return P.ready;
}
async function play(id, queue, qName) {
  const v = byVideo.get(id); if (!v) return;
  if (queue !== undefined) { P.queue = queue; P.qName = qName || 'Interview Tips'; }
  if (P.cur && P.yt && P.yt.getCurrentTime) { try { setPos(P.cur, P.yt.getCurrentTime()); } catch {} }
  P.cur = id; P.failed = false; addHistory(id);
  updateBar(); placePlayer();
  await loadYT();
  let start = pos(id); if (v.duration && start > v.duration - 30) start = 0;
  P.yt.loadVideoById({ videoId: id, startSeconds: start });
  clearInterval(P.tick);
  P.tick = setInterval(() => {
    if (!P.yt || !P.yt.getCurrentTime || !P.cur) return;
    const t = P.yt.getCurrentTime(), d = P.yt.getDuration();
    if (t > 0) setPos(P.cur, t);
    if (d > 0 && t / d > 0.9 && !isWatched(P.cur)) { setWatched(P.cur); refreshWatched(); }
  }, 5000);
  mediaSession();
}
function nextList() {
  const v = byVideo.get(P.cur); if (!v) return [];
  if (P.queue) { const i = P.queue.indexOf(P.cur); return P.queue.slice(i + 1).map((x) => byVideo.get(x)).filter(Boolean); }
  const c = byCourse.get(v.courseId), topic = c.topics.find((t) => t.name === v.topic);
  const inT = topic ? topic.videos : [], i = inT.findIndex((x) => x.id === v.id);
  const after = i >= 0 ? inT.slice(i + 1) : inT;
  return [...after, ...c.videos.filter((x) => x.topic !== v.topic && x.id !== v.id && !after.includes(x))];
}
function playNext() { const n = nextList()[0]; if (n) go(n.id); }
function playPrev() {
  if (P.queue) { const i = P.queue.indexOf(P.cur); if (i > 0) return go(P.queue[i - 1]); }
  try { P.yt.seekTo(0, true); } catch {}
}
// Follow along: if the watch page is open, keep it on the playing video.
function go(id) { if (parseRoute().name === 'watch') location.hash = '#/watch/' + id; else play(id); }
function onYTState(e) {
  P.playing = e.data === YT.PlayerState.PLAYING;
  if (e.data === YT.PlayerState.ENDED) {
    setWatched(P.cur); setPos(P.cur, 0); refreshWatched();
    if (P.queue || S.data.autoplay !== false) playNext();
  }
  updateBar();
  if ('mediaSession' in navigator) navigator.mediaSession.playbackState = P.playing ? 'playing' : 'paused';
}
function onYTError() {
  P.failed = true; updateBar();
  const w = $('#warn');
  if (P.queue) {
    if (w) w.innerHTML = '<div class="warn">⚠ This video can\'t play inside the app — skipping to the next one…</div>';
    const id = P.cur; setTimeout(() => { if (P.cur === id) playNext(); }, 1500);
  } else if (w) w.innerHTML = `<div class="warn">⚠ The owner of this video doesn't allow it to play inside other apps.
      <button class="btn" data-ext="https://www.youtube.com/watch?v=${P.cur}">Open in YouTube ↗</button></div>`;
}
function stopAll() {
  if (P.cur && P.yt && P.yt.getCurrentTime) { try { setPos(P.cur, P.yt.getCurrentTime()); } catch {} }
  try { P.yt && P.yt.stopVideo(); } catch {}
  clearInterval(P.tick); P.cur = null; P.queue = null; P.playing = false; setSleep(0);
  placePlayer();
  if (parseRoute().name === 'watch') location.hash = '#/videos';
}
function togglePlay() { if (!P.yt) return; if (P.playing) P.yt.pauseVideo(); else P.yt.playVideo(); }
function updateBar() {
  const v = byVideo.get(P.cur);
  $('#ptitle').textContent = v ? v.title : '';
  $('#psub').textContent = P.queue ? `🎧 ${P.qName} · ${P.queue.indexOf(P.cur) + 1} of ${P.queue.length}` : v ? v.channel : '';
  $('#pplay').textContent = P.playing ? '⏸' : '▶';
}
function mediaSession() {
  if (!('mediaSession' in navigator)) return;
  const v = byVideo.get(P.cur); if (!v) return;
  navigator.mediaSession.metadata = new MediaMetadata({ title: v.title, artist: v.channel, album: P.queue ? P.qName : 'HireReady',
    artwork: [{ src: `https://i.ytimg.com/vi/${v.id}/mqdefault.jpg`, sizes: '320x180', type: 'image/jpeg' }] });
  const set = (a, f) => { try { navigator.mediaSession.setActionHandler(a, f); } catch {} };
  set('play', () => P.yt && P.yt.playVideo()); set('pause', () => P.yt && P.yt.pauseVideo());
  set('nexttrack', playNext); set('previoustrack', playPrev); set('stop', stopAll);
}
function setSleep(min) {
  clearTimeout(P.sleepT); P.sleepAt = 0;
  if (min > 0) { P.sleepAt = Date.now() + min * 60000; P.sleepT = setTimeout(() => { try { P.yt.pauseVideo(); } catch {} P.sleepAt = 0; toast('Sleep timer: paused 😴'); }, min * 60000); }
}
// Position the one player: over the slot on the watch page, otherwise as a mini-player.
function placePlayer() {
  const box = $('#pbox'), slot = $('#slot');
  if (!P.cur) { box.className = 'hidden'; box.removeAttribute('style'); return; }
  if (slot) {
    const r = slot.getBoundingClientRect();
    box.className = 'full';
    box.style.cssText = `left:${r.left}px;top:${r.top}px;width:${r.width}px;height:${r.height}px;` + (r.bottom < 0 || r.top > innerHeight ? 'visibility:hidden' : '');
  } else { box.className = 'mini'; box.removeAttribute('style'); }
}
function refreshWatched() {
  const b = $('#wbtn'); if (b) b.textContent = isWatched(P.cur) ? '✔ Watched (click to undo)' : 'Mark as watched';
}
function viewWatch(id) {
  const v = byVideo.get(id); if (!v) return '<div class="empty">Video not found.</div>';
  const c = byCourse.get(v.courseId);
  const sameQueue = P.queue && P.queue.includes(id);
  if (P.cur !== id) { if (!sameQueue) P.queue = null; play(id); }
  const nxt = nextList();
  const left = P.sleepAt ? Math.ceil((P.sleepAt - Date.now()) / 60000) : 0;
  return `<div class="watch"><div>
      <div id="slot"></div><div id="warn"></div>
      <h1 style="margin-top:14px;font-size:20px">${esc(v.title)}</h1>
      <div class="muted">${esc([v.channel, views(v.views), dur(v.duration), 'Topic: ' + v.topic].filter(Boolean).join(' · '))}</div>
      ${P.queue ? `<p class="note">🎧 Listen mode · video ${P.queue.indexOf(id) + 1} of ${P.queue.length}. It keeps playing while you browse the rest of the app — the mini-player follows you.</p>` : ''}
      <div style="margin-top:10px">
        ${P.queue ? '<button class="btn" data-pprev>⏮ Previous</button><button class="btn" data-pnext>⏭ Next</button>' : `<a class="btn" href="#/course/${c.id}">← ${esc(c.name)}</a>`}
        <button class="btn" id="wbtn" data-watched="${v.id}">${isWatched(v.id) ? '✔ Watched (click to undo)' : 'Mark as watched'}</button>
        <button class="btn" data-savebtn="${v.id}">${isSaved(v.id) ? '🔖 Saved (click to remove)' : '🔖 Save for later'}</button>
        <button class="btn" data-ext="https://www.youtube.com/watch?v=${v.id}">Open in YouTube ↗</button>
        ${P.queue ? '' : `<button class="btn" data-autoplay>${S.data.autoplay !== false ? 'Autoplay next: ON' : 'Autoplay next: OFF'}</button>`}
        <select id="sleep" title="Sleep timer"><option value="0">😴 Sleep timer: off</option>${[15, 30, 60, 90].map((m) => `<option value="${m}">😴 Pause in ${m} min</option>`).join('')}</select>
        ${left ? `<span class="muted"> (pauses in ~${left} min)</span>` : ''}
      </div>
      <h2>My notes</h2>
      <textarea class="notes" id="notes" placeholder="Notes on this video… (saved automatically)">${esc(mapGet('notes', v.id))}</textarea>
    </div>
    <div><h2 style="margin-top:0">Up next${P.queue ? ' in ' + esc(P.qName) : ' in ' + esc(c.name)}</h2>
      <div class="up">${nxt.slice(0, 30).map((x) => videoCard(x)).join('')}</div></div></div>`;
}
function wireWatch(id) {
  const ta = $('#notes'); if (ta) ta.addEventListener('input', () => mapSet('notes', id, ta.value));
  const sl = $('#sleep'); if (sl) sl.onchange = () => { setSleep(+sl.value); if (+sl.value) toast(`Will pause in ${sl.value} minutes`); };
  if (P.failed) onYTError();
}

// ================================================================= ROUTING
function parseRoute() {
  const h = location.hash.replace(/^#\/?/, '');
  const [name, id] = h.split('/');
  const nav = { '': 'practice', lesson: 'practice', mock: 'mock', answers: 'answers', q: 'answers', listen: 'listen', videos: 'videos', course: 'videos', watch: P.queue ? 'listen' : 'videos', saved: 'saved', resources: 'resources' }[name || ''] || '';
  return { name: name || 'practice', id: id && decodeURIComponent(id), nav };
}
function render() {
  stopSpeaking(); clearInterval(mockTick);
  const r = parseRoute();
  let h;
  switch (r.name) {
    case 'lesson': h = viewLesson(r.id); break;
    case 'mock': h = viewMock(); break;
    case 'answers': h = viewAnswers(); break;
    case 'q': h = viewQuestion(r.id); break;
    case 'listen': h = viewListen(); break;
    case 'videos': h = viewVideos(); break;
    case 'course': h = viewCourse(r.id); break;
    case 'watch': h = viewWatch(r.id); break;
    case 'saved': h = viewSaved(); break;
    case 'resources': h = viewResources(); break;
    case 'search': h = viewSearch(r.id || ''); break;
    default: h = viewPractice();
  }
  $('#main').innerHTML = h;
  $('#main').scrollTop = 0;
  renderSide(r);
  if (r.name === 'lesson') { if (L && L.pos === 0 && !L.finished && !L.pool.length && !L.placed.length) { const s = lessonStep(); if (s.type === 'order') L.pool = shuffle(s.items); } drawLesson(); }
  if (r.name === 'mock') drawMock();
  if (r.name === 'q') wireQuestion(r.id);
  if (r.name === 'watch') wireWatch(r.id);
  placePlayer();
}

document.addEventListener('click', (e) => {
  const el = e.target.closest('[data-save],[data-savebtn],[data-watched],[data-done],[data-ext],[data-v],[data-lv],[data-c],[data-q],[data-go],[data-lesson],[data-opt],[data-place],[data-unplace],[data-lnext],[data-lquit],[data-lspeak],[data-acat],[data-say],[data-practiced],[data-mmode],[data-mcount],[data-mstart],[data-mdone],[data-mnext],[data-mreset],[data-lplay],[data-lgroup],[data-pprev],[data-pnext],[data-autoplay]');
  if (!el) return;
  const d = el.dataset;
  if (d.save) { e.stopPropagation(); el.classList.toggle('on', toggle('saved', d.save)); return; }
  if (d.savebtn) { el.textContent = toggle('saved', d.savebtn) ? '🔖 Saved (click to remove)' : '🔖 Save for later'; return; }
  if (d.watched) { toggle('watched', d.watched); refreshWatched(); return; }
  if (d.done) { toggle('done', d.done); render(); return; }
  if (d.ext) { openExt(d.ext); return; }
  if (d.lv) { const vids = tipVideos(listenGroup); P.queue = vids.map((v) => v.id); P.qName = listenGroup || 'Interview Tips'; location.hash = '#/watch/' + d.lv; return; }
  if (d.v) { if (P.queue && !P.queue.includes(d.v)) P.queue = null; location.hash = '#/watch/' + d.v; return; }
  if (d.c) { location.hash = '#/course/' + d.c; return; }
  if (d.q) { location.hash = '#/q/' + d.q; return; }
  if (d.go) { location.hash = d.go; return; }
  if (d.lesson) { startLesson(d.lesson); return; }
  // lesson player
  if (d.opt !== undefined && L && !L.checking) { L.sel = +d.opt; drawLesson(); return; }
  if (d.place !== undefined && L && !L.checking) { L.placed.push(L.pool.splice(+d.place, 1)[0]); drawLesson(); return; }
  if (d.unplace !== undefined && L && !L.checking) { L.pool.push(L.placed.splice(+d.unplace, 1)[0]); drawLesson(); return; }
  if (d.lnext !== undefined && L) { lessonNext(); return; }
  if (d.lquit !== undefined) { if (!L || L.finished || confirm("Leave this lesson? Your progress in this lesson won't be saved (written answers are kept).")) { L = null; location.hash = '#/'; } return; }
  if (d.lspeak !== undefined && L) { speak(lessonSpeakText()); return; }
  // answers
  if (d.acat !== undefined) { answersCat = d.acat; render(); return; }
  if (d.say !== undefined) { speak(d.say); return; }
  if (d.practiced) { if (!practiced(d.practiced)) { addTo('practicedQ', d.practiced); addXp(3); markPracticed(); toast('+3 XP — nice!'); } el.textContent = '✓ Practiced'; renderSide(parseRoute()); return; }
  // mock
  if (d.mmode !== undefined) { M.mode = +d.mmode; drawMock(); return; }
  if (d.mcount) { M.count = +d.mcount; drawMock(); return; }
  if (d.mstart !== undefined) { mockStart(); return; }
  if (d.mdone !== undefined) { stopSpeaking(); M.spoke = Math.floor((Date.now() - M.started) / 1000); M.phase = 'review'; drawMock(); $('#main').scrollTop = 0; return; }
  if (d.mnext !== undefined) {
    stopSpeaking(); M.scores.push(document.querySelectorAll('.mchk:checked').length); M.idx++;
    if (M.idx < M.set.length) mockAsk();
    else {
      const total = Math.round((M.scores.reduce((a, b) => a + b, 0) * 100) / (M.scores.length * 4));
      put('mockCount', (S.data.mockCount || 0) + 1); if (total > (S.data.mockBest || 0)) put('mockBest', total);
      M.set.forEach((q) => addTo('practicedQ', q.id)); M.gained = 5 * M.set.length; addXp(M.gained); markPracticed();
      M.phase = 'summary'; drawMock(); renderSide(parseRoute()); $('#main').scrollTop = 0;
    }
    return;
  }
  if (d.mreset !== undefined) { M.phase = 'setup'; drawMock(); return; }
  // listen
  if (d.lgroup !== undefined) { listenGroup = d.lgroup || null; render(); return; }
  if (d.lplay) {
    const vids = tipVideos(listenGroup);
    const l = d.lplay === 'shuffle' ? shuffle(vids) : d.lplay === 'unwatched' ? vids.filter((v) => !isWatched(v.id)) : vids;
    if (!l.length) return;
    P.queue = l.map((v) => v.id); P.qName = listenGroup || 'Interview Tips';
    location.hash = '#/watch/' + l[0].id; return;
  }
  if (d.pprev !== undefined) { playPrev(); return; }
  if (d.pnext !== undefined) { playNext(); return; }
  if (d.autoplay !== undefined) { put('autoplay', S.data.autoplay === false); el.textContent = S.data.autoplay !== false ? 'Autoplay next: ON' : 'Autoplay next: OFF'; }
});

$('#pplay').onclick = togglePlay;
$('#pnext').onclick = playNext;
$('#pprev').onclick = playPrev;
$('#pclose').onclick = stopAll;
$('#popen').onclick = () => { if (P.cur) location.hash = '#/watch/' + P.cur; };
$('#main').addEventListener('scroll', placePlayer, { passive: true });
window.addEventListener('resize', placePlayer);

let searchTimer;
$('#search').addEventListener('input', (e) => {
  clearTimeout(searchTimer);
  const q = e.target.value.trim();
  searchTimer = setTimeout(() => { location.hash = q ? '#/search/' + encodeURIComponent(q) : '#/'; }, 300);
});
window.addEventListener('hashchange', render);
window.addEventListener('beforeunload', () => { if (P.cur && P.yt && P.yt.getCurrentTime) try { setPos(P.cur, P.yt.getCurrentTime()); } catch {} });

(async () => {
  await initStore(); await loadData();
  if (window.native && window.native.ttsAvailable) { try { ttsNative = await window.native.ttsAvailable(); } catch {} }
  if (window.speechSynthesis) speechSynthesis.getVoices();
  render();
})();
