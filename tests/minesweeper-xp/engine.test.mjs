import test from 'node:test';
import assert from 'node:assert/strict';
import {
  DIFFICULTIES, LegacyRandom, MinesweeperEngine, MAX_TIME,
  clampCustomConfig, maxMinesFor, seedFromClock
} from '../../games-src/minesweeper-xp/game/engine.js';

function fixture(width, height, mines, seed = 1) {
  const g = new MinesweeperEngine({ width, height, mines: mines.length, random: new LegacyRandom(seed) });
  g.loadFixtureMines(mines.map(([r, c]) => r * width + c));
  return g;
}
const idx = (g, r, c) => r * g.width + c;

test('XP difficulty presets and custom limits match the locked executable', () => {
  assert.deepEqual(DIFFICULTIES.map((d) => [d.label, d.width, d.height, d.mines]), [
    ['初级', 9, 9, 10], ['中级', 16, 16, 40], ['高级', 30, 16, 99]
  ]);
  assert.equal(maxMinesFor(30, 24), 667);
  assert.deepEqual(clampCustomConfig({ width: 1, height: 99, mines: 1000 }), { width: 9, height: 24, mines: 184 });
  assert.deepEqual(clampCustomConfig({ width: 9, height: 9, mines: 999 }), { width: 9, height: 9, mines: 64 });
  assert.deepEqual(clampCustomConfig({ width: 30, height: 24, mines: 1000 }), { width: 30, height: 24, mines: 667 });
  assert.deepEqual(clampCustomConfig({ width: '', height: 'bad', mines: undefined }), { width: 9, height: 9, mines: 10 });
  assert.equal(maxMinesFor(9, 9), 64);
});

test('legacy srand/rand sequence and 16-bit clock seed are preserved', () => {
  const r = new LegacyRandom(1);
  assert.deepEqual(Array.from({ length: 5 }, () => r.next()), [41, 18467, 6334, 26500, 19169]);
  assert.equal(seedFromClock(0x12345678), 0x5678);
});

test('newGame places exactly the requested number of distinct mines in range', () => {
  const g = new MinesweeperEngine({ width: 30, height: 24, mines: 99, random: new LegacyRandom(7) });
  assert.equal(g.cells.filter((c) => c.mine).length, 99);
  for (const c of g.cells) {
    assert.ok(c.r >= 0 && c.r < 24 && c.c >= 0 && c.c < 30);
    assert.ok(c.adjacent >= 0 && c.adjacent <= 8);
  }
  const before = g.cells.filter((c) => c.mine).map((c) => idx(g, c.r, c.c));
  g.newGame({ width: 30, height: 24, mines: 99 });
  assert.equal(g.time, 0);
  assert.ok(g.status === 'playing' || g.status === 'won');
  assert.equal(g.cells.filter((c) => c.mine).length, 99);
  assert.notDeepEqual(before, g.cells.filter((c) => c.mine).map((c) => idx(g, c.r, c.c)));
});

test('a first-click mine moves to the first non-mine in the observed upper-left scan', () => {
  const g = fixture(9, 9, [[0, 0], [8, 8], [8, 7]]);
  const res = g.reveal(0, 0);
  assert.equal(res.type, 'reveal');
  assert.equal(g.cell(0, 0).mine, false);
  assert.equal(g.cell(0, 1).mine, true);
  assert.equal(g.cells.filter((c) => c.mine).length, 3);
  assert.equal(g.cell(0, 0).revealed, true);
  assert.equal(g.cell(0, 0).adjacent, 1);
  assert.equal(g.started, true);
  assert.equal(g.time, 1);
  assert.equal(g.revealedCount, 1, 'a first click on a former mine need not open blank area');
});

test('a safe first click is revealed normally and may be a number rather than a blank', () => {
  const g = fixture(9, 9, [[0, 0]]);
  const res = g.reveal(0, 1);
  assert.equal(res.type, 'reveal');
  assert.equal(res.firstReveal, true);
  assert.equal(g.cell(0, 1).revealed, true);
  assert.equal(g.cell(0, 1).adjacent, 1);
  assert.equal(g.cell(0, 2).revealed, false);
  assert.equal(g.revealedCount, 1);
  assert.equal(g.time, 1);
});

test('at maximum custom density an all-mine relocation area makes a first mine click a no-op', () => {
  const mines = [];
  for (let r = 0; r < 8; r++) for (let c = 0; c < 8; c++) mines.push([r, c]);
  const g = fixture(9, 9, mines);
  const res = g.reveal(0, 0);
  assert.deepEqual(res, { type: 'noop', reason: 'first-click-relocation-full' });
  assert.equal(g.status, 'playing');
  assert.equal(g.started, false);
  assert.equal(g.time, 0);
  assert.equal(g.revealedCount, 0);
  assert.equal(g.cell(0, 0).mine, true);
});

test('flood fill reveals connected zeros and their numbered border without revealing mines', () => {
  const g = fixture(9, 9, [[0, 0], [8, 8], [4, 4]]);
  g.reveal(8, 0);
  assert.ok(g.status === 'playing' || g.status === 'won');
  assert.equal(g.cell(8, 0).revealed, true);
  assert.ok(g.revealedCount > 3);
  for (const c of g.cells) {
    if (c.mine) assert.equal(c.revealed, false);
    if (c.revealed && c.adjacent === 0) {
      for (let dr = -1; dr <= 1; dr++) for (let dc = -1; dc <= 1; dc++) {
        if ((dr || dc) && g.valid(c.r + dr, c.c + dc)) assert.equal(g.cell(c.r + dr, c.c + dc).revealed, true);
      }
    }
  }
});

test('flag/question cycle, flag blocking and question reveal', () => {
  const g = fixture(9, 9, [[8, 8]]);
  assert.equal(g.cycleMark(0, 0, false).after, 'flag');
  assert.equal(g.remainingMines, 0);
  assert.equal(g.reveal(0, 0).type, 'noop');
  assert.equal(g.cell(0, 0).revealed, false);
  assert.equal(g.cycleMark(0, 0, false).after, 'none');
  assert.equal(g.remainingMines, 1);
  assert.equal(g.cycleMark(0, 0, true).after, 'flag');
  assert.equal(g.cycleMark(0, 0, true).after, 'question');
  assert.equal(g.remainingMines, 1);
  const res = g.reveal(0, 0);
  assert.ok(res.type === 'reveal' || res.type === 'win');
  assert.equal(g.cell(0, 0).mark, 'none');
  assert.equal(g.started, true);
});

test('timer starts at 1 on the first safe reveal, not on a flag, and caps at 999', () => {
  const g = fixture(9, 9, [[8, 8]]);
  g.cycleMark(0, 0, false);
  assert.equal(g.started, false);
  assert.equal(g.time, 0);
  assert.equal(g.timerRunning, false);
  g.reveal(1, 0);
  assert.equal(g.started, true);
  assert.equal(g.time, 1);
  assert.equal(g.timerRunning, true);
  g.setPaused(true);
  assert.equal(g.tick(), false);
  assert.equal(g.time, 1);
  assert.equal(g.reveal(2, 0).type, 'noop', 'paused input is ignored');
  g.setPaused(false);
  let increments = 0;
  while (g.tick()) increments++;
  assert.equal(g.time, MAX_TIME);
  assert.equal(g.timerRunning, false);
  assert.equal(g.tick(), false);
  assert.equal(increments, 998);
});

test('revealing a mine loses, stops the timer and exposes other unflagged mines', () => {
  const g = fixture(9, 9, [[0, 0], [8, 8], [7, 8]]);
  g.reveal(0, 1);
  assert.equal(g.status, 'playing');
  const mineIndex = idx(g, 0, 0);
  g.cycleMark(8, 8, false); // correctly flagged mine, not on clicked cell
  const res = g.reveal(0, 0);
  assert.equal(res.type, 'lose');
  assert.equal(g.status, 'lost');
  assert.equal(g.timerRunning, false);
  assert.equal(g.explodedIndex, mineIndex);
  assert.equal(g.cell(0, 0).exploded, true);
  assert.equal(g.cell(0, 0).revealed, true);
  assert.equal(g.cell(7, 8).revealed, true);
  assert.equal(g.cell(8, 8).mark, 'flag', 'already flagged mine remains flagged');
  assert.equal(g.tick(), false);
});

test('winning requires every safe square, auto-flags mines and stops the clock', () => {
  const g = fixture(2, 2, [[1, 1]]);
  assert.equal(g.reveal(0, 0).type, 'reveal');
  assert.equal(g.reveal(0, 1).type, 'reveal');
  const res = g.reveal(1, 0);
  assert.equal(res.type, 'win');
  assert.equal(g.status, 'won');
  assert.equal(g.timerRunning, false);
  assert.equal(g.flagCount, 1);
  assert.equal(g.remainingMines, 0);
  assert.equal(g.cell(1, 1).mark, 'flag');
  assert.equal(g.tick(), false);
});

test('chord with matching flags opens only the remaining neighbours', () => {
  const g = fixture(9, 9, [[3, 3]]);
  g.reveal(4, 4);
  assert.equal(g.cell(4, 4).adjacent, 1);
  g.cycleMark(3, 3, false);
  const before = g.revealedCount;
  const res = g.chord(4, 4);
  assert.ok(res.type === 'chord' || res.type === 'win');
  if (res.type === 'chord') assert.equal(res.matched, true);
  assert.ok(g.revealedCount > before);
  assert.equal(g.cell(3, 4).revealed, true);
  assert.equal(g.cell(4, 5).revealed, true);
  assert.equal(g.cell(3, 3).mark, 'flag');
  assert.ok(g.status === 'playing' || g.status === 'won');
});

test('chord with mismatched flag count is only a preview/no-op', () => {
  const g = fixture(9, 9, [[3, 3]]);
  g.reveal(4, 4);
  const before = g.revealedCount;
  const res = g.chord(4, 4);
  assert.equal(res.type, 'chord-mismatch');
  assert.equal(g.status, 'playing');
  assert.equal(g.revealedCount, before);
  assert.equal(g.cell(3, 4).revealed, false);
  assert.equal(g.cell(4, 5).revealed, false);
});

test('a wrong flag whose count happens to match causes the original chord loss', () => {
  const g = fixture(9, 9, [[3, 3]]);
  g.reveal(4, 4);
  g.cycleMark(4, 5, false); // safe neighbour wrongly flagged
  const res = g.chord(4, 4);
  assert.equal(res.type, 'lose');
  assert.equal(res.viaChord, true);
  assert.deepEqual(res.mine, { r: 3, c: 3 });
  assert.equal(g.status, 'lost');
  assert.equal(g.explodedIndex, idx(g, 3, 3));
  assert.equal(g.cell(4, 5).mark, 'flag');
  assert.equal(g.cell(4, 5).revealed, false);
});

test('question-marked cells do not count as flags for chords but can be revealed by one', () => {
  const g = fixture(9, 9, [[3, 3]]);
  g.reveal(4, 4);
  g.cycleMark(3, 3, true);
  g.cycleMark(3, 3, true);
  assert.equal(g.cell(3, 3).mark, 'question');
  assert.equal(g.chord(4, 4).type, 'chord-mismatch');
  // Put a real flag on the mine, then chord reveals the remaining question mark only if safe.
  g.cycleMark(3, 3, true); // back to none
  g.cycleMark(3, 3, true); // flag
  g.cycleMark(4, 5, true); // flag
  g.cycleMark(4, 5, true); // question on a safe cell
  const res = g.chord(4, 4);
  assert.ok(res.type === 'chord' || res.type === 'win');
  assert.equal(g.cell(4, 5).revealed, true);
  assert.equal(g.cell(4, 5).mark, 'none');
});
