/*
 * Generic touch-to-arrow bridge for the bundled Ruffle host.
 * The game package supplies all game-specific values in manifest.touch.
 * This file contains only reusable gesture, coordinate, sampling and dispatch logic.
 */
(function (root, factory) {
  var api = factory();
  if (typeof module === "object" && module.exports) module.exports = api;
  if (root) root.ChildhoodTouchGestures = api;
})(typeof globalThis !== "undefined" ? globalThis : this, function () {
  "use strict";

  var KEY_CODES = Object.freeze({ ArrowDown: 40, ArrowUp: 38, ArrowLeft: 37, ArrowRight: 39 });
  // Engine defaults (CSS px / milliseconds). These are input ergonomics, not game layout data.
  var DEFAULT_OPTIONS = Object.freeze({ tapSlop: 12, swipeDistance: 24, dominance: 1.25, maxTapMs: 450 });

  function finite(value) { return typeof value === "number" && Number.isFinite(value); }
  function channel(value) { return Number.isInteger(value) && value >= 0 && value <= 255; }
  function arrowKey(value) { return typeof value === "string" && Object.prototype.hasOwnProperty.call(KEY_CODES, value); }
  function own(object, key) { return Object.prototype.hasOwnProperty.call(object, key); }

  /** Parse and validate untrusted manifest.touch data. Returns null instead of guessing on bad input. */
  function normalizeConfig(raw, stageMetadata) {
    if (!raw || typeof raw !== "object" || Array.isArray(raw) || raw.schemaVersion !== 1) return null;
    if (!arrowKey(raw.tapKey)) return null;
    var swipes = raw.swipeKeys;
    if (!swipes || typeof swipes !== "object" || Array.isArray(swipes)) return null;
    if (own(swipes, "down")) return null;
    var up = swipes.up, left = swipes.left, right = swipes.right;
    if (!arrowKey(up) || !arrowKey(left) || !arrowKey(right)) return null;

    var area = raw.playfield;
    if (!area || typeof area !== "object" || Array.isArray(area)) return null;
    if (![area.x, area.y, area.width, area.height].every(finite)) return null;
    if (area.x < 0 || area.y < 0 || area.width <= 0 || area.height <= 0) return null;

    var probe = raw.sceneProbe;
    if (!probe || typeof probe !== "object" || Array.isArray(probe)) return null;
    if (!finite(probe.x) || !finite(probe.y) || probe.x < 0 || probe.y < 0 || !finite(probe.tolerance) || probe.tolerance < 0 || probe.tolerance > 255) return null;
    if (!Array.isArray(probe.rgb) || probe.rgb.length !== 3 || !probe.rgb.every(channel)) return null;

    if (stageMetadata) {
      if (!finite(stageMetadata.width) || !finite(stageMetadata.height) || stageMetadata.width <= 0 || stageMetadata.height <= 0) return null;
      if (area.x + area.width > stageMetadata.width || area.y + area.height > stageMetadata.height) return null;
      if (probe.x >= stageMetadata.width || probe.y >= stageMetadata.height) return null;
    }

    return Object.freeze({
      schemaVersion: 1,
      keys: Object.freeze({ tap: raw.tapKey, up: up, left: left, right: right }),
      playfield: Object.freeze({ x: area.x, y: area.y, width: area.width, height: area.height }),
      sceneProbe: Object.freeze({ x: probe.x, y: probe.y, rgb: Object.freeze(probe.rgb.slice()), tolerance: probe.tolerance }),
      tapSlop: DEFAULT_OPTIONS.tapSlop,
      swipeDistance: DEFAULT_OPTIONS.swipeDistance,
      dominance: DEFAULT_OPTIONS.dominance,
      maxTapMs: DEFAULT_OPTIONS.maxTapMs
    });
  }

  function stageGeometry(viewportWidth, viewportHeight, stageWidth, stageHeight) {
    if (!(viewportWidth > 0 && viewportHeight > 0 && stageWidth > 0 && stageHeight > 0)) return null;
    var scale = Math.min(viewportWidth / stageWidth, viewportHeight / stageHeight);
    var width = stageWidth * scale;
    var height = stageHeight * scale;
    return { scale: scale, width: width, height: height, left: (viewportWidth - width) / 2, top: (viewportHeight - height) / 2 };
  }

  function toStagePoint(clientX, clientY, canvasRect, metadata) {
    var geometry = stageGeometry(canvasRect.width, canvasRect.height, metadata.width, metadata.height);
    if (!geometry) return null;
    return {
      x: (clientX - canvasRect.left - geometry.left) / geometry.scale,
      y: (clientY - canvasRect.top - geometry.top) / geometry.scale
    };
  }

  function inPlayfield(point, config) {
    if (!point || !config) return false;
    var area = config.playfield;
    return point.x >= area.x && point.x <= area.x + area.width && point.y >= area.y && point.y <= area.y + area.height;
  }

  function matchesSceneProbe(actual, probe) {
    if (!actual || actual.length < 3 || !probe) return false;
    for (var i = 0; i < 3; i += 1) {
      if (Math.abs(actual[i] - probe.rgb[i]) > probe.tolerance) return false;
    }
    return actual.length < 4 || actual[3] >= 240;
  }

  function swipeDirection(dx, dy, config) {
    var ax = Math.abs(dx);
    var ay = Math.abs(dy);
    if (Math.sqrt(ax * ax + ay * ay) < config.swipeDistance) return null;
    if (ax >= ay * config.dominance) return dx < 0 ? "left" : "right";
    if (ay >= ax * config.dominance) return dy < 0 ? "up" : "down";
    return null;
  }

  /** Pure per-touch state machine. It returns actions; tests can drive it without a browser. */
  function createGestureRecognizer(config) {
    var current = null;
    function cancel() { current = null; }
    return {
      begin: function (id, x, y, timeMs) {
        current = { id: id, x: x, y: y, started: timeMs, moved: false, resolved: false };
      },
      move: function (id, x, y) {
        if (!current || current.id !== id) return null;
        var dx = x - current.x;
        var dy = y - current.y;
        if (Math.sqrt(dx * dx + dy * dy) > config.tapSlop) current.moved = true;
        if (current.resolved) return null;
        var direction = swipeDirection(dx, dy, config);
        if (!direction) return null;
        current.resolved = true;
        return { kind: "swipe", direction: direction, key: config.keys[direction] || null };
      },
      end: function (id, x, y, timeMs) {
        if (!current || current.id !== id) return null;
        var result = this.move(id, x, y);
        if (!result && !current.moved && !current.resolved && timeMs - current.started <= config.maxTapMs) {
          result = { kind: "tap", direction: null, key: config.keys.tap };
        }
        current = null;
        return result;
      },
      cancel: cancel
    };
  }

  function dispatchArrow(windowObject, key) {
    var code = KEY_CODES[key];
    if (!code) return false;
    var init = { key: key, code: key, keyCode: code, which: code, bubbles: true, cancelable: true, composed: true };
    windowObject.dispatchEvent(new windowObject.KeyboardEvent("keydown", init));
    windowObject.dispatchEvent(new windowObject.KeyboardEvent("keyup", init));
    return true;
  }

  function attach(options) {
    var win = options.window;
    var player = options.player;
    if (!win || !player) return null;
    var config = normalizeConfig(options.config);
    if (!config) return null;
    var recognizer = createGestureRecognizer(config);
    var touches = {};
    var touchCount = 0;
    var eligible = false;
    var pending = null;

    function activeAt(clientX, clientY) {
      var metadata;
      try { metadata = player.ruffle().metadata; } catch (_) { return false; }
      if (!metadata || !finite(metadata.width) || !finite(metadata.height) || metadata.width <= 0 || metadata.height <= 0) return false;
      var stageConfig = normalizeConfig(options.config, metadata);
      if (!stageConfig) return false;
      var canvas = player.shadowRoot && player.shadowRoot.querySelector("canvas");
      if (!canvas) return false;
      var rect = canvas.getBoundingClientRect();
      var point = toStagePoint(clientX, clientY, rect, metadata);
      if (!inPlayfield(point, config)) return false;
      try {
        var context = canvas.getContext("2d");
        if (!context || typeof context.getImageData !== "function") return false;
        var geometry = stageGeometry(rect.width, rect.height, metadata.width, metadata.height);
        var cssX = rect.left + geometry.left + stageConfig.sceneProbe.x * geometry.scale;
        var cssY = rect.top + geometry.top + stageConfig.sceneProbe.y * geometry.scale;
        var px = Math.min(canvas.width - 1, Math.max(0, Math.floor((cssX - rect.left) * canvas.width / rect.width)));
        var py = Math.min(canvas.height - 1, Math.max(0, Math.floor((cssY - rect.top) * canvas.height / rect.height)));
        return matchesSceneProbe(context.getImageData(px, py, 1, 1).data, stageConfig.sceneProbe);
      } catch (_) {
        return false;
      }
    }

    function isTouch(event) { return event.pointerType === "touch" || event.pointerType === "pen"; }
    function emitAfterPointerEnds(result) {
      if (!result || !result.key) return;
      // Let the browser finish pointerup before Ruffle handles a secondary synthetic key.
      win.setTimeout(function () { dispatchArrow(win, result.key); }, 0);
    }

    function onDown(event) {
      if (!isTouch(event)) return;
      if (!touches[event.pointerId]) {
        touches[event.pointerId] = true;
        touchCount += 1;
      }
      if (touchCount !== 1) {
        eligible = false;
        pending = null;
        recognizer.cancel();
        return;
      }
      pending = null;
      eligible = event.isPrimary !== false && activeAt(event.clientX, event.clientY);
      if (eligible) recognizer.begin(event.pointerId, event.clientX, event.clientY, win.performance.now());
    }

    function onMove(event) {
      if (!isTouch(event) || !eligible) return;
      var result = recognizer.move(event.pointerId, event.clientX, event.clientY);
      if (result) {
        pending = result;
        event.preventDefault();
      }
    }

    function onEnd(event) {
      if (!isTouch(event)) return;
      var result = eligible ? recognizer.end(event.pointerId, event.clientX, event.clientY, win.performance.now()) : null;
      if (!result && eligible) result = pending;
      if (result && result.kind === "swipe") event.preventDefault();
      if (result && result.kind === "tap") {
        // The primary drop action must not wait for a timer tick.
        if (result.key) dispatchArrow(win, result.key);
      } else {
        emitAfterPointerEnds(result);
      }
      pending = null;
      delete touches[event.pointerId];
      touchCount = Math.max(0, touchCount - 1);
      if (touchCount === 0) eligible = false;
    }

    function onCancel(event) {
      if (!isTouch(event)) return;
      if (eligible) recognizer.cancel();
      pending = null;
      delete touches[event.pointerId];
      touchCount = Math.max(0, touchCount - 1);
      if (touchCount === 0) eligible = false;
    }

    win.addEventListener("pointerdown", onDown, { capture: true, passive: true });
    win.addEventListener("pointermove", onMove, { capture: true, passive: false });
    win.addEventListener("pointerup", onEnd, { capture: true, passive: false });
    win.addEventListener("pointercancel", onCancel, { capture: true, passive: true });
    return { activeAt: activeAt };
  }

  return Object.freeze({
    KEY_CODES: KEY_CODES,
    DEFAULT_OPTIONS: DEFAULT_OPTIONS,
    normalizeConfig: normalizeConfig,
    stageGeometry: stageGeometry,
    toStagePoint: toStagePoint,
    inPlayfield: inPlayfield,
    matchesSceneProbe: matchesSceneProbe,
    swipeDirection: swipeDirection,
    createGestureRecognizer: createGestureRecognizer,
    dispatchArrow: dispatchArrow,
    attach: attach
  });
});
