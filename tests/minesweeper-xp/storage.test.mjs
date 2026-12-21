import test from 'node:test';
import assert from 'node:assert/strict';
import {
  STORAGE_KEY, cleanRecordName, defaultPersistentData, loadPersistentData,
  normalizePersistentData, savePersistentData
} from '../../games-src/minesweeper-xp/game/storage.js';

function memoryStorage(initial) {
  const m = new Map(initial ? [[STORAGE_KEY, initial]] : []);
  return { getItem: (k) => m.get(k) ?? null, setItem: (k, v) => m.set(k, String(v)) };
}

test('defaults match original registry semantics and the agreed touch simplification', () => {
  assert.deepEqual(defaultPersistentData(), {
    difficulty: 0, width: 9, height: 9, mines: 10,
    marks: false, color: true, sound: false,
    records: [
      { name: '匿名', time: 999 }, { name: '匿名', time: 999 }, { name: '匿名', time: 999 }
    ]
  });
});

test('valid settings and all three records survive a save/load round trip', () => {
  const storage = memoryStorage();
  const data = {
    difficulty: 3, width: 30, height: 24, mines: 667,
    marks: true, color: false, sound: true,
    records: [{ name: '小雷', time: 7 }, { name: 'Player', time: 31 }, { name: '匿名', time: 102 }]
  };
  savePersistentData(storage, data);
  assert.deepEqual(loadPersistentData(storage), data);
  assert.ok(storage.getItem(STORAGE_KEY).includes('小雷'));
});

test('corrupt, missing or hostile stored values fall back or clamp without throwing', () => {
  assert.deepEqual(loadPersistentData(memoryStorage('{not json')), defaultPersistentData());
  assert.deepEqual(loadPersistentData(memoryStorage('null')), defaultPersistentData());
  assert.deepEqual(loadPersistentData({ getItem() { throw new Error('blocked'); } }), defaultPersistentData());
  const normalized = normalizePersistentData({
    difficulty: 3, width: 999, height: -3, mines: 9999,
    marks: 'yes', color: 0, sound: 'no',
    records: [{ name: '', time: -5 }, { name: '\u0000A\tB', time: 'fast' }, null]
  });
  assert.equal(normalized.difficulty, 3);
  assert.deepEqual([normalized.width, normalized.height, normalized.mines], [30, 9, 232]);
  assert.equal(normalized.marks, false);
  assert.equal(normalized.color, true);
  assert.equal(normalized.sound, false);
  assert.deepEqual(normalized.records, [
    { name: '匿名', time: 0 }, { name: 'A B', time: 999 }, { name: '匿名', time: 999 }
  ]);
});

test('built-in difficulty derives its canonical board and custom name is bounded', () => {
  const intermediate = normalizePersistentData({ difficulty: 1, width: 30, height: 24, mines: 667 });
  assert.deepEqual([intermediate.width, intermediate.height, intermediate.mines], [16, 16, 40]);
  assert.equal(cleanRecordName('  abcdefghijklmnopqrstuvwxyz1234567890  ').length, 31);
  assert.equal(cleanRecordName('   '), '匿名');
  assert.equal(cleanRecordName(null), '匿名');
  assert.equal(cleanRecordName('张三 Zhang'), '张三 Zhang');
});

test('failed storage writes do not throw away the in-memory normalized state', () => {
  const storage = { getItem() { return null; }, setItem() { throw new Error('quota'); } };
  const result = savePersistentData(storage, { difficulty: 2, color: true });
  assert.equal(result.difficulty, 2);
  assert.deepEqual([result.width, result.height, result.mines], [30, 16, 99]);
});
