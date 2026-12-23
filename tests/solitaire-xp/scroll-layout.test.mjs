import test from 'node:test';
import assert from 'node:assert/strict';
import {
  REF, TABLEAU_GAP, FACE_STEP, DOWN_STEP, SCROLL_MARGIN, DROP_SNAP_PX, cardFaceFile,
  columnBottomRef, tableauMetrics, scrollLimitRef, clampScrollValue, tableGeometry, scrollLimitPx,
} from '../../games-src/solitaire-xp/game/layout.js';
import { existsSync, readFileSync } from 'node:fs';

const pile = (down, up) => [
  ...Array.from({ length: down }, () => ({ faceUp: false })),
  ...Array.from({ length: up }, () => ({ faceUp: true })),
];

test('Solitaire uses its own fixed 27/14 spacing', () => {
  assert.equal(FACE_STEP, 27);
  assert.equal(DOWN_STEP, 14);
  assert.equal(TABLEAU_GAP, 12);
  assert.equal(DROP_SNAP_PX, 12);
  assert.equal(REF.ty, REF.top + REF.ch + TABLEAU_GAP);
  assert.equal(columnBottomRef([{ faceUp: true }]), REF.ty + REF.ch);
  assert.equal(columnBottomRef([{ faceUp: true }, { faceUp: true }]), REF.ty + FACE_STEP + REF.ch);
});

test('a fresh Klondike deal and a column with five face-up cards do not scroll', () => {
  const initial = Array.from({ length: 7 }, (_, col) => pile(col, 1));
  assert.equal(scrollLimitRef(tableauMetrics(initial).bottomRef), 0);
  assert.equal(scrollLimitRef(columnBottomRef(pile(6, 5))), 0);
});

test('deepening one column extends its bottom without changing any spacing', () => {
  const before = tableauMetrics([pile(6, 5), pile(3, 4), ...Array.from({ length: 5 }, (_, i) => pile(i, 2))]);
  const after = tableauMetrics([pile(6, 13), pile(3, 4), ...Array.from({ length: 5 }, (_, i) => pile(i, 2))]);
  for (let up = 1; up <= 13; up++) {
    assert.equal(columnBottomRef(pile(6, up)), REF.ty + 6 * DOWN_STEP + (up - 1) * FACE_STEP + REF.ch);
  }
  assert.equal(after.bottoms[1], before.bottoms[1]);
  assert.equal(after.bottomRef - before.bottomRef, 8 * FACE_STEP);
});

test('the Klondike maximum of six down plus thirteen face-up cards fits by scrolling', () => {
  const bottom = columnBottomRef(pile(6, 13));
  assert.equal(bottom, 666);
  assert.equal(scrollLimitRef(bottom), bottom + SCROLL_MARGIN - REF.h);
  assert.equal(bottom - scrollLimitRef(bottom), REF.h - SCROLL_MARGIN);
});

test('scroll offset clamps continuously to the adaptive tableau range', () => {
  assert.equal(clampScrollValue(-10, 70), 0);
  assert.equal(clampScrollValue(31, 70), 31);
  assert.equal(clampScrollValue(90, 70), 70);
});

test('Solitaire manifest explains one/two-finger scrolling and current rules', () => {
  const manifest = JSON.parse(readFileSync(new URL('../../games-src/solitaire-xp/manifest.json', import.meta.url), 'utf8'));
  assert.equal(manifest.version, '1.0.1');
  assert.equal(manifest.versionCode, 10001);
  assert.equal(manifest.changelog[0].version, manifest.version);
  assert.equal(manifest.changelog[0].versionCode, manifest.versionCode);
  assert.ok(manifest.controls.includes('单指') && manifest.controls.includes('双指') && manifest.controls.includes('自动滚动'));
  const en = manifest.locales.en.controls;
  assert.ok(en.includes('one finger') && en.includes('two fingers') && en.includes('auto-scrolls'));
});

test('zero-based engine card ids map to the original one-based 01..52 face assets', () => {
  assert.equal(cardFaceFile(0), '01.png');
  assert.equal(cardFaceFile(26), '27.png');
  assert.equal(cardFaceFile(51), '52.png');
  for (let id = 0; id < 52; id++) {
    const url = new URL('../../games-src/solitaire-xp/game/assets/cards/' + cardFaceFile(id), import.meta.url);
    assert.ok(existsSync(url), `missing face asset for logical card ${id}`);
  }
  const app = readFileSync(new URL('../../games-src/solitaire-xp/game/app.js', import.meta.url), 'utf8');
  assert.ok(app.includes('cardFaceFile(id)'));
});

test('height-limited phones keep the reference vertical placement', () => {
  const phone = tableGeometry(960, 360);
  assert.ok(Math.abs(phone.s - 360 / REF.h) < 1e-12);
  assert.ok(Math.abs(phone.topY - REF.top * phone.s) < 1e-12);
  assert.ok(Math.abs(phone.tabY - REF.ty * phone.s) < 1e-12);
  const bottom = columnBottomRef(pile(6, 13));
  assert.ok(Math.abs(scrollLimitPx(bottom, phone.s, 360) - scrollLimitRef(bottom) * phone.s) < 1e-9);
});

test('4:3 and square tablets anchor the top row and use their extra height instead of centering blank bands', () => {
  for (const [w, h] of [[1024, 740], [1200, 1200]]) {
    const g = tableGeometry(w, h);
    assert.ok(g.s > 0);
    assert.ok(Math.abs(g.topY - REF.top * g.s) < 1e-12);
    assert.equal(g.visibleBottom, h);
    const oldCenteredTop = (h - REF.h * g.s) / 2 + REF.top * g.s;
    assert.ok(g.topY < oldCenteredTop + 1e-9);
    const bottom = columnBottomRef(pile(6, 13));
    const px = scrollLimitPx(bottom, g.s, h);
    const centeredPx = Math.max(0, (bottom + SCROLL_MARGIN - REF.h) * g.s);
    assert.ok(px < centeredPx, `${w}x${h}: taller tableau should need less scrolling`);
    if (px > 0) assert.ok(Math.abs((bottom * g.s + SCROLL_MARGIN * g.s - px) - h) < 1e-9, 'max scroll aligns deepest card bottom to the table bottom margin');
    else assert.ok(bottom * g.s + SCROLL_MARGIN * g.s <= h, 'a long column fits without scrolling when the viewport is tall enough');
  }
});
