import test from 'node:test';
import assert from 'node:assert/strict';
import { LegacyRandom, MinesweeperEngine, presetConfig, seedFromClock } from '../../games-src/minesweeper-xp/game/engine.js';

// Characterization only: the XP-style rand/rand%n code is intentionally unchanged.
const layouts = [
  { id: 0, name: 'beginner', boards: 1600, highChi2: 145 },
  { id: 1, name: 'intermediate', boards: 1000, highChi2: 370 },
  { id: 2, name: 'expert', boards: 1000, highChi2: 640 },
];

test('bulk mine placement: exact counts, in-range cells, and acceptable cell-frequency chi-square', () => {
  for (const { id, name, boards, highChi2 } of layouts) {
    const cfg = presetConfig(id), cells = cfg.width * cfg.height, freq = Array(cells).fill(0);
    for (let seed = 0; seed < boards; seed++) {
      const g = new MinesweeperEngine({ ...cfg, random: new LegacyRandom(seed) });
      let mines = 0;
      for (const c of g.cells) {
        assert.equal(c.r >= 0 && c.r < cfg.height && c.c >= 0 && c.c < cfg.width, true);
        if (c.mine) { mines++; freq[g.index(c.r, c.c)]++; }
      }
      assert.equal(mines, cfg.mines, name + ' seed ' + seed);
    }
    const expected = boards * cfg.mines / cells;
    const chi = freq.reduce((sum, x) => sum + (x - expected) ** 2 / expected, 0);
    // df=cells-1; generous ~5-sigma guard leaves the original modulo bias intact and avoids flakiness.
    assert.ok(chi < highChi2, `${name} chi-square ${chi.toFixed(2)} exceeded sanity bound ${highChi2}`);
    assert.equal(freq.some(x => x === 0), false, name + ' has never-mined cells');
  }
});

test('duplicate random coordinates consume another draw and do not create duplicate mines', () => {
  const values = [0, 0, 0, 0, 1, 0];
  const fake = { nextBelow() { return values.shift(); } };
  const g = new MinesweeperEngine({ width: 9, height: 9, mines: 2, random: fake });
  assert.equal(g.cells.filter(c => c.mine).length, 2);
  assert.equal(g.cell(0, 0).mine, true);
  assert.equal(g.cell(0, 1).mine, true);
  assert.equal(g.cells.filter(c => c.mine).length, new Set(g.cells.filter(c => c.mine).map(c => g.index(c.r, c.c))).size);
});

test('seedFromClock intentionally keeps 16 low bits: repeating clock values use the same stream', () => {
  const seed = seedFromClock(0xe1234567);
  assert.equal(seed, 17767);
  assert.equal(seedFromClock(0xe1234567 + 65536), seed);
  const a = new LegacyRandom(seed), b = new LegacyRandom(seedFromClock(0xe1234567 + 65536));
  assert.deepEqual(Array.from({ length: 12 }, () => a.next()), Array.from({ length: 12 }, () => b.next()));
});

test('sample of 1000 first-click mines relocates every time and preserves total mine count', () => {
  let moved = 0;
  for (let seed = 0; seed < 1000; seed++) {
    const g = new MinesweeperEngine({ width: 9, height: 9, mines: 10, random: new LegacyRandom(seed) });
    const target = g.cells.find(c => c.mine);
    const result = g.reveal(target.r, target.c);
    assert.equal(result.type, 'reveal');
    assert.equal(g.cell(target.r, target.c).mine, false);
    assert.equal(g.cells.filter(c => c.mine).length, 10);
    moved++;
  }
  assert.equal(moved, 1000);
});
