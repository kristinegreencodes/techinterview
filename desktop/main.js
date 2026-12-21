// HireReady for Linux (Kali) — Electron main process.
// Serves the app from a tiny local web server (so YouTube's embedded player gets
// a normal http origin), stores progress in a JSON file, and provides text-to-speech.
const { app, BrowserWindow, ipcMain, shell, session } = require('electron');
const { spawn } = require('child_process');
const http = require('http');
const fs = require('fs');
const path = require('path');

const WEB = path.join(__dirname, 'web');

// Kali/Linux: Chromium's sandbox refuses to start as root, so allow running as root.
if (process.platform === 'linux' && process.getuid && process.getuid() === 0) {
  app.commandLine.appendSwitch('no-sandbox');
}
// Keep videos playing (and the playlist moving on) when the window is minimized or hidden.
app.commandLine.appendSwitch('disable-renderer-backgrounding');
app.commandLine.appendSwitch('disable-background-timer-throttling');
app.commandLine.appendSwitch('autoplay-policy', 'no-user-gesture-required');

const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css',
  '.json': 'application/json', '.png': 'image/png', '.svg': 'image/svg+xml' };

let dataFile, store = {};
function loadStore() {
  dataFile = path.join(app.getPath('userData'), 'hireready-data.json');
  try { store = JSON.parse(fs.readFileSync(dataFile, 'utf8')); } catch { store = {}; }
}
let saveTimer = null;
function saveStore() {
  clearTimeout(saveTimer);
  saveTimer = setTimeout(() => {
    try { fs.writeFileSync(dataFile, JSON.stringify(store)); } catch (e) { console.error(e); }
  }, 300);
}

function startServer() {
  return new Promise((resolve) => {
    const server = http.createServer((req, res) => {
      let p = decodeURIComponent(req.url.split('?')[0]);
      if (p === '/') p = '/index.html';
      const file = path.normalize(path.join(WEB, p));
      if (!file.startsWith(WEB)) { res.writeHead(403); return res.end(); }
      fs.readFile(file, (err, buf) => {
        if (err) { res.writeHead(404); return res.end('not found'); }
        res.writeHead(200, { 'Content-Type': TYPES[path.extname(file)] || 'application/octet-stream' });
        res.end(buf);
      });
    });
    server.listen(0, '127.0.0.1', () => resolve(server.address().port));
  });
}

// ---------- text to speech (Linux voices: speech-dispatcher or espeak-ng) ----------
let ttsProc = null;
function which(cmd) {
  return (process.env.PATH || '').split(':').some((d) => { try { fs.accessSync(path.join(d, cmd), fs.constants.X_OK); return true; } catch { return false; } });
}
const TTS = ['spd-say', 'espeak-ng', 'espeak'].find(which) || null;
function ttsStop() {
  if (ttsProc) { try { ttsProc.kill(); } catch {} ttsProc = null; }
  if (TTS === 'spd-say') { try { spawn('spd-say', ['-C']); } catch {} }
}
ipcMain.handle('tts:available', () => !!TTS);
ipcMain.on('tts:stop', ttsStop);
ipcMain.on('tts:speak', (_e, text, rate) => {
  ttsStop();
  if (!TTS || !text) return;
  const t = String(text).slice(0, 6000);
  const r = Number(rate) || 1;
  let args;
  if (TTS === 'spd-say') args = ['-l', 'en', '-r', String(Math.round((r - 1) * 60)), '-w', t];
  else args = ['-v', 'en-us', '-s', String(Math.round(165 * r)), t];
  try { ttsProc = spawn(TTS, args, { stdio: 'ignore' }); ttsProc.on('exit', () => { ttsProc = null; }); } catch { ttsProc = null; }
});

ipcMain.handle('store:get', () => store);
ipcMain.on('store:set', (_e, key, value) => {
  if (value === null || value === undefined) delete store[key]; else store[key] = value;
  saveStore();
});
ipcMain.on('open-external', (_e, url) => {
  if (/^https?:\/\//.test(url)) shell.openExternal(url);
});

async function createWindow() {
  const port = await startServer();
  const origin = `http://127.0.0.1:${port}`;

  // YouTube's player needs a Referer to identify the embedding site.
  session.defaultSession.webRequest.onBeforeSendHeaders(
    { urls: ['https://www.youtube.com/*', 'https://www.youtube-nocookie.com/*'] },
    (details, cb) => {
      if (!details.requestHeaders['Referer']) details.requestHeaders['Referer'] = origin + '/';
      cb({ requestHeaders: details.requestHeaders });
    });

  const win = new BrowserWindow({
    width: 1320, height: 860, minWidth: 940, minHeight: 620,
    backgroundColor: '#0B0E17', title: 'HireReady', autoHideMenuBar: true,
    icon: path.join(__dirname, 'web', 'icon.png'),
    webPreferences: {
      preload: path.join(__dirname, 'preload.js'), contextIsolation: true,
      backgroundThrottling: false,
    },
  });
  win.webContents.setWindowOpenHandler(({ url }) => {
    if (/^https?:\/\//.test(url)) shell.openExternal(url);
    return { action: 'deny' };
  });
  win.loadURL(origin + '/index.html');
}

app.whenReady().then(() => { loadStore(); createWindow(); });
app.on('window-all-closed', () => {
  ttsStop();
  try { fs.writeFileSync(dataFile, JSON.stringify(store)); } catch {}
  app.quit();
});
