import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { STAGE_WIDTH, STAGE_HEIGHT, fitStageScale } from '../../games-src/beijing-fushengji/game/render-scale.js';

test('Beijing uses one fixed portrait stage and uniform scale on every viewport ratio', () => {
  assert.equal(STAGE_WIDTH, 390);
  assert.equal(STAGE_HEIGHT, 844);
  for (const [w, h] of [[390, 844], [360, 640], [412, 915], [800, 1280], [1280, 800], [1024, 768], [2560, 1600]]) {
    const s = fitStageScale(w, h);
    assert.ok(s > 0 && s <= w / STAGE_WIDTH + 1e-12 && s <= h / STAGE_HEIGHT + 1e-12, `${w}x${h}`);
    assert.ok(Math.abs(STAGE_WIDTH * s / (STAGE_HEIGHT * s) - STAGE_WIDTH / STAGE_HEIGHT) < 1e-12);
    const limiting = Math.min(w / STAGE_WIDTH, h / STAGE_HEIGHT);
    assert.ok(Math.abs(s - limiting) < 1e-12, `${w}x${h}: must fit by the limiting axis`);
  }
  assert.equal(fitStageScale(0, 0), 0);
});

test('Beijing manifest carries the accepted formal version and matching latest changelog', () => {
  const manifest = JSON.parse(readFileSync(new URL('../../games-src/beijing-fushengji/manifest.json', import.meta.url), 'utf8'));
  assert.equal(manifest.version, '1.0.2');
  assert.equal(manifest.versionCode, 10002);
  assert.equal(manifest.changelog[0].version, manifest.version);
  assert.equal(manifest.changelog[0].versionCode, manifest.versionCode);
  assert.equal(manifest.changelog[0].changes.zh.length, 1);
  assert.equal(manifest.changelog[0].changes.en.length, 1);
});
