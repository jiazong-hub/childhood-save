import test from 'node:test';
import assert from 'node:assert/strict';

import {
  GOODS,
  DEFAULT_SCORES,
  AWARDS,
} from '../../games-src/beijing-fushengji/game/js/data.js';
import {
  CrtRandom,
  createGame,
  startNewGame,
  makeDrugPrices,
  buyQuote,
  buy,
  sellQuote,
  sell,
  serviceEntry,
  bankQuote,
  bankTransfer,
  hospitalQuote,
  treat,
  postOfficeVisit,
  repay,
  rentalVisit,
  rental,
  enterWangba,
  leaveWangba,
  advanceDay,
  travelTo,
  exitRun,
  toggleCity,
  currentMapTitle,
  cityToggleLabel,
  currentLocationLabel,
  fameTitle,
  scoreOf,
  getMyOrder,
  insertScore,
  settleRun,
} from '../../games-src/beijing-fushengji/game/js/rules.js';

function game(seed = 1) {
  return createGame(new CrtRandom(seed));
}

/** 可编排的 RandomNum(upper)：fn 收到调用序号和 upper，须返回 [0,upper)。 */
function planned(fn = () => 1) {
  const calls = [];
  return {
    calls,
    next(upper) {
      const index = calls.length;
      calls.push(upper);
      const value = fn(index, upper, calls.length - 1);
      assert.ok(Number.isInteger(value) && value >= 0 && value < upper, `bad scripted value ${value} for ${upper} at #${index}`);
      return value;
    },
  };
}

// 基础价的测试偏移：得到 [200,20000,20,2000,8000,300,900,100]。
// 普通日 next(8) 恒为 2，只漏掉 VCD；0/1/3/6 号仍在售。最后两天 leaveout=0，不抽 next(8)。
const PRICE_OFFSETS = new Map([
  [350, 100], [15000, 5000], [50, 15], [2500, 1000],
  [9000, 3000], [600, 50], [750, 150], [180, 35],
]);

function withStandardPrices(extra) {
  return planned((i, upper) => {
    if (PRICE_OFFSETS.has(upper)) return PRICE_OFFSETS.get(upper);
    if (upper === 8) return 2;
    return extra ? extra(i, upper) : 1;
  });
}

function messageText(item) {
  return item?.lines?.join('\n');
}

function stateFor(overrides = {}) {
  return {
    phase: 'playing', city: 1, cash: 10000, debt: 0, bank: 0,
    health: 100, fame: 100, capacity: 100, total: 0, location: -1, timeLeft: 10,
    prices: [200, 20000, 20, 2000, 8000, 300, 900, 100], inventory: [],
    visits: 0, closeSound: false, hackActs: false, died: false,
    warnedBook: false, warnedLiquor: false,
    ...overrides,
  };
}

test('MSVC rand()/srand() 序列：seed 1 的前几个值', () => {
  const rng = new CrtRandom(1);
  assert.deepEqual([rng.raw(), rng.raw(), rng.raw(), rng.raw(), rng.raw()], [41, 18467, 6334, 26500, 19169]);
  const copy = rng.clone();
  assert.equal(copy.seed, 1);
  assert.equal(copy.state, rng.state);
  assert.equal(copy.raw(), rng.raw());
});

test('开局立即收 10% 利息：现金 2000、欠债 5500、仓库空', () => {
  const state = game(42);
  assert.equal(state.cash, 2000);
  assert.equal(state.debt, 5500);
  assert.equal(state.bank, 0);
  assert.equal(state.health, 100);
  assert.equal(state.fame, 100);
  assert.equal(state.capacity, 100);
  assert.equal(state.total, 0);
  assert.equal(state.timeLeft, 40);
  assert.equal(state.location, -1);
  assert.equal(state.inventory.length, 0);
  for (const good of GOODS) {
    const price = state.prices[good.id];
    assert.ok(price === 0 || (price >= good.base && price < good.base + good.span));
  }
});

test('行情随机漏掉 3 次可重复命中，因此每天实际是 5–7 种', () => {
  const rng = planned((i, upper) => {
    if (i <= 7) return 0;
    return [1, 1, 2][i - 8];
  });
  const state = stateFor();
  makeDrugPrices(state, rng, 3);
  assert.deepEqual(state.prices, [100, 0, 0, 1000, 5000, 250, 750, 65]);
  assert.deepEqual(rng.calls, [350, 15000, 50, 2500, 9000, 600, 750, 180, 8, 8, 8]);
  assert.equal(state.prices.filter((x) => x === 0).length, 2);
});

test('新游戏保留城市/声音/跨局提示，不保留黑客开关，并继续同一 RNG 流', () => {
  const state = stateFor({
    closeSound: true, city: 2, warnedBook: true, warnedLiquor: true,
    hackActs: true, timeLeft: 12, bank: 999, cash: 888888, debt: 7777, capacity: 140,
  });
  state.inventory.push({ id: 0, count: 2, avgCost: 100 });
  const rng = new CrtRandom(5);
  const previous = rng.state;
  startNewGame(state, rng);
  assert.equal(state.cash, 2000);
  assert.equal(state.debt, 5500);
  assert.equal(state.bank, 0);
  assert.equal(state.health, 100);
  assert.equal(state.fame, 100);
  assert.equal(state.capacity, 100);
  assert.equal(state.total, 0);
  assert.equal(state.timeLeft, 40);
  assert.equal(state.location, -1);
  assert.equal(state.visits, 0);
  assert.equal(state.city, 2);
  assert.equal(state.closeSound, true);
  assert.equal(state.hackActs, false);
  assert.equal(state.warnedBook, true);
  assert.equal(state.warnedLiquor, true);
  assert.equal(state.inventory.length, 0);
  assert.notEqual(rng.state, previous);
});

test('买入资格与上限：先检查现金，再按容量和现金取最小', () => {
  const state = stateFor({ cash: 700, bank: 0, capacity: 5, total: 2 });
  state.prices[5] = 300;
  assert.equal(buyQuote(state, 5).max, 2);
  assert.match(buyQuote(state, 5).display, /最多可以买2个进口玩具/);
  state.total = 5;
  assert.equal(buyQuote(state, 5).max, 0);
  assert.match(buyQuote(state, 5).display, /房子放满了东西/);
  state.cash = 200;
  assert.equal(buyQuote(state, 5).kind, 'error');
  assert.equal(messageText(buyQuote(state, 5).timeline[0]), '俺的现金不够，银行又没有存款，咋办哩?');
  state.bank = 1;
  assert.equal(messageText(buyQuote(state, 5).timeline[0]), '俺带的现金不够，去银行提点钱吧。');
});

test('买入合并：新种类插最前，平均成本逐次整数截断，按现价扣现金', () => {
  const state = stateFor({ cash: 2000, capacity: 3, total: 1 });
  state.prices[5] = 300;
  state.inventory = [{ id: 5, count: 1, avgCost: 250 }];
  let t = buy(state, 5, 1);
  assert.equal(t[0].type, 'sound');
  assert.equal(t[0].name, 'buy.wav');
  assert.equal(state.cash, 1700);
  assert.equal(state.total, 2);
  assert.deepEqual(state.inventory, [{ id: 5, count: 2, avgCost: 275 }]);
  buy(state, 5, 1);
  assert.equal(state.total, 3);
  assert.equal(state.cash, 1400);
  assert.deepEqual(state.inventory, [{ id: 5, count: 3, avgCost: 283 }]);

  state.capacity = 5;
  state.prices[0] = 100;
  buy(state, 0, 1);
  assert.deepEqual(state.inventory.map((x) => x.id), [0, 5]);
});

test('数量 0：新种类会播买入音并报“房满”；已有种类只播声音，数值不变', () => {
  const state = stateFor({ cash: 500 });
  state.prices[5] = 300;
  let t = buy(state, 5, 0);
  assert.equal(t[0].name, 'buy.wav');
  assert.match(messageText(t[1]), /好可惜!俺租的房子太小，只能放100个物品。租更大的房子\?/);
  assert.equal(state.cash, 500);
  assert.equal(state.inventory.length, 0);

  state.inventory = [{ id: 5, count: 1, avgCost: 250 }];
  state.total = 1;
  t = buy(state, 5, 0);
  assert.equal(t.length, 1);
  assert.equal(t[0].name, 'buy.wav');
  assert.deepEqual(state.inventory, [{ id: 5, count: 1, avgCost: 250 }]);
});

test('停市不能卖，读取原版日记原话；卖出不改平均成本', () => {
  const state = stateFor({ cash: 100 });
  state.prices[4] = 0;
  state.inventory = [{ id: 4, count: 2, avgCost: 8000 }];
  state.total = 2;
  const q = sellQuote(state, 0);
  assert.equal(q.kind, 'error');
  assert.equal(messageText(q.timeline[0]), '哦？仿佛没有人在这里做《上海小宝贝》（禁书）生意。');
  assert.equal(state.cash, 100);
  assert.equal(state.inventory[0].count, 2);

  state.prices[4] = 9000;
  const ok = sellQuote(state, 0);
  assert.equal(ok.max, 2);
  assert.match(ok.display, /您有2个《上海小宝贝》（禁书），想卖出多少？/);
  const t = sell(state, 0, 1);
  assert.equal(t[0].name, 'money.wav');
  assert.equal(state.cash, 9100);
  assert.equal(state.total, 1);
  assert.deepEqual(state.inventory, [{ id: 4, count: 1, avgCost: 8000 }]);
});

test('卖 0 也扣名声并只在首次给提示；禁书 -7、假酒 -10，最低为 0', () => {
  const state = stateFor({ fame: 100 });
  state.inventory = [
    { id: 4, count: 2, avgCost: 5000 },
    { id: 3, count: 2, avgCost: 1000 },
  ];
  state.total = 4;
  let t = sell(state, 0, 0);
  assert.deepEqual(t.map((x) => x.type), ['sound', 'message']);
  assert.equal(t[0].name, 'money.wav');
  assert.equal(messageText(t[1]), '买卖《上海小宝贝》（禁书）,污染社会,俺的名声变坏了啊!');
  assert.equal(state.fame, 93);
  assert.equal(state.inventory[0].count, 2);
  state.inventory.reverse();
  t = sell(state, 0, 0);
  assert.equal(messageText(t.find((x) => x.type === 'message')), '买卖假白酒（剧毒！）,危害社会，俺的名声下降了.');
  assert.equal(state.fame, 83);
  t = sell(state, 0, 0);
  assert.equal(t.some((x) => x.type === 'message'), false);
  assert.equal(state.fame, 73);

  const low = stateFor({ fame: 5 });
  low.prices[4] = 5000;
  low.inventory = [{ id: 4, count: 1, avgCost: 0 }];
  low.total = 1;
  sell(low, 0, 1);
  assert.equal(low.fame, 0);
});

test('声音开关只阻止新的音效；核心音效文件集合明确', () => {
  const state = stateFor({ cash: 1000 });
  state.prices[5] = 300;
  assert.equal(buy(state, 5, 1)[0].name, 'buy.wav');
  const silent = stateFor({ closeSound: true, cash: 1000 });
  silent.prices[5] = 300;
  assert.deepEqual(buy(silent, 5, 1), []);
  assert.equal(serviceEntry(state, 'bank')[0].name, 'opendoor.wav');
  assert.equal(serviceEntry(state, 'hospital')[0].name, 'opendoor.wav');
  assert.equal(serviceEntry(state, 'postoffice')[0].name, 'opendoor.wav');
  assert.equal(serviceEntry(state, 'airport')[0].name, 'airport.wav');
  assert.deepEqual(serviceEntry(state, 'agency'), []);
  assert.deepEqual(serviceEntry(state, 'wangba'), []);
  assert.deepEqual(serviceEntry(silent, 'airport'), []);
});

test('银行存取范围含 0，取款不磨利息，收款不收费', () => {
  const state = stateFor({ cash: 80, bank: 30 });
  assert.equal(bankQuote(state, 'deposit').max, 80);
  assert.equal(bankQuote(state, 'withdraw').max, 30);
  bankTransfer(state, 'deposit', 0);
  assert.deepEqual([state.cash, state.bank], [80, 30]);
  bankTransfer(state, 'deposit', 80);
  assert.deepEqual([state.cash, state.bank], [0, 110]);
  bankTransfer(state, 'withdraw', 50);
  assert.deepEqual([state.cash, state.bank], [50, 60]);
  assert.throws(() => bankTransfer(state, 'withdraw', 61), RangeError);
  assert.throws(() => bankTransfer(state, 'deposit', 51), RangeError);
});

test('医院：默认治满缺口；每点 3500；现金不足不改变；健康已满走护士原话', () => {
  const state = stateFor({ health: 82, cash: 100000 });
  let q = hospitalQuote(state);
  assert.equal(q.max, 18);
  assert.equal(q.defaultQuantity, 18);
  assert.equal(q.display, '大夫高兴地拍着手：“您的健康点数是82，需要治疗的点数是18。');
  treat(state, 18);
  assert.equal(state.health, 100);
  assert.equal(state.cash, 100000 - 18 * 3500);
  assert.equal(hospitalQuote(state).kind, 'message');
  assert.equal(messageText(hospitalQuote(state).timeline[0]), '小护士笑咪咪地望着俺："大哥！神经科这边挂号."');
  const poor = stateFor({ health: 20, cash: 3499 });
  const before = JSON.stringify(poor);
  const msg = treat(poor, 1);
  assert.equal(messageText(msg[0]), '医生说，“钱不够哎! 拒绝治疗。”');
  assert.equal(JSON.stringify(poor), before);
  poor.cash = 3500;
  treat(poor, 1);
  assert.deepEqual([poor.health, poor.cash], [21, 0]);
});

test('邮局无债各档原文、三个严格边界落“典范”；有债才可还 min(现金,债务)', () => {
  const cases = [
    [999, '村长嘿嘿笑道：“你没钱,有神经病!”'],
    [1001, '村长朝俺点头："兄弟,您想支援家乡1000元吗？"'],
    [100001, '村长在电话中朝俺鞠躬:"富豪!我想把我女儿嫁给您."...'],
    [10000001, '村长在电话中朝俺下跪，说："您简直是我亲爹！"'],
    [1000, '村长说："您是农村年轻人的典范！"'],
    [100000, '村长说："您是农村年轻人的典范！"'],
    [10000000, '村长说："您是农村年轻人的典范！"'],
  ];
  for (const [wealth, text] of cases) {
    const s = stateFor({ cash: wealth, bank: 0, debt: 0 });
    const visit = postOfficeVisit(s);
    assert.equal(messageText(visit.timeline[0]), text);
    assert.equal(s.cash, wealth);
  }
  const s = stateFor({ cash: 5000, debt: 7000 });
  const visit = postOfficeVisit(s);
  assert.equal(visit.kind, 'repay');
  assert.equal(visit.max, 5000);
  assert.equal(`村长在电话中说："铁牛，你欠俺${s.debt}元，快还!"`, '村长在电话中说："铁牛，你欠俺7000元，快还!"');
  repay(s, 0);
  assert.deepEqual([s.cash, s.debt], [5000, 7000]);
  repay(s, 5000);
  assert.deepEqual([s.cash, s.debt], [0, 2000]);
  assert.equal(postOfficeVisit(s).max, 0);
});

test('租房：拒绝/不够三万原话、上限 140、报价与实际扣款差异均保留', () => {
  assert.match(messageText(rentalVisit(stateFor({ capacity: 140 })).timeline[0]), /房子比局长的还大/);
  assert.match(messageText(rentalVisit(stateFor({ cash: 29999 })).timeline[0]), /没有三万现金/);
  const exactly = stateFor({ cash: 30000 });
  let visit = rentalVisit(exactly);
  assert.equal(visit.shownCost, 20000);
  assert.equal(visit.actualCost, 25000);
  rental(exactly, true);
  assert.deepEqual([exactly.cash, exactly.capacity], [5000, 110]);
  const rich = stateFor({ cash: 40000 });
  visit = rentalVisit(rich);
  assert.equal(visit.shownCost, 20000);
  assert.equal(visit.actualCost, 22000);
  rental(rich, true);
  assert.deepEqual([rich.cash, rich.capacity], [18000, 110]);
  assert.equal(messageText(rental(stateFor({ cash: 40000 }), true)[0]), '我的房子可以放110个物品了!可是，好象中介公司骗了我一些钱...');
  const odd = stateFor({ cash: 30001 });
  visit = rentalVisit(odd);
  assert.equal(visit.shownCost, 15000);
  assert.equal(visit.actualCost, 17001);
  rental(odd, true);
  assert.equal(odd.cash, 13000);
  const declined = stateFor({ cash: 40000 });
  const msg = rental(declined, false);
  assert.equal(messageText(msg[0]), '呵! 小心为妙! 传闻北京有的租房中介公司很能骗人....');
  assert.deepEqual([declined.cash, declined.capacity], [40000, 100]);
});

test('网吧实际允许三次成功访问；15 元只是门槛不扣；关闭后加 1..10', () => {
  const state = stateFor({ cash: 15, visits: 0 });
  const rng = planned((i) => [0, 9, 4][i]);
  for (const gain of [1, 10, 5]) {
    const entered = enterWangba(state);
    assert.equal(entered.kind, 'cafe');
    const before = state.cash;
    leaveWangba(state, rng);
    assert.equal(state.cash, before + gain);
  }
  assert.equal(state.visits, 3);
  const refused = enterWangba(state);
  assert.match(messageText(refused.timeline[0]), /你别总是在网吧里鬼混/);
  assert.equal(state.visits, 3);
  const poor = stateFor({ cash: 14 });
  const no = enterWangba(poor);
  assert.equal(messageText(no.timeline[0]), '进网吧至少身上要带15元，呵呵，取钱再来。');
  assert.equal(poor.visits, 0);
});

test('无事件普通一天：固定随机调用序列、10%与1%截断、同编号地点不耗天', () => {
  const state = stateFor({ cash: 2000, debt: 5555, bank: 199, health: 100, timeLeft: 10 });
  const rng = planned();
  const result = travelTo(state, 3, rng);
  assert.equal(result.moved, true);
  assert.equal(state.location, 3);
  assert.equal(state.timeLeft, 9);
  assert.equal(state.debt, 5555 + 555);
  assert.equal(state.bank, 199 + 1);
  assert.equal(state.cash, 2000);
  assert.equal(state.health, 100);
  assert.equal(result.timeline[0].type, 'sound');
  assert.equal(result.timeline[0].name, 'shutdoor.wav');
  assert.deepEqual(rng.calls, [
    350, 15000, 50, 2500, 9000, 600, 750, 180, 8, 8, 8,
    ...Array(18).fill(950),
    ...Array(12).fill(1000),
    ...Array(7).fill(1000),
    1000,
  ]);
  const calls = rng.calls.length;
  const again = travelTo(state, 3, rng);
  assert.equal(again.moved, false);
  assert.equal(rng.calls.length, calls);
  assert.equal(state.timeLeft, 9);
});

test('商业事件同一天多条，按 0→17 顺序，价格效果连续叠加', () => {
  const state = stateFor({ timeLeft: 10, health: 100 });
  const rng = withStandardPrices((i, upper) => {
    if (i === 11) return 170; // 商业 i0：玩具 ×2
    if (i === 12) return 139; // 商业 i1：假酒 ×3
    if (i === 11 + 9) return 29; // 商业 i9：手机 ×7
    return 1;
  });
  const result = advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.prices[5], 300 * 2);
  assert.equal(state.prices[3], 2000 * 3);
  assert.equal(state.prices[6], 900 * 7);
  const news = result.timeline.filter((x) => x.type === 'message' && x.kind === 'news');
  assert.match(messageText(news[0]), /进口玩具颇受欢迎/);
  assert.match(messageText(news[1]), /喝假白酒/);
  assert.match(messageText(news[2]), /水货手机大受欢迎！!/);
  assert.equal(state.timeLeft, 9);
});

test('第 18 条事件：新闻后欠债 +2500，免费新手机成本为 0；不扣现金', () => {
  const state = stateFor({ debt: 1000, prices: [200, 20000, 20, 2000, 8000, 300, 901, 100] });
  const rng = withStandardPrices((i) => (i === 11 + 17 ? 140 : 1));
  const result = advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.debt, 1100 + 2500);
  assert.equal(state.cash, 10000);
  assert.deepEqual(state.inventory, [{ id: 6, count: 1, avgCost: 0 }]);
  assert.equal(state.total, 1);
  assert.match(messageText(result.timeline.find((x) => x.type === 'message')), /硬卖给您，收您2500元/);
});

test('原版赠货 exist/j：搜索每次都做；命中过旧行后，未找到的新赠货只涨账面总数不落库存', () => {
  const state = stateFor({ inventory: [{ id: 1, count: 1, avgCost: 100 }], total: 1 });
  const rng = withStandardPrices((i) => {
    if (i === 11 + 14) return 160; // 赠 2 辆车，命中已有行，exist=1，j=0
    if (i === 11 + 15) return 45;  // 赠 6 条烟：重新搜索没找到，j=行数；无效 SetItemText，但 myTotal += 6
    if (i === 11 + 17) return 140; // 赠 1 部手机：再次搜索仍没找到；债照加，账面 total 再 +1
    return 1;
  });
  advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.debt, 2500);
  assert.deepEqual(state.inventory, [{ id: 1, count: 3, avgCost: 100 }]);
  assert.equal(state.total, 10);
});

test('原版赠货 exist/j：每次重新搜索，后续赠货若在仓库另一行会正确加到那一行', () => {
  const state = stateFor({
    inventory: [{ id: 1, count: 5, avgCost: 100 }, { id: 6, count: 5, avgCost: 700 }],
    total: 10,
  });
  const rng = withStandardPrices((i) => {
    if (i === 11 + 14) return 160; // 找到汽车行 j=0，exist=1，汽车 5→7
    if (i === 11 + 17) return 140; // 从 j=0 重新搜索，在 j=1 找到手机，手机 5→6
    return 1;
  });
  advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.debt, 2500);
  assert.deepEqual(state.inventory, [
    { id: 1, count: 7, avgCost: 100 },
    { id: 6, count: 6, avgCost: 700 },
  ]);
  assert.equal(state.total, 13);
});

test('满仓时赠货事件：债可先加、新闻先出，再加货失败并终止余下商业循环', () => {
  const state = stateFor({
    debt: 0, capacity: 2, total: 2,
    inventory: [{ id: 1, count: 2, avgCost: 100 }],
  });
  const rng = withStandardPrices((i) => {
    if (i === 11 + 14) return 160;
    if (i === 11 + 15) return 45; // 这条不应被抽到，因为上一条 addcount=0 已 return
    return 1;
  });
  const result = advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.debt, 0);
  assert.equal(state.total, 2);
  assert.equal(state.inventory[0].count, 2);
  assert.match(messageText(result.timeline.at(-1)), /可惜!俺租的房子太小，只能放2个物品。/);
  assert.deepEqual(rng.calls.filter((u) => u === 950).length, 15);
});

test('商业除以 8 可把低价 VCD 截成 0：名单当天变成停市', () => {
  const state = stateFor({ prices: [200, 20000, 6, 2000, 8000, 300, 900, 100], timeLeft: 10 });
  const rng = planned((i) => (i === 11 + 13 ? 18 : 1));
  advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.prices[2], 0);
  assert.equal(state.timeLeft, 9);
});

test('健康随机事件只取第一条；音效在日记之前，扣血照表', () => {
  const state = stateFor({ health: 100 });
  const rng = planned((i) => {
    if (i === 29) return 117;
    return 1;
  });
  const result = advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.health, 97);
  assert.equal(result.timeline[0].type, 'sound');
  assert.equal(result.timeline[0].name, 'kill.wav');
  assert.equal(result.timeline[1].kind, 'diary');
  assert.equal(messageText(result.timeline[1]), '大街上两个流氓打了俺!俺的健康减少了3点。');
});

test('强制住院阈值 <85 且 T>3：轻伤也住院；delay=2 会跳两天并只收当天一次利息', () => {
  const state = stateFor({ health: 84, timeLeft: 10, location: 1, city: 1, debt: 1000 });
  const rng = planned();
  const result = advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.health, 94);
  assert.equal(state.timeLeft, 7);
  assert.equal(state.debt, 1000 + 100 + 2002);
  const lines = result.timeline.find((x) => x.type === 'message').lines;
  assert.deepEqual(lines, [
    '由于不注意身体,我被人发现昏迷在建国门附近的早点摊上。',
    '好心的市民把我抬到医院，医生让我治疗2天。',
    '村长让人为我垫付了住院费用2002元。',
  ]);
  const edge = stateFor({ health: 85, timeLeft: 10 });
  advanceDay(edge, planned(), DEFAULT_SCORES);
  assert.equal(edge.timeLeft, 9);
  assert.equal(edge.health, 85);
});

test('健康阈值：1..19 才警告，0 不警告，负数才死亡；死亡后仍走完原版当日控制流', () => {
  const critical = stateFor({ health: 19, timeLeft: 3 });
  let result = advanceDay(critical, planned(), DEFAULT_SCORES);
  assert.ok(result.timeline.some((x) => x.type === 'message' && /健康\.\.健康危机/.test(messageText(x))));
  assert.equal(critical.timeLeft, 2);
  assert.equal(critical.phase, 'playing');

  const zero = stateFor({ health: 0, timeLeft: 3 });
  result = advanceDay(zero, planned(), DEFAULT_SCORES);
  assert.equal(result.timeline.some((x) => /健康\.\.健康危机/.test(messageText(x) || '')), false);
  assert.equal(zero.timeLeft, 2);
  assert.equal(zero.phase, 'playing');

  const fatal = stateFor({ health: -1, timeLeft: 3, cash: 10000, debt: 0, bank: 0 });
  result = advanceDay(fatal, planned(), DEFAULT_SCORES);
  assert.equal(fatal.died, true);
  assert.equal(fatal.timeLeft, 2);
  assert.ok(result.timeline.some((x) => x.type === 'sound' && x.name === 'death.wav'));
  assert.ok(result.timeline.some((x) => x.type === 'message' && messageText(x) === '俺倒在街头,身边日记本上写着："北京，我将再来!"'));
  assert.equal(fatal.phase, 'dead');

});

test('T>3 的负健康先被强制住院拦下，不会置死亡标记', () => {
  const rescued = stateFor({ health: -1, timeLeft: 4, location: 1 });
  advanceDay(rescued, planned(), DEFAULT_SCORES);
  assert.equal(rescued.died, false);
  assert.equal(rescued.health, 9);
  assert.equal(rescued.timeLeft, 1);
  assert.equal(rescued.phase, 'playing');
});

test('死亡发生在最后一日：仍按原版无 return 的控制流走到清仓结算并消耗称号随机数', () => {
  const state = stateFor({ health: -1, timeLeft: 1, cash: 10000, debt: 0, bank: 0 });
  const rng = planned();
  const result = advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.died, true);
  assert.equal(state.timeLeft, 0);
  assert.equal(state.phase, 'ended');
  const settlement = result.settlement;
  assert.equal(settlement.score, 10000);
  assert.equal(settlement.qualifies, true);
  assert.equal(settlement.rank, 6);
  assert.equal(settlement.award, '北京十大杰出小青年');
  assert.equal(rng.calls.at(-1), 5);
  const diaries = result.timeline.filter((x) => x.type === 'message').map(messageText);
  assert.ok(diaries.some((x) => x.includes('北京，我将再来')));
  assert.ok(diaries.includes('俺已经在北京40天了，该回去结婚去了。'));
});

test('高债惩罚：严格 >100000，先日记后 kill 音，健康扣 30 不封底且当天不再判死', () => {
  const state = stateFor({ debt: 200000, health: 20, timeLeft: 3 });
  const result = advanceDay(state, planned(), DEFAULT_SCORES);
  assert.equal(state.health, -10);
  assert.equal(state.phase, 'playing');
  const punishmentIndex = result.timeline.findIndex((x) => x.type === 'message' && /欠钱太多/.test(messageText(x)));
  assert.ok(punishmentIndex >= 0);
  assert.equal(result.timeline[punishmentIndex + 1].type, 'sound');
  assert.equal(result.timeline[punishmentIndex + 1].name, 'kill.wav');
  assert.equal(state.timeLeft, 2);
});

test('偷窃先除以100再乘比例；存款分支无存款时仍消耗该事件；黑客随机数关闭也消耗', () => {
  const cash = stateFor({ cash: 5550, health: 100 });
  let result = advanceDay(cash, planned((i) => (i === 41 ? 60 : 1)), DEFAULT_SCORES);
  assert.equal(cash.cash, 4950);
  assert.match(messageText(result.timeline.find((x) => x.type === 'message')), /银子减少了10%。/);
  const bank = stateFor({ cash: 100, bank: 5000, health: 100 });
  // health循环12次之后是偷窃：第一个存款事件是 Theft[4]，需要先让 i0..i3 均不命中。
  result = advanceDay(bank, planned((i) => (i === 45 ? 35 : 1)), DEFAULT_SCORES);
  assert.equal(bank.bank, Math.trunc(5050 / 100) * (100 - 15));
  assert.match(messageText(result.timeline.find((x) => x.type === 'message')), /存款减少了15%。，哎呀!/);
  const noBank = stateFor({ cash: 100, bank: 0, health: 100 });
  const rngNoBank = planned((i) => (i === 45 ? 35 : 1));
  const before = noBank.cash;
  advanceDay(noBank, rngNoBank, DEFAULT_SCORES);
  assert.equal(noBank.cash, before);
  // 命中存款类偷窃但存款为 0：不提示不扣款，却仍然 break，所以后续只剩一次黑客抽取。
  assert.equal(rngNoBank.calls.length, 47);
  const noHack = stateFor({ health: 100 });
  advanceDay(noHack, planned(), DEFAULT_SCORES);
  // 49 次调用中最后一个是即使 hackActs=false 也会抽的 R(1000)。
  const calls = planned();
  advanceDay(stateFor(), calls, DEFAULT_SCORES);
  assert.equal(calls.calls.at(-1), 1000);
});

test('黑客关闭不生效；开启时 1000..100000 存款只增不减，除数可为 1', () => {
  const enabled = stateFor({ bank: 99009, hackActs: true, health: 100 });
  let rng = planned((i) => {
    if (i === 48) return 25;
    if (i === 49) return 1;
    return 1;
  });
  const result = advanceDay(enabled, rng, DEFAULT_SCORES);
  assert.equal(enabled.bank, 99999 + Math.trunc(99999 / 2));
  assert.match(messageText(result.timeline.find((x) => x.type === 'message')), /我的存款增加了49999/);
  const disabled = stateFor({ bank: 99009, hackActs: false });
  advanceDay(disabled, planned((i) => (i === 48 ? 25 : 1)), DEFAULT_SCORES);
  assert.equal(disabled.bank, 99999);
});

test('最后两天全品种上架；满 40 天原话、按最终行情自动清仓、不扣名声、不播 money', () => {
  const state = stateFor({
    timeLeft: 2, cash: 100, bank: 0, debt: 0, fame: 100, health: 100,
    inventory: [
      { id: 4, count: 2, avgCost: 5000 },
      { id: 3, count: 1, avgCost: 1000 },
    ],
    total: 3,
  });
  const rng = withStandardPrices();
  // T=2 先过第 39 天：全品种上架，结束后剩 1 天，提醒明天回家。
  const first = advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.timeLeft, 1);
  assert.equal(state.prices.filter((x) => x === 0).length, 0);
  assert.equal(first.settlement, null);
  assert.ok(first.timeline.some((x) => x.type === 'message' && messageText(x) === '俺明天回家乡，快把全部货物卖掉。'));
  assert.equal(first.timeline.some((x) => x.type === 'message' && messageText(x) === '俺已经在北京40天了，该回去结婚去了。'), false);
  assert.equal(state.inventory.length, 2);
  // T=1 再过第 40 天：仍全品种上架，之后强制清仓、结算。
  const result = advanceDay(state, rng, DEFAULT_SCORES);
  assert.equal(state.timeLeft, 0);
  assert.equal(state.debt, 0); // 0 仍是 0
  assert.equal(state.bank, 0);
  assert.equal(state.prices.filter((x) => x === 0).length, 0);
  assert.equal(state.cash, 100 + 2 * 8000 + 1 * 2000);
  assert.equal(state.fame, 100);
  assert.equal(state.inventory.length, 2);
  const diary = result.timeline.filter((x) => x.type === 'message').map(messageText);
  assert.ok(diary.includes('俺已经在北京40天了，该回去结婚去了。'));
  assert.ok(diary.includes('系统替我卖了剩余货物: 《上海小宝贝》（禁书）假白酒（剧毒！）。'));
  assert.equal(result.timeline.some((x) => x.type === 'sound' && x.name === 'money.wav'), false);
  assert.equal(state.phase, 'ended');
  assert.ok(result.settlement);
  assert.equal(result.settlement.score, state.cash);
  assert.equal(rng.calls.filter((x) => x === 8).length, 0);
});

test('手动提前退出不自动清仓，库存不计分；满 40 天的最后一天事件仍可能把价格截到 0', () => {
  const state = stateFor({ timeLeft: 12, cash: 500, bank: 100, debt: 200, inventory: [{ id: 1, count: 1, avgCost: 15000 }], total: 1 });
  const rng = planned();
  const result = exitRun(state, rng, DEFAULT_SCORES);
  assert.equal(result.find((x) => x.type === 'settlement').settlement.score, 400);
  assert.equal(state.inventory.length, 1);
  assert.equal(state.phase, 'ended');
});

test('名声称号阈值照源码：10..19 与 <10 都是“江湖唾弃”，20..39 为“差”', () => {
  const expected = [[100, '德高望重'], [99, '杰出青年'], [90, '杰出青年'], [89, '一般般'], [80, '一般般'], [79, '不佳'], [60, '不佳'], [59, '争议人物'], [40, '争议人物'], [39, '差'], [20, '差'], [19, '江湖唾弃'], [10, '江湖唾弃'], [9, '江湖唾弃'], [0, '江湖唾弃'], [-5, '江湖唾弃']];
  for (const [fame, title] of expected) assert.equal(fameTitle(fame), title, String(fame));
});

test('高手榜：同分插在旧人前、只取前十、名声保存为称号、GetMyOrder 门槛', () => {
  const order = getMyOrder(12500720, DEFAULT_SCORES);
  assert.equal(order, 0); // 同分排旧人之前
  assert.equal(getMyOrder(12500719, DEFAULT_SCORES), 1);
  assert.equal(getMyOrder(3, DEFAULT_SCORES), 9);
  assert.equal(getMyOrder(2, DEFAULT_SCORES), 100);
  const res = insertScore(DEFAULT_SCORES, { name: '新玩家', score: 500447, health: 88, fame: 19 });
  assert.equal(res.selected, 2);
  assert.equal(res.highscores.length, 10);
  assert.deepEqual(res.highscores[2], { name: '新玩家', score: 500447, health: 88, fame: '江湖唾弃' });
  assert.equal(res.highscores[3].name, '二黑');
  assert.equal(res.highscores[9].name, 'li');
  assert.equal(DEFAULT_SCORES[2].name, '二黑'); // 输入数组没被改
  const unchanged = insertScore(DEFAULT_SCORES, { name: 'x', score: 2, health: 1, fame: 1 });
  assert.equal(unchanged.selected, 0);
  assert.equal(unchanged.highscores[0].name, '赖皮张');
});

test('正分入榜：称号先抽 rand()%5，再交榜；未入榜先出新闻；0 分不出榜', () => {
  const rich = stateFor({ cash: 2000000, bank: 0, debt: 0, health: 86, fame: 90 });
  const rng = planned((i, upper) => {
    assert.equal(upper, 5);
    return 4;
  });
  const result = settleRun(rich, rng, DEFAULT_SCORES);
  const settlement = result.find((x) => x.type === 'settlement').settlement;
  assert.equal(settlement.qualifies, true);
  assert.equal(settlement.rank, 1);
  assert.equal(settlement.award, '北京第一金手指');
  assert.equal(rng.calls.length, 1);
  const mid = stateFor({ cash: 2, bank: 0, debt: 0 });
  const midRng = planned();
  const midResult = settleRun(mid, midRng, DEFAULT_SCORES);
  const midSettlement = midResult.find((x) => x.type === 'settlement').settlement;
  assert.equal(midSettlement.qualifies, false);
  assert.match(messageText(midResult.find((x) => x.type === 'message')), /挣的钱2元人民币太少/);
  assert.equal(midRng.calls.length, 0);
  const broke = stateFor({ cash: 0, bank: 0, debt: 1 });
  const brokeRng = planned();
  const brokeResult = settleRun(broke, brokeRng, DEFAULT_SCORES);
  assert.equal(brokeResult.find((x) => x.type === 'settlement').settlement.kind, 'broke');
  assert.match(messageText(brokeResult.find((x) => x.type === 'message')), /玩家“无名氏”.*被遣送回家/);
  assert.equal(brokeRng.calls.length, 0);
});

test('大于一千万元的正分附作者建议；整一千万不附', () => {
  const above = settleRun(stateFor({ cash: 10000001 }), planned(), DEFAULT_SCORES);
  assert.match(above.find((x) => x.type === 'settlement').settlement.bigScoreMessage, /10000001元人民币很高/);
  const equal = settleRun(stateFor({ cash: 10000000 }), planned(), DEFAULT_SCORES);
  assert.equal(equal.find((x) => x.type === 'settlement').settlement.bigScoreMessage, '');
});

test('京沪切换只换文字与 m_City，不换地点编号、不耗天、不改数值', () => {
  const state = stateFor({ city: 1, location: 3, timeLeft: 10, cash: 1234, debt: 999 });
  const before = JSON.stringify(state);
  toggleCity(state);
  assert.equal(state.city, 2);
  assert.equal(state.location, 3);
  assert.equal(state.timeLeft, 10);
  assert.equal(state.cash, 1234);
  assert.equal(state.debt, 999);
  assert.equal(currentMapTitle(state), '北京市地面示意图');
  assert.equal(cityToggleLabel(state), '我要进地铁');
  assert.equal(currentLocationLabel(state, { beijing: '西直门', shanghai: '海淀大街' }), '海淀大街');
  toggleCity(state);
  assert.equal(state.city, 1);
  assert.equal(currentMapTitle(state), '北京市地铁示意图');
  assert.equal(cityToggleLabel(state), '我要逛京城');
  assert.equal(state.cash, JSON.parse(before).cash);
});

test('固定 CRT 种子的整日结果可复现（普通种子快照）', () => {
  const a = createGame(new CrtRandom(20261219));
  const aRng = new CrtRandom(77);
  // 重新播种指定 RNG 状态：先构造种子流作为可重复基线。
  aRng.seed = 12345;
  aRng.state = 12345;
  const resultA = advanceDay(a, aRng, DEFAULT_SCORES);
  const b = createGame(new CrtRandom(20261219));
  const bRng = new CrtRandom(12345);
  const resultB = advanceDay(b, bRng, DEFAULT_SCORES);
  assert.deepEqual(b, a);
  assert.deepEqual(resultB, resultA);
});
