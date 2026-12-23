import test from 'node:test';
import assert from 'node:assert/strict';
import { SpiderEngine, makeDeck, DIFFICULTY } from '../../games-src/spider-solitaire-xp/game/engine.js';
const c=(id,suit,rank,faceUp=true)=>({id,kind:suit*13+rank+1,suit,rank,faceUp});
const cardsOf=g=>[...g.stock,...g.tableau.flat()];

test('three difficulties deal two complete decks into 10 columns and 50 stock',()=>{
  for(const suits of [1,2,4]){
    const g=new SpiderEngine({suits});
    assert.equal(cardsOf(g).length,104);assert.equal(new Set(cardsOf(g).map(x=>x.id)).size,104);
    assert.deepEqual(g.tableau.map(p=>p.length),[6,6,6,6,5,5,5,5,5,5]);
    assert.equal(g.stock.length,50);assert.equal(g.status,'playing');assert.equal(g.score,500);
    const counts={};for(const x of cardsOf(g))counts[x.suit]=(counts[x.suit]||0)+1;
    const expected={1:{3:104},2:{3:52,2:52},4:{3:26,2:26,1:26,0:26}}[suits];
    assert.deepEqual(counts,expected);
    for(const s of new Set(cardsOf(g).map(x=>x.suit))){
      const ranks=cardsOf(g).filter(x=>x.suit===s).map(x=>x.rank);
      assert.equal(new Set(ranks).size,13);assert.equal(ranks.filter(r=>r===0).length,expected[s]/13);
    }
    assert.equal(g.tableau.every(p=>p.at(-1).faceUp&&p.slice(0,-1).every(x=>!x.faceUp)),true);
  }
});

test('seeded deck is reproducible and shuffles two copies of every card',()=>{
  const a=makeDeck(4,123),b=makeDeck(4,123);assert.deepEqual(a,b);assert.notDeepEqual(a,makeDeck(4,124));
  const keys=a.map(x=>x.kind);assert.equal(keys.length,104);for(let k=1;k<=52;k++)assert.equal(keys.filter(v=>v===k).length,2);
});

test('only same-suit descending runs move together; single cards may change suit onto next rank',()=>{
  const g=new SpiderEngine({suits:4});g.stock=[];g.tableau=Array.from({length:10},()=>[]);
  g.tableau[0]=[c(1,3,5),c(2,3,4)]; // spades 6,5 descending same suit
  g.tableau[1]=[c(3,2,5)]; // hearts 6 (wrong suit for 5, but legal for single 6)
  assert.equal(g.movable(0,0),true);assert.equal(g.movable(0,1),true);
  g.tableau[0]=[c(1,3,5),c(2,2,4)]; // spades 6, hearts 5: not a same-suit run
  assert.equal(g.movable(0,0),false);assert.equal(g.movable(0,1),true);
  assert.equal(g.move(0,0,1),false);
  g.tableau[0]=[c(1,3,5),c(2,3,4)];g.tableau[1]=[c(3,2,5)]; // hearts 6 target for spades 5? top hearts6 rank5 yes moving spades5 single allowed
  const before=JSON.stringify(g.snapshot());
  assert.equal(g.move(0,1,1),true);assert.equal(g.score,499);assert.equal(g.moves,1);assert.equal(g.tableau[1].length,2);
  assert.equal(g.undo(),true);assert.equal(JSON.stringify(g.snapshot()),before);
});

test('empty columns accept any movable run; mixed-suit face-up sequences split only at a single card',()=>{
  const g=new SpiderEngine({suits:2});g.stock=[];g.tableau=Array.from({length:10},()=>[]);
  g.tableau[0]=[c(1,3,12),c(2,2,1)]; // K spades, 2 hearts (not a run)
  assert.equal(g.movable(0,1),true);assert.equal(g.movable(0,0),false);
  g.tableau[0]=[c(1,3,12),c(2,3,11),c(3,3,10)];
  assert.equal(g.move(0,0,1),true);assert.deepEqual(g.tableau[1].map(x=>x.rank),[12,11,10]);
});

test('canMove is a side-effect-free check for the same rank destination rule',()=>{
  const g=new SpiderEngine({suits:4});g.stock=[];g.tableau=Array.from({length:10},()=>[]);
  g.tableau[0]=[c(1,3,7)];g.tableau[1]=[c(2,0,8)];g.tableau[2]=[c(3,2,9)];g.tableau[3]=[c(4,1,6)];
  const before=JSON.stringify(g.snapshot());
  assert.equal(g.canMove(0,0,1),true);
  assert.equal(g.canMove(0,0,2),false);
  assert.equal(g.canMove(0,0,3),false);
  assert.equal(g.canMove(0,0,0),false);
  assert.equal(g.canMove(0,0,4),true,'a movable run may use an empty column');
  assert.equal(g.canMove(1,0,0),false);
  assert.equal(JSON.stringify(g.snapshot()),before,'the check must not mutate the game');
});

test('completed same-suit K..A runs vanish repeatedly, add 100 each and can be undone',()=>{
  const g=new SpiderEngine({suits:1});g.stock=[];g.tableau=Array.from({length:10},()=>[]);g.completed=0;g.score=500;
  const run=Array.from({length:13},(_,i)=>c(i+1,3,12-i));g.tableau[0]=[...run,...run.map((x,i)=>({...x,id:i+20}))];
  const before=JSON.stringify(g.snapshot());assert.equal(g.checkRuns(),true);assert.equal(g.completed,2);assert.equal(g.score,700);assert.equal(g.tableau[0].length,0);
  // checkRuns is not a recorded user action; record snapshot manually to verify undo payload round-trip.
  g.undoStack.push(JSON.parse(before));assert.equal(g.undo(),true);assert.equal(g.completed,0);assert.equal(g.score,500);assert.equal(g.tableau[0].length,26);
});

test('wrong-suit or wrong-order 13-card tail is not removed; eighth set wins',()=>{
  const g=new SpiderEngine({suits:4});g.stock=[];g.tableau=Array.from({length:10},()=>[]);g.completed=0;g.score=500;
  let run=Array.from({length:13},(_,i)=>c(i+1,3,12-i));run[6]={...run[6],suit:2,kind:2*13+6+1};g.tableau[0]=run;
  assert.equal(g.checkRuns(),false);assert.equal(g.completed,0);assert.equal(g.tableau[0].length,13);
  run=Array.from({length:13},(_,i)=>c(i+1,3,12-i));g.tableau[0]=run;g.completed=7;assert.equal(g.checkRuns(),true);assert.equal(g.status,'won');assert.equal(g.score,600);
});

test('dealing needs all ten columns occupied; costs one action and does not remove completed stock row automatically',()=>{
  const g=new SpiderEngine({suits:1,seed:1});g.undoStack=[];g.score=500;g.tableau[0]=[];assert.equal(g.deal(),false);assert.equal(g.stock.length,50);
  g.restart();const before=g.stock.length;assert.equal(g.deal(),true);assert.equal(g.stock.length,before-10);assert.equal(g.deals,1);assert.equal(g.moves,1);assert.equal(g.score,499);assert.equal(g.cardsRemaining,104);
});

test('restart restores identical initial deal and clears undo/history mutations',()=>{
  const g=new SpiderEngine({suits:2,seed:77});const initial=JSON.stringify(g.snapshot());
  assert.equal(g.deal(),true);g.undo();g.score=123;g.restart();
  assert.equal(JSON.stringify(g.snapshot()),initial);assert.equal(g.undoStack.length,0);assert.equal(g.deals,0);assert.equal(g.moves,0);assert.equal(g.score,500);
});

test('findLegalMoves finds legal destinations and respects suit runs and empty columns',()=>{
  const g=new SpiderEngine({suits:4});g.stock=[];g.tableau=Array.from({length:10},()=>[]);
  g.tableau[0]=[c(1,3,5),c(2,2,4)]; // mixed 6,5 -> only 5 is movable
  g.tableau[1]=[c(3,1,5)];g.tableau[2]=[c(4,2,6)]; // rank5 six accepts the single rank4 five; rank6 seven does not
  g.tableau[3]=[];
  const hints=g.findLegalMoves();
  assert.equal(hints.some(h=>h.from===0&&h.index===0),false);assert.equal(hints.some(h=>h.from===0&&h.index===1&&h.to===1),true);assert.equal(hints.some(h=>h.from===0&&h.index===1&&h.to===2),false);
  assert.equal(hints.some(h=>h.from===0&&h.index===1&&h.to===3),true); // partial run may use empty column
  g.tableau[4]=[c(5,3,12)]; // full column King cannot be offered an empty-column move
  assert.equal(g.findLegalMoves().some(h=>h.from===4&&h.index===0&&h.to===3),false);
  assert.equal(g.hasMoves(),true);
});

test('hints do not suggest splitting an already connected same-suit run or endlessly moving it back',()=>{
  const g=new SpiderEngine({suits:4});g.stock=[];g.tableau=Array.from({length:10},()=>[]);
  g.tableau[0]=[c(1,3,3),c(2,3,2),c(3,3,1),c(4,3,0)]; // 4,3,2,A all spades
  g.tableau[1]=[c(5,3,3)]; // another 4 of the same suit
  assert.ok(g.findLegalMoves().some(h=>h.from===0&&h.index===1&&h.to===1));
  assert.deepEqual(g.findHints(),[]);
  assert.equal(g.hasMoves(),true,'legal but unhelpful shuffles do not make the game lost');
  // Even if the player manually splits the suit run, the hint must not tell them to move it back.
  assert.equal(g.move(0,1,1),true);
  assert.ok(g.findLegalMoves().some(h=>h.from===1&&h.index===1&&h.to===0));
  assert.deepEqual(g.findHints(),[]);
});

test('hints exclude an immediate reversals even when it does not split a same-suit chain',()=>{
  const g=new SpiderEngine({suits:4});g.stock=[];g.tableau=Array.from({length:10},()=>[]);
  g.tableau[0]=[c(1,3,5),c(2,2,4)]; // 6 spade with a loose 5 heart on top
  g.tableau[1]=[c(3,1,5)]; // 6 diamond
  const move={from:0,index:1,to:1};
  assert.ok(g.findHints().some(h=>h.from===move.from&&h.index===move.index&&h.to===move.to),'genuine move remains available');
  assert.equal(g.move(move.from,move.index,move.to),true);
  assert.ok(g.findLegalMoves().some(h=>h.from===1&&h.index===1&&h.to===0),'the reversal is still rules-legal');
  assert.equal(g.findHints().some(h=>h.from===1&&h.index===1&&h.to===0),false,'but it is not offered as a hint');
  // A different, non-reversal layout is unaffected.
  g.tableau[2]=[c(4,2,6)]; // red 7 accepts the red 6 and makes a same-suit link
  g.tableau[0]=[c(5,2,5)]; // red 6 makes a genuine same-suit link on the red 7
  assert.equal(g.findHints().some(h=>h.from===0&&h.index===0&&h.to===2),true);
});
