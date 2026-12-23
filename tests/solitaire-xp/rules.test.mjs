import test from 'node:test';
import assert from 'node:assert/strict';
import { SolitaireEngine, seededDeck, SUITS, visibleWasteCount } from '../../games-src/solitaire-xp/game/engine.js';

const card = (id, suit, rank, faceUp = true) => ({ id, suit, rank, faceUp });
const all = g => [...g.stock, ...g.waste, ...g.foundations.flat(), ...g.tableau.flat()];

test('52 unique cards are dealt into piles 1..7 with 24 stock', () => {
  for (const drawCount of [1, 3]) {
    const g = new SolitaireEngine({ drawCount });
    assert.equal(all(g).length, 52);
    assert.equal(new Set(all(g).map(c => c.id)).size, 52);
    assert.deepEqual(g.tableau.map(p => p.length), [1, 2, 3, 4, 5, 6, 7]);
    assert.equal(g.stock.length, 24);
    assert.equal(g.tableau.every(p => p.at(-1).faceUp && p.slice(0, -1).every(c => !c.faceUp)), true);
  }
});

test('seeded deals are repeatable and do not mutate the previous game', () => {
  assert.deepEqual(seededDeck(12345), seededDeck(12345));
  assert.notDeepEqual(seededDeck(12345), seededDeck(12346));
});

test('draw one and draw three reveal the right cards and undo restores state', () => {
  for (const n of [1, 3]) {
    const g = new SolitaireEngine({ drawCount: n });
    const before = JSON.stringify(g.snapshot());
    g.draw();
    assert.equal(g.waste.length, n);
    assert.equal(g.stock.length, 24 - n);
    assert.equal(g.undo(), true);
    assert.equal(JSON.stringify(g.snapshot()), before);
    assert.equal(g.stock.length, 24);
  }
});

test('standard draw-one recycles: first pass free, second costs 100 and never goes below zero', () => {
  const g = new SolitaireEngine({ drawCount: 1, scoring: 'standard' });
  g.stock = []; g.waste = [card(1, 0, 0)]; g.score = 50;
  g.draw(); // recycle #1: free
  assert.equal(g.passes, 1); assert.equal(g.score, 50); assert.equal(g.stock.length, 1);
  g.draw(); // reveal it again
  g.draw(); // recycle #2: -100 clamped to zero
  assert.equal(g.passes, 2); assert.equal(g.score, 0); assert.equal(g.stock.length, 1);
});

test('standard draw-three has three free passes and charges 20 from the fourth', () => {
  const g = new SolitaireEngine({ drawCount: 3, scoring: 'standard' });
  g.stock = []; g.waste = [card(1, 0, 0)]; g.score = 100;
  for (let pass = 1; pass <= 4; pass++) {
    g.draw(); assert.equal(g.passes, pass); assert.equal(g.score, pass <= 3 ? 100 : 80); g.draw();
  }
});

test('Vegas: -52 deal cost, limited passes and +5/-5 foundation movement', () => {
  const g = new SolitaireEngine({ drawCount: 1, scoring: 'vegas' });
  assert.equal(g.score, -52); g.stock = []; g.waste = [card(1, 0, 0)];
  g.draw(); assert.equal(g.passes, 1); g.draw();
  assert.equal(g.draw(), false); // second recycle forbidden
  g.tableau[0] = [card(2, 0, 0)]; g.foundations = [[], [], [], []];
  assert.equal(g.toFoundation('tableau', 0, 0), true); assert.equal(g.score, -47);
  g.tableau[1] = [card(9, 1, 1)]; // red 2 is a legal tableau destination for black ace
  assert.equal(g.foundationToTableau(0, 1), true); assert.equal(g.score, -52);
  assert.equal(g.foundationToTableau(0, 1), false);
});

test('tableau moves enforce descending alternating colours, kings-only empty columns and undo', () => {
  const g = new SolitaireEngine({ scoring: 'standard' });
  g.stock = []; g.tableau = [[card(1,0,0,false),card(2,2,5)], [card(8,3,5)], [], [], [], [], []];
  g.foundations = [[], [], [], []]; g.score = 0;
  assert.equal(g.moveTableau(0, 1, 1), false, 'red 6 cannot go on black 6');
  g.tableau[1] = [card(3,3,6)]; // black 7
  const before = JSON.stringify(g.snapshot());
  assert.equal(g.moveTableau(0, 1, 1), true);
  assert.equal(g.tableau[1].length, 2); assert.equal(g.tableau[0].length, 1);
  assert.equal(g.tableau[0][0].faceUp, true); assert.equal(g.score, 5);
  g.undo(); assert.equal(JSON.stringify(g.snapshot()), before);
  g.tableau[1] = []; assert.equal(g.moveTableau(0, 1, 1), false, 'six cannot start empty column');
});

test('foundation only accepts the exposed top card and pays standard points', () => {
  const g = new SolitaireEngine({ scoring: 'standard' });
  g.stock = []; g.foundations = [[], [], [], []]; g.score = 0;
  g.tableau = [[card(1,0,0,false),card(2,3,0,true)], [card(3,2,0,true)], [], [], [], [], []];
  assert.equal(g.toFoundation('tableau', 3, 0), true);
  assert.equal(g.foundations[3].length, 1); assert.equal(g.score, 15);
  assert.equal(g.tableau[0][0].faceUp, true);
  assert.equal(g.toFoundation('tableau', 2, 1), true); assert.equal(g.score, 25);
  assert.equal(g.undo(), true); assert.equal(g.undo(), true); assert.equal(g.score, 0);
});

test('any ace can start any empty foundation, which then locks to that ace suit', () => {
  for (let slot = 0; slot < 4; slot++) {
    const g = new SolitaireEngine({ scoring: 'standard' });
    g.stock = []; g.waste = []; g.score = 0; g.foundations = [[], [], [], []];
    g.tableau = [[card(26, 2, 0)], [], [], [], [], [], []]; // ace of hearts
    assert.equal(g.toFoundation('tableau', slot, 0), true, `heart ace on empty slot ${slot}`);
    assert.equal(g.foundations[slot].length, 1);
    assert.equal(g.foundations[slot][0].suit, 2);
    assert.equal(g.score, 10);
  }
  const g = new SolitaireEngine({ scoring: 'standard' });
  g.stock = []; g.waste = []; g.score = 0; g.foundations = [[], [], [], []];
  g.tableau = [[card(26, 2, 0)], [], [], [], [], [], []]; // ace of hearts into the rightmost slot
  assert.equal(g.toFoundation('tableau', 3, 0), true);
  g.waste = [card(39, 3, 0)]; // ace of spades cannot change the locked foundation suit
  assert.equal(g.toFoundation('waste', 3), false);
  g.waste = [card(14, 1, 1)]; // a diamond two is not a heart two
  assert.equal(g.toFoundation('waste', 3), false);
  g.waste = [card(27, 2, 1)]; // heart two continues the heart foundation
  assert.equal(g.toFoundation('waste', 3), true);
  assert.deepEqual(g.foundations[3].map(c => [c.suit, c.rank]), [[2, 0], [2, 1]]);
  g.waste = [card(15, 1, 2)]; // non-ace cannot start one of the other empty slots
  assert.equal(g.toFoundation('waste', 0), false);
});

test('side-effect-free drop checks agree with the real move methods', () => {
  const g = new SolitaireEngine({ scoring: 'standard' });
  g.stock = []; g.waste = [card(26, 2, 0)];
  g.foundations = [[], [], [], []];
  g.tableau = [[card(1, 3, 4)], [card(2, 2, 5)], [card(3, 3, 1)], [], [], [], []];
  const before = JSON.stringify(g.snapshot());
  assert.equal(g.canToFoundation('waste', 3), true);
  assert.equal(g.canToFoundation('waste', 0), true);
  assert.equal(g.canToFoundation('tableau', 0, 0), false);
  assert.equal(g.canWasteToTableau(2), true);
  assert.equal(g.canWasteToTableau(1), false);
  assert.equal(g.canMoveTableau(0, 0, 1), true);
  assert.equal(g.canMoveTableau(0, 0, 2), false);
  assert.equal(g.canFoundationToTableau(0, 2), false);
  assert.equal(JSON.stringify(g.snapshot()), before, 'checks must not mutate the game');
  assert.equal(g.toFoundation('waste', 0), true);
  assert.equal(g.canWasteToTableau(2), false);
  assert.equal(g.canFoundationToTableau(0, 2), true);
  assert.equal(g.foundationToTableau(0, 2), true);
});

test('foundation to tableau charges standard/Vegas and rejects illegal destination', () => {
  const g = new SolitaireEngine({ scoring: 'standard' });
  g.stock = []; g.foundations = [[card(1,0,0)],[],[],[]]; g.tableau = [[],[card(9,1,1)],[],[],[],[],[]]; g.score = 10;
  assert.equal(g.foundationToTableau(0, 0), false, 'ace cannot start empty tableau column');
  assert.equal(g.foundationToTableau(0, 1), true, 'black ace can return onto red two');
  assert.equal(g.score, 0); assert.equal(g.foundationToTableau(0, 1), false, 'empty foundation');
});

test('timed standard deducts 2 per ten seconds and victory awards 700000/seconds with 30s floor', () => {
  const g = new SolitaireEngine({ scoring: 'standard', timed: true }); g.score = 100;
  for (let i = 0; i < 9; i++) g.tick(); assert.equal(g.score, 100);
  g.tick(); assert.equal(g.score, 98); g.tick(); assert.equal(g.score, 98);
  g.foundations = Array.from({ length: 4 }, (_, s) => Array.from({ length: 13 }, (_, r) => card(s * 13 + r, s, r)));
  g.time = 29; assert.equal(g.checkWin(), true); assert.equal(g.bonus, 23333); assert.equal(g.score, 98 + 23333);
  const h = new SolitaireEngine({ scoring: 'standard', timed: true });
  h.foundations = Array.from({ length: 4 }, (_, s) => Array.from({ length: 13 }, (_, r) => card(s * 13 + r, s, r)));
  h.time = 60; h.checkWin(); assert.equal(h.bonus, 11666);
});

test('non-timed standard and no-score mode do not charge the clock or victory bonus', () => {
  for (const scoring of ['standard', 'none']) {
    const g = new SolitaireEngine({ scoring, timed: false }); g.tick(); assert.equal(g.time, 1); assert.equal(g.score, 0);
  }
});

test('drawn waste cards remember their draw-batch fan slot; recycling clears it and undo restores it', () => {
  for (const drawCount of [1, 3]) {
    const g = new SolitaireEngine({ drawCount });
    const before = JSON.stringify(g.snapshot());
    g.draw();
    if (drawCount === 3) assert.deepEqual(g.waste.map(c => c.wasteSlot), [0, 1, 2]);
    else assert.equal(g.waste.every(c => !Object.hasOwn(c, 'wasteSlot')), true);
    assert.equal(g.undo(), true);
    assert.equal(JSON.stringify(g.snapshot()), before);
  }
  const g = new SolitaireEngine({ drawCount: 3 });
  for (let i = 0; i < 8; i++) g.draw();
  assert.equal(g.stock.length, 0); assert.equal(g.waste.length, 24);
  assert.deepEqual(g.waste.slice(-3).map(c => c.wasteSlot), [0, 1, 2]);
  const beforeRecycle = JSON.stringify(g.snapshot());
  assert.equal(g.draw(), true);
  assert.equal(g.stock.length, 24); assert.equal(g.waste.length, 0);
  assert.equal(g.stock.every(c => !Object.hasOwn(c, 'wasteSlot')), true);
  assert.equal(g.undo(), true);
  assert.equal(JSON.stringify(g.snapshot()), beforeRecycle);
  assert.deepEqual(g.waste.slice(-3).map(c => c.wasteSlot), [0, 1, 2]);
});

test('visible waste fan is one card in draw-one and only the current batch in draw-three', () => {
  const one = new SolitaireEngine({ drawCount: 1 });
  assert.equal(visibleWasteCount(1, one.waste), 0);
  for (let draw = 1; draw <= 6; draw++) {
    one.draw();
    assert.equal(one.waste.length, draw);
    assert.equal(visibleWasteCount(1, one.waste), 1);
    assert.equal(one.waste.every(c => !Object.hasOwn(c, 'wasteSlot')), true);
  }
  const three = new SolitaireEngine({ drawCount: 3 });
  assert.equal(visibleWasteCount(3, three.waste), 0);
  three.draw();
  assert.equal(visibleWasteCount(3, three.waste), 3);
  // Removing the top card leaves the rest of this draw batch visible (slots 0..1).
  three.waste.pop();
  assert.equal(visibleWasteCount(3, three.waste), 2);
  three.waste.pop();
  assert.equal(visibleWasteCount(3, three.waste), 1);
  assert.equal(visibleWasteCount(3, []), 0);
});
