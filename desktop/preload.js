const { contextBridge, ipcRenderer } = require('electron');
contextBridge.exposeInMainWorld('native', {
  getStore: () => ipcRenderer.invoke('store:get'),
  set: (key, value) => ipcRenderer.send('store:set', key, value),
  openExternal: (url) => ipcRenderer.send('open-external', url),
  ttsAvailable: () => ipcRenderer.invoke('tts:available'),
  speak: (text, rate) => ipcRenderer.send('tts:speak', text, rate),
  stopSpeaking: () => ipcRenderer.send('tts:stop'),
});
