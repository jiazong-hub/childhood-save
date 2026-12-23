import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';

const manifest = id => JSON.parse(readFileSync(new URL(`../games-src/${id}/manifest.json`, import.meta.url), 'utf8'));

const expected = {
  'minesweeper-xp': {
    version: '1.0.1', code: 10001, changelogCodes: [10001, 10000],
    zh: [
      '三档难度、自定义雷区、计时与三档最快成绩，翻遍安全格获胜',
      '保留原版核心玩法：首次点击安全处理、可选问号标记与原版画面声音',
      '官方简体中文界面；触屏轻点翻开或和弦，按住标旗，双指缩放平移',
    ],
    en: [
      'Three difficulties, custom fields, timed play and fastest-time records; clear every safe square to win',
      'Core original play preserved: safe first click, optional question marks, original visuals and sounds',
      'Official Simplified Chinese interface; tap to reveal or chord, hold to flag, pinch to zoom or pan',
    ],
  },
  'solitaire-xp': {
    version: '1.0.1', code: 10001, changelogCodes: [10001, 10000],
    zh: [
      '七列接龙，四种花色从 A 到 K；可翻一张或三张牌',
      '保留原版核心玩法：标准式／维加斯式计分、计时与撤销',
      '原版牌面、绿色牌桌与12种牌背，支持点选或直接拖动',
    ],
    en: [
      'Classic Klondike: seven columns, four suits from A to K, draw one or three cards',
      'Core original play preserved: Standard or Vegas scoring, timed play and undo',
      'Original card faces, green tabletop and twelve card backs; tap or drag to move',
    ],
  },
  'spider-solitaire-xp': {
    version: '1.0.1', code: 10001, changelogCodes: [10001, 10000],
    zh: [
      '两副牌十列，单色、双色、四色难度，收齐八组同花色顺组获胜',
      '保留原版核心玩法：经典牌面、绿色牌毡、原版发牌、计分与音效',
      '支持提示、撤销、保存进度和战况统计，可拖动或点选移牌',
    ],
    en: [
      'Two decks, ten columns and one-, two- or four-suit difficulty; clear eight same-suit K-to-A runs to win',
      'Core original play preserved: classic cards, green felt, dealing, scoring and sounds',
      'Hints, undo, saved progress and statistics; tap or drag to move cards',
    ],
  },
};

test('confirmed release copy and public changelogs stay aligned with the three data packages', () => {
  for (const [id, want] of Object.entries(expected)) {
    const m = manifest(id);
    assert.equal(m.gameId, id);
    assert.equal(m.version, want.version);
    assert.equal(m.versionCode, want.code);
    assert.deepEqual(m.highlights, want.zh);
    assert.deepEqual(m.locales.en.highlights, want.en);
    assert.equal(m.locales.en.description, m.locales.en.description.trim());
    assert.ok(m.locales.en.intro.length > 200);
    assert.ok(m.description.includes('原版'));
    assert.deepEqual(m.changelog.map(entry => entry.versionCode), want.changelogCodes);
    assert.equal(m.changelog[0].version, m.version);
    assert.equal(m.changelog[0].versionCode, m.versionCode);
    assert.ok(m.changelog[0].changes.zh.length > 0);
    assert.ok(m.changelog[0].changes.en.length === m.changelog[0].changes.zh.length);
  }
});

test('player introduction stays about the games while technical build and scrolling details remain out of it', () => {
  for (const id of Object.keys(expected)) {
    const m = manifest(id);
    const intro = m.intro + '\n' + m.locales.en.intro;
    for (const internal of ['5.1.2600', '宋体', '自动滚动', '整桌滚动', 'fixed stock', 'auto-scroll', 'text stays fixed']) {
      assert.equal(intro.includes(internal), false, `${id}: ${internal}`);
    }
  }
});
