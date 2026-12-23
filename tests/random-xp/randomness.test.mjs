import test from 'node:test';
import assert from 'node:assert/strict';
import { UniformRandom } from '../../games-src/solitaire-xp/game/random.js';
import { seededDeck, SolitaireEngine } from '../../games-src/solitaire-xp/game/engine.js';
import { makeDeck, SpiderEngine } from '../../games-src/spider-solitaire-xp/game/engine.js';

// Bounded draws must use the whole accepted range and show no obvious modulo bias.
test('unbiased bounded generator: 120k d6 rolls pass chi-square and respect bounds', () => {
  const r = new UniformRandom(0x12345678), counts = Array(6).fill(0), N = 120000;
  for (let i = 0; i < N; i++) { const v = r.intBelow(6); assert.equal(Number.isInteger(v) && v >= 0 && v < 6, true); counts[v]++; }
  const expected = N / 6, chi = counts.reduce((s, x) => s + (x - expected) ** 2 / expected, 0);
  assert.ok(chi < 25, 'df=5 chi-square too large: ' + chi + ' counts=' + counts);
});

test('seed 0 is valid and seeds 0 and 1 do not collide', () => {
  for (const make of [seededDeck, makeDeck]) {
    const a = make(0).map(c => c.id), b = make(1).map(c => c.id);
    assert.notDeepEqual(a, b);
    assert.equal(new Set(a).size, a.length);
    assert.equal(new Set(b).size, b.length);
  }
  assert.notDeepEqual(Array.from({ length: 8 }, () => new UniformRandom(0).nextUint32()), Array.from({ length: 8 }, () => new UniformRandom(1).nextUint32()));
});

test('numeric seeds are reproducible; production seeds do not repeat in 200 fresh instances', () => {
  assert.deepEqual(seededDeck(20261222).map(c => c.id), seededDeck(20261222).map(c => c.id));
  assert.deepEqual(makeDeck(4, 20261222).map(c => c.id), makeDeck(4, 20261222).map(c => c.id));
  const fingerprints = new Set();
  for (let i = 0; i < 200; i++) {
    const g = new SolitaireEngine(); fingerprints.add(g.stock.map(c => c.id).join(','));
  }
  assert.equal(fingerprints.size, 200);
});

test('Solitaire 52-card shuffled order is a permutation and first-card positions are uniform', () => {
  const N = 52000, counts = Array(52).fill(0);
  for (let k = 0; k < N; k++) {
    const d = seededDeck(900000 + k); assert.equal(d.length, 52);
    assert.equal(new Set(d.map(c => c.id)).size, 52);
    counts[d[51].id]++;
  }
  const expected = N / 52, chi = counts.reduce((s, x) => s + (x - expected) ** 2 / expected, 0);
  assert.ok(chi < 120, 'Solitaire position chi-square: ' + chi);
});

test('Spider 104-card Fisher–Yates shuffle preserves both copies and first-card positions are uniform', () => {
  const N = 41600, counts = Array(104).fill(0), kinds = Array(105).fill(0);
  for (let k = 0; k < N; k++) {
    const d = makeDeck(4, 500000 + k); assert.equal(d.length, 104);
    assert.equal(new Set(d.map(c => c.id)).size, 104);
    for (const c of d) kinds[c.kind]++;
    counts[d[103].id]++;
  }
  for (let kind = 1; kind <= 52; kind++) assert.equal(kinds[kind], N * 2);
  const expected = N / 104, chi = counts.reduce((s, x) => s + (x - expected) ** 2 / expected, 0);
  assert.ok(chi < 180, 'Spider position chi-square: ' + chi);
});

test('one shuffle at newGame: subsequent draw/deal only consumes the predetermined tail order', () => {
  const s = new SolitaireEngine(); s.newGame(314159);
  const originalStock = s.stock.map(c => c.id), before = JSON.stringify(s.snapshot());
  s.draw(); assert.deepEqual(s.stock.map(c => c.id), originalStock.slice(0, -1));
  assert.deepEqual(s.waste.map(c => c.id), originalStock.slice(-1)); s.undo(); assert.equal(JSON.stringify(s.snapshot()), before);
  const sp = new SpiderEngine({ suits: 4 }); sp.newGame({ suits: 4, seed: 314159 });
  const stock = sp.stock.map(c => c.id); sp.deal();
  assert.deepEqual(sp.stock.map(c => c.id), stock.slice(0, -10));
  for (let col = 0; col < 10; col++) assert.equal(sp.tableau[col].at(-1).id, stock[stock.length - 1 - col]);
  assert.equal(sp.undo(), true); assert.deepEqual(sp.stock.map(c => c.id), stock);
});
