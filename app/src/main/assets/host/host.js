// Penghubung antara aplikasi native dan editor draw.io (mode embed).
// Sumber draw.io tidak diubah. Semua pemanggilan API internal ada di berkas ini.
(function () {
  'use strict';

  var EMPTY = '<mxfile><diagram name="Halaman 1" id="p1"><mxGraphModel><root>' +
    '<mxCell id="0"/><mxCell id="1" parent="0"/></root></mxGraphModel></diagram></mxfile>';

  var frame = document.getElementById('editor');
  var ui = null;
  var ready = false;
  var currentXml = EMPTY;

  function toNative(msg) {
    var text = JSON.stringify(msg);
    if (window.baganNative) window.baganNative.postMessage(text);
    else if (window.onNativeMessage) window.onNativeMessage(msg); // untuk uji di browser
  }

  function toEditor(msg) {
    frame.contentWindow.postMessage(JSON.stringify(msg), location.origin);
  }

  // Tangkap objek EditorUi tanpa plugin, sebelum editor selesai dibuat.
  function hookEditor() {
    var App = frame.contentWindow.App;
    var original = App.prototype.initializeEmbedMode;
    App.prototype.initializeEmbedMode = function () {
      ui = this;
      return original.apply(this, arguments);
    };
  }

  function sendState() {
    if (!ui) return;
    var um = ui.editor.undoManager;
    toNative({
      type: 'state',
      canUndo: um.canUndo(),
      canRedo: um.canRedo(),
      selection: ui.editor.graph.getSelectionCount()
    });
  }

  function watch() {
    var graph = ui.editor.graph;
    var later = function () { setTimeout(sendState, 0); };
    graph.getSelectionModel().addListener('change', later);
    graph.model.addListener('change', later);
    ['add', 'undo', 'redo', 'clear'].forEach(function (name) {
      ui.editor.undoManager.addListener(name, later);
    });
    later();
  }

  window.addEventListener('message', function (event) {
    if (event.source !== frame.contentWindow || event.origin !== location.origin) return;
    var msg;
    try { msg = JSON.parse(event.data); } catch (e) { return; }

    if (msg.event === 'configure') {
      hookEditor();
      toEditor({ action: 'configure', config: { compressXml: false } });
    } else if (msg.event === 'init') {
      ready = true;
      toEditor({ action: 'load', xml: currentXml, autosave: 1 });
    } else if (msg.event === 'load') {
      watch();
      toNative({ type: 'ready' });
    } else if (msg.event === 'export') {
      toEditor({ action: 'spinner', show: false });
      toNative({ type: 'png', data: msg.data });
    } else if (msg.event === 'autosave' || msg.event === 'save') {
      currentXml = msg.xml;
      toNative({ type: 'xml', xml: msg.xml });
    }
  });

  var actions = { undo: 'undo', redo: 'redo', 'delete': 'delete', duplicate: 'duplicate', fit: 'fitWindow' };

  window.Bagan = {
    command: function (name) {
      if (ui && actions[name]) ui.actions.get(actions[name]).funct();
    },
    load: function (xml) {
      currentXml = xml || EMPTY;
      if (ready) toEditor({ action: 'load', xml: currentXml, autosave: 1 });
    },
    exportPng: function () {
      if (ready) toEditor({ action: 'export', format: 'png', scale: 2, border: 10, background: '#ffffff' });
    },
    // XML terbaru, termasuk teks yang masih sedang diketik.
    getXml: function () {
      if (!ui) return null;
      if (ui.editor.graph.isEditing()) ui.editor.graph.stopEditing(false);
      return ui.getFileData(true);
    }
  };

  var dark = window.matchMedia('(prefers-color-scheme: dark)').matches;
  frame.src = '../drawio/index.html?embed=1&proto=json&configure=1&offline=1&stealth=1' +
    '&lang=id&libraries=1&spin=1&noSaveBtn=1&noExitBtn=1&saveAndExit=0&ui=min&dark=' + (dark ? '1' : '0');
})();
