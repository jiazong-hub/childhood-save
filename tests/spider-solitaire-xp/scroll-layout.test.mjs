import test from 'node:test';
import assert from 'node:assert/strict';
import {
  REF, FACE_STEP, DOWN_STEP, HUD_TOP, SCROLL_MARGIN, COMPLETED_LEFT_MARGIN, STOCK_RIGHT_MARGIN, COMPLETED_STEP, STOCK_FAN_STEP, STOCK_MAX_LAYERS, COLUMN_SNAP_PX,
  columnBottomRef, tableauMetrics, scrollLimitRef, clampScrollValue, hudAnchors,
} from '../../games-src/spider-solitaire-xp/game/layout.js';
import { readFileSync } from 'node:fs';

const pile = (down, up) => [
  ...Array.from({ length: down }, () => ({ faceUp: false })),
  ...Array.from({ length: up }, () => ({ faceUp: true })),
];

test('face-up and face-down spacing are fixed constants', () => {
  assert.equal(FACE_STEP, 24);
  assert.equal(DOWN_STEP, 7);
  assert.equal(columnBottomRef([{ faceUp: true }]), REF.y + REF.ch);
  assert.equal(columnBottomRef([{ faceUp: true }, { faceUp: true }]), REF.y + FACE_STEP + REF.ch);
});

test('an ordinary column and the initial deal do not enable scrolling', () => {
  assert.equal(scrollLimitRef(columnBottomRef(pile(5, 1))), 0);
  assert.equal(scrollLimitRef(columnBottomRef(pile(5, 10))), 0);
  // The readable card can touch the HUD line before scrolling is needed; the
  // four-unit margin is what first creates a small scroll range.
  assert.equal(scrollLimitRef(columnBottomRef(pile(5, 11))), SCROLL_MARGIN);
});

test('long columns extend downward without changing the spacing', () => {
  for (let up = 1; up <= 40; up++) {
    const bottom = columnBottomRef(pile(5, up));
    assert.equal(bottom, REF.y + 5 * DOWN_STEP + (up - 1) * FACE_STEP + REF.ch);
  }
});

test('only the column that grows changes its bottom; other columns stay put', () => {
  const before = tableauMetrics([pile(5, 13), pile(4, 2), ...Array.from({ length: 8 }, () => pile(5, 1))]);
  const shortBefore = before.bottoms[1];
  const after = tableauMetrics([pile(5, 20), pile(4, 2), ...Array.from({ length: 8 }, () => pile(5, 1))]);
  assert.ok(after.bottomRef > before.bottomRef);
  assert.equal(after.bottoms[1], shortBefore);
  assert.equal(after.bottoms[0] - before.bottoms[0], 7 * FACE_STEP);
});

test('scroll limit lets the deepest card rise above the fixed HUD with a margin', () => {
  const bottom = columnBottomRef(pile(5, 20));
  assert.equal(HUD_TOP, 408);
  assert.equal(scrollLimitRef(bottom), bottom + SCROLL_MARGIN - HUD_TOP);
  // At maximum scroll the deepest card ends at HUD_TOP - SCROLL_MARGIN.
  assert.equal(bottom - scrollLimitRef(bottom), HUD_TOP - SCROLL_MARGIN);
});

test('scroll offset is clamped to the adaptive content range', () => {
  assert.equal(clampScrollValue(-20, 80), 0);
  assert.equal(clampScrollValue(35, 80), 35);
  assert.equal(clampScrollValue(120, 80), 80);
});

test('completed piles and stock anchor to the real viewport edges and use the spare width', () => {
  const s = 0.75;
  const narrow = hudAnchors(1060 * s, s);
  const wide = hudAnchors(1300 * s, s);
  assert.equal(COMPLETED_LEFT_MARGIN, 48);
  assert.equal(STOCK_RIGHT_MARGIN, 48);
  assert.equal(narrow.completedLeft, 48 * s);
  assert.equal(wide.completedLeft, 48 * s);
  assert.equal(narrow.stockLeft, (1060 - 48 - REF.cw - (STOCK_MAX_LAYERS - 1) * STOCK_FAN_STEP) * s);
  assert.equal(wide.stockLeft - narrow.stockLeft, 240 * s);
  assert.equal(wide.stockLeft + (STOCK_MAX_LAYERS - 1) * STOCK_FAN_STEP * s + REF.cw * s, 1300 * s - 48 * s);
  assert.ok(48 + 7 * COMPLETED_STEP + REF.cw < REF.scoreX);
});

test('Spider uses its own horizontal-only touch snap distance', () => {
  assert.equal(COLUMN_SNAP_PX, 10);
});

test('manifest instructions describe the new scroll gestures and no longer advertise removed helpers', () => {
  const manifest = JSON.parse(readFileSync(new URL('../../games-src/spider-solitaire-xp/manifest.json', import.meta.url), 'utf8'));
  assert.equal(manifest.version, '1.0.0');
  assert.equal(manifest.versionCode, 10000);
  for (const text of [manifest.intro, manifest.controls, ...manifest.highlights]) assert.ok(!text.includes('长按'));
  assert.ok(manifest.controls.includes('单指') && manifest.controls.includes('双指') && manifest.controls.includes('自动滚动'));
  const en = manifest.locales.en;
  assert.ok(!en.intro.includes('long-press') && !en.highlights.join(' ').toLowerCase().includes('long-press'));
  assert.ok(en.controls.includes('one finger') && en.controls.includes('two fingers') && en.controls.includes('auto-scrolls'));
});
