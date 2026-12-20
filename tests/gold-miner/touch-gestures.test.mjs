import test from 'node:test';
import assert from 'node:assert/strict';
import { createRequire } from 'node:module';
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const require = createRequire(import.meta.url);
const G = require('../../app/src/main/assets/ruffle/touch-gestures.js');
const here = path.dirname(fileURLToPath(import.meta.url));
const STAGE = { width: 550, height: 400 };
const DECLARED = {
  schemaVersion: 1,
  tapKey: 'ArrowDown',
  swipeKeys: { up: 'ArrowUp', left: 'ArrowLeft', right: 'ArrowRight' },
  playfield: { x: 0, y: 68, width: 550, height: 332 },
  sceneProbe: { x: 5, y: 22, rgb: [255, 208, 52], tolerance: 40 },
};
const config = G.normalizeConfig(DECLARED, STAGE);
const clone = value => JSON.parse(JSON.stringify(value));

function near(actual, expected, epsilon = 0.00001) {
  assert.ok(Math.abs(actual - expected) < epsilon, `${actual} != ${expected}`);
}

test('declarative package config normalizes without changing the generic engine defaults', () => {
  assert.ok(config);
  assert.deepEqual(config.keys, { tap: 'ArrowDown', up: 'ArrowUp', left: 'ArrowLeft', right: 'ArrowRight' });
  assert.deepEqual(config.playfield, DECLARED.playfield);
  assert.deepEqual(config.sceneProbe, DECLARED.sceneProbe);
  assert.deepEqual({ tapSlop: config.tapSlop, swipeDistance: config.swipeDistance, dominance: config.dominance, maxTapMs: config.maxTapMs }, G.DEFAULT_OPTIONS);
  assert.equal(Object.isFrozen(config.sceneProbe.rgb), true);
});

test('Ruffle showAll geometry maps the full original stage across phone shapes', () => {
  const cases = [
    [550, 400, { scale: 1, left: 0, top: 0, width: 550, height: 400 }],
    [960, 720, { scale: 960 / 550, left: 0, top: (720 - 400 * 960 / 550) / 2, width: 960, height: 400 * 960 / 550 }],
    [844, 390, { scale: 0.975, left: (844 - 550 * 0.975) / 2, top: 0, width: 550 * 0.975, height: 390 }],
    [720, 1280, { scale: 720 / 550, left: 0, top: (1280 - 400 * 720 / 550) / 2, width: 720, height: 400 * 720 / 550 }],
    [640, 360, { scale: 0.9, left: (640 - 550 * 0.9) / 2, top: 0, width: 495, height: 360 }],
  ];
  for (const [w, h, expected] of cases) {
    const actual = G.stageGeometry(w, h, 550, 400);
    for (const key of Object.keys(expected)) near(actual[key], expected[key]);
    assert.ok(actual.left >= 0 && actual.top >= 0);
    assert.ok(actual.left + actual.width <= w + 0.00001);
    assert.ok(actual.top + actual.height <= h + 0.00001);
    for (const [lx, ly] of [[5, 22], [0, 68], [275, 200], [550, 400]]) {
      const cx = actual.left + lx * actual.scale;
      const cy = actual.top + ly * actual.scale;
      const mapped = G.toStagePoint(cx, cy, { left: 0, top: 0, width: w, height: h }, STAGE);
      near(mapped.x, lx);
      near(mapped.y, ly);
    }
  }
});

test('package-provided rectangle, not a launcher constant, decides the tappable playfield', () => {
  assert.equal(G.inPlayfield({ x: 275, y: 67.99 }, config), false);
  assert.equal(G.inPlayfield({ x: 275, y: 68 }, config), true);
  assert.equal(G.inPlayfield({ x: 0, y: 200 }, config), true);
  assert.equal(G.inPlayfield({ x: 550, y: 400 }, config), true);
  assert.equal(G.inPlayfield({ x: -0.01, y: 200 }, config), false);
  assert.equal(G.inPlayfield({ x: 550.01, y: 200 }, config), false);
  assert.equal(G.inPlayfield({ x: 275, y: 400.01 }, config), false);
  // The whole HUD, including Exit Level, stays with the original mouse buttons.
  assert.equal(G.inPlayfield({ x: 440, y: 30 }, config), false);
  const alternate = G.normalizeConfig({ ...clone(DECLARED), playfield: { x: 20, y: 120, width: 300, height: 250 } }, STAGE);
  assert.equal(G.inPlayfield({ x: 10, y: 200 }, alternate), false);
  assert.equal(G.inPlayfield({ x: 30, y: 150 }, alternate), true);
  assert.equal(G.inPlayfield({ x: 330, y: 150 }, alternate), false);
});

test('package-provided scene probe distinguishes active mining from other rendered screens', () => {
  const probe = config.sceneProbe;
  assert.equal(G.matchesSceneProbe([255, 208, 52, 255], probe), true);
  assert.equal(G.matchesSceneProbe([243, 172, 23, 255], probe), true);
  // Actual samples read from the original SWF in Ruffle at 550x400.
  for (const other of [[1, 1, 0, 255], [254, 225, 0, 255], [76, 67, 0, 255], [0, 0, 0, 255]]) {
    assert.equal(G.matchesSceneProbe(other, probe), false);
  }
  assert.equal(G.matchesSceneProbe(null, probe), false);
});

test('short swipes map cardinal directions; ambiguous diagonals do nothing', () => {
  assert.equal(G.swipeDirection(0, -23, config), null);
  assert.equal(G.swipeDirection(0, -24, config), 'up');
  assert.equal(G.swipeDirection(-24, 0, config), 'left');
  assert.equal(G.swipeDirection(24, 0, config), 'right');
  assert.equal(G.swipeDirection(0, 24, config), 'down');
  assert.equal(G.swipeDirection(20, 20, config), null);
  assert.equal(G.swipeDirection(8, -30, config), 'up');
});

test('tap emits one configured tap key only on release within slop/time', () => {
  const r = G.createGestureRecognizer(config);
  r.begin(7, 100, 100, 1000);
  assert.equal(r.move(7, 104, 105), null);
  assert.deepEqual(r.end(7, 104, 105, 1120), { kind: 'tap', direction: null, key: 'ArrowDown' });
  assert.equal(r.end(7, 104, 105, 1130), null);
  r.begin(8, 100, 100, 2000);
  assert.equal(r.end(8, 100, 100, 2500), null, 'long hold is not a tap');
  const otherMap = G.normalizeConfig({ ...clone(DECLARED), tapKey: 'ArrowUp' }, STAGE);
  const mapped = G.createGestureRecognizer(otherMap);
  mapped.begin(9, 100, 100, 0);
  assert.equal(mapped.end(9, 100, 100, 80).key, 'ArrowUp');
});

test('movement beyond slop suppresses tap; a later clear swipe fires exactly once', () => {
  const r = G.createGestureRecognizer(config);
  r.begin(1, 200, 200, 0);
  assert.equal(r.move(1, 220, 220), null);
  assert.equal(r.end(1, 220, 220, 100), null, 'ambiguous diagonal is not a tap');
  r.begin(2, 200, 200, 200);
  assert.deepEqual(r.move(2, 230, 190), { kind: 'swipe', direction: 'right', key: 'ArrowRight' });
  assert.equal(r.move(2, 240, 190), null);
  assert.equal(r.end(2, 240, 190, 300), null);
});

test('up/left/right/down gestures and release-time swipe handling', () => {
  for (const [dx, dy, dir, key] of [[0, -30, 'up', 'ArrowUp'], [-30, 0, 'left', 'ArrowLeft'], [30, 0, 'right', 'ArrowRight'], [0, 30, 'down', null]]) {
    const r = G.createGestureRecognizer(config);
    r.begin(1, 200, 200, 0);
    assert.deepEqual(r.move(1, 200 + dx, 200 + dy), { kind: 'swipe', direction: dir, key });
    assert.equal(r.move(1, 200 + dx, 200 + dy), null);
    assert.equal(r.end(1, 200 + dx, 200 + dy, 100), null);
  }
  const r = G.createGestureRecognizer(config);
  r.begin(3, 100, 200, 0);
  assert.deepEqual(r.end(3, 100, 170, 100), { kind: 'swipe', direction: 'up', key: 'ArrowUp' });
});

test('cancel clears a touch and dispatchArrow sends keydown/keyup with virtual key codes', () => {
  const r = G.createGestureRecognizer(config);
  r.begin(1, 10, 10, 0);
  r.cancel();
  assert.equal(r.end(1, 10, 10, 50), null);
  const events = [];
  const fakeWindow = {
    KeyboardEvent: class { constructor(type, init) { this.type = type; Object.assign(this, init); } },
    dispatchEvent(event) { events.push(event); return true; },
  };
  assert.equal(G.dispatchArrow(fakeWindow, 'ArrowDown'), true);
  assert.deepEqual(events.map(e => [e.type, e.key, e.code, e.keyCode, e.which]), [
    ['keydown', 'ArrowDown', 'ArrowDown', 40, 40],
    ['keyup', 'ArrowDown', 'ArrowDown', 40, 40],
  ]);
  assert.equal(G.dispatchArrow(fakeWindow, 'NotAKey'), false);
});

test('invalid or out-of-stage package configuration is rejected without throwing', () => {
  const mutations = [
    c => { c.schemaVersion = 2; },
    c => { delete c.tapKey; },
    c => { c.tapKey = 'Enter'; },
    c => { delete c.swipeKeys.right; },
    c => { c.swipeKeys.up = 'D'; },
    c => { c.swipeKeys.down = 'ArrowDown'; },
    c => { c.playfield.x = -1; },
    c => { c.playfield.width = 0; },
    c => { c.playfield.width = 551; },
    c => { c.playfield.y = 69; c.playfield.height = 332; },
    c => { c.playfield.height = '332'; },
    c => { c.sceneProbe.x = 550; },
    c => { c.sceneProbe.y = -0.1; },
    c => { c.sceneProbe.rgb = [255, 208]; },
    c => { c.sceneProbe.rgb = [255, 208, 256]; },
    c => { c.sceneProbe.rgb = [255, 208, 52.5]; },
    c => { c.sceneProbe.tolerance = -1; },
    c => { c.sceneProbe.tolerance = 256; },
    c => { c.sceneProbe.tolerance = Infinity; },
  ];
  assert.equal(G.normalizeConfig(null, STAGE), null);
  assert.equal(G.normalizeConfig([], STAGE), null);
  for (const mutate of mutations) {
    const raw = clone(DECLARED);
    mutate(raw);
    assert.equal(G.normalizeConfig(raw, STAGE), null, mutate.toString());
  }
  assert.notEqual(G.normalizeConfig(DECLARED), null, 'pure normalization can run before the stage is available');
});

test('launcher code is generic; factual values come only from the package query config', () => {
  const root = path.resolve(here, '../..');
  const host = readFileSync(path.join(root, 'app/src/main/assets/ruffle/host.html'), 'utf8');
  assert.match(host, /params\.get\("touchConfig"\)/);
  assert.match(host, /ChildhoodTouchGestures\.attach/);
  assert.match(host, /config: JSON\.parse\(touchConfig\)/);
  assert.doesNotMatch(host, /touchProfile/);
  assert.match(host, /touch-action: none/);
  const js = readFileSync(path.join(root, 'app/src/main/assets/ruffle/touch-gestures.js'), 'utf8');
  assert.match(js, /function normalizeConfig/);
  assert.doesNotMatch(js, /tap-swipe-arrows-v1|Gold\s*Miner|playfieldTop|255,\s*208,\s*52|\/\s*:\s*stick/i);
  const activity = readFileSync(path.join(root, 'app/src/main/java/com/childhoodsave/app/GameActivity.kt'), 'utf8');
  assert.match(activity, /optJSONObject\("touch"\)/);
  assert.match(activity, /appendQueryParameter\("touchConfig", touchConfig\)/);
  assert.doesNotMatch(activity, /touchProfile|appendQueryParameter\("touchConfig", manifest/);
});
