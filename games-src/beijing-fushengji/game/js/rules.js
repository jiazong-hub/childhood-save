// 北京浮生记 v1.2.2 的纯规则内核。
// 这里刻意保留原版 C++ 的整数截断、取模随机、事件顺序和界面文案；
// 除 Android 触屏呈现外，不在这里做平衡、补丁或“顺手优化”。

import {
  GOODS,
  COMMERCIAL_EVENTS,
  HEALTH_EVENTS,
  STEAL_EVENTS,
  PASS_OUT_PLACES,
  PASS_OUT_DETAILS,
  AWARDS,
  DEFAULT_SCORES,
} from './data.js';

export const BEIJING = 1;
export const SHANGHAI = 2;
export const START_CASH = 2000;
export const START_DEBT = 5000;
export const START_HEALTH = 100;
export const START_FAME = 100;
export const START_CAPACITY = 100;
export const START_DAYS = 40;
export const HOSPITAL_PRICE = 3500;

const messages = {
  noBuySelection: '我还没有选定买什么物品呢。',
  noCashWithSavings: '俺带的现金不够，去银行提点钱吧。',
  noCashNoSavings: '俺的现金不够，银行又没有存款，咋办哩?',
  houseFullForPurchase: '好可惜!俺租的房子太小，只能放%d个物品。租更大的房子?',
  houseFullForEvent: '可惜!俺租的房子太小，只能放%d个物品。',
  dead: '俺倒在街头,身边日记本上写着："北京，我将再来!"',
  healthWarning: '俺的健康..健康危机..快去医..',
  tomorrowGoHome: '俺明天回家乡，快把全部货物卖掉。',
  fortyDaysDone: '俺已经在北京40天了，该回去结婚去了。',
};

/** MSVC 6 的 rand()/srand() 乘加线性同余；与原版一样只返回 0..32767。 */
export class CrtRandom {
  constructor(seed) {
    this.seed = (Number(seed) >>> 0);
    this.state = this.seed;
  }

  /** 等价于一次 C 的 rand()。 */
  raw() {
    this.state = (Math.imul(this.state, 214013) + 2531011) >>> 0;
    return ((this.state >>> 16) & 0x7fff) >>> 0;
  }

  /** 等价于 RandomNum(upper)：rand() % upper。 */
  next(upper) {
    if (!Number.isInteger(upper) || upper <= 0) throw new RangeError('upper must be a positive integer');
    return this.raw() % upper;
  }

  clone() {
    const copy = new CrtRandom(this.seed);
    copy.state = this.state;
    return copy;
  }
}

export function seedFromTime(milliseconds = Date.now()) {
  return Math.floor(milliseconds / 1000) >>> 0;
}

function pushSound(timeline, state, name) {
  if (!state.closeSound) timeline.push({ type: 'sound', name });
}

function pushMessage(timeline, kind, lines) {
  const list = Array.isArray(lines) ? lines : [lines];
  timeline.push({ type: 'message', kind, lines: list });
}

function pushNews(timeline, text) {
  pushMessage(timeline, 'news', text);
}

function pushDiary(timeline, text) {
  pushMessage(timeline, 'diary', text);
}

function pushDiaryLines(timeline, lines) {
  pushMessage(timeline, 'diary', lines);
}

function baseState() {
  return {
    phase: 'playing',
    city: BEIJING,
    cash: START_CASH,
    debt: START_DEBT,
    bank: 0,
    health: START_HEALTH,
    fame: START_FAME,
    capacity: START_CAPACITY,
    total: 0,
    // 与原版 m_nMyCurrentLoc 一样，初始为 -1；它和地点按钮的 1..10 不是同一编号。
    location: -1,
    timeLeft: START_DAYS,
    prices: Array(8).fill(0),
    // 原版出租屋列表的行为是：新种类插在最前面，已有种类原位合并。
    inventory: [],
    visits: 0,
    closeSound: false,
    hackActs: false,
    // 健康分支走到死亡时原版调用 OnCancel，但函数没有 return；只作控制流记录，不据此中断当天。
    died: false,
    // 原版 bad_fame1 / bad_fame2 是函数静态变量：跨新游戏，但不跨进程。
    warnedBook: false,
    warnedLiquor: false,
  };
}

/**
 * 与构造函数 + OnInitDialog 相同的开局：
 * 生成行情 → 结算一次开局利息/存款利息。因此玩家第一眼看到欠债 5500。
 */
export function createGame(rng) {
  if (!(rng instanceof CrtRandom)) throw new TypeError('rng must be a CrtRandom');
  const state = baseState();
  makeDrugPrices(state, rng, 3);
  handleCashAndDebt(state);
  return state;
}

/**
 * 原版 CSelectionDlg::OnNewGame：
 * 保留声音设置、当前城市与跨局的首次提示标记；黑客开关回到 false。
 * RNG 流也继续使用，不重新播种。
 */
export function startNewGame(state, rng) {
  state.phase = 'playing';
  state.cash = START_CASH;
  state.debt = START_DEBT;
  state.bank = 0;
  state.total = 0;
  state.capacity = START_CAPACITY;
  state.health = START_HEALTH;
  state.fame = START_FAME;
  state.visits = 0;
  state.location = -1;
  state.hackActs = false;
  state.died = false;
  state.timeLeft = START_DAYS;
  state.prices.fill(0);
  state.inventory.length = 0;
  makeDrugPrices(state, rng, 3);
  handleCashAndDebt(state);
  return state;
}

/** 相当于关掉原版窗口、重新启动一次：设置、城市、RNG 和静态首次提示都重新开始。 */
export function createFreshSession(milliseconds = Date.now()) {
  const rng = new CrtRandom(seedFromTime(milliseconds));
  return { rng, state: createGame(rng) };
}

export function makeDrugPrices(state, rng, leaveout) {
  for (const good of GOODS) {
    state.prices[good.id] = good.base + rng.next(good.span);
  }
  for (let i = 0; i < leaveout; i++) {
    const missing = rng.next(GOODS.length);
    state.prices[missing] = 0;
  }
}

export function handleCashAndDebt(state) {
  // C++ long 的运算，正数除法向零截断与 Math.trunc 相同。
  state.debt += Math.trunc(state.debt * 0.10);
  state.bank += Math.trunc(state.bank * 0.01);
}

export function currentLocationLabel(state, place) {
  return state.city === BEIJING ? place.beijing : place.shanghai;
}

export function currentMapTitle(state) {
  // 原版切到上海后标题字面仍是“北京市地面示意图”；保持原文，不当作新机制。
  return state.city === BEIJING ? '北京市地铁示意图' : '北京市地面示意图';
}

export function cityToggleLabel(state) {
  return state.city === BEIJING ? '我要逛京城' : '我要进地铁';
}

/** 原版 OnGoShanghai 只换城市状态与显示名称，不耗天、不重新生成行情。 */
export function toggleCity(state) {
  state.city = state.city === BEIJING ? SHANGHAI : BEIJING;
}

function inventoryIndex(state, goodId) {
  return state.inventory.findIndex((item) => item.id === goodId);
}

function priceFor(state, goodId) {
  return state.prices[goodId];
}

export function buyQuote(state, goodId) {
  const price = priceFor(state, goodId);
  if (!price) return { kind: 'error', timeline: [{ type: 'message', kind: 'diary', lines: [messages.noBuySelection] }] };
  if (state.cash < price) {
    return {
      kind: 'error',
      timeline: [{
        type: 'message',
        kind: 'diary',
        lines: [state.bank > 0 ? messages.noCashWithSavings : messages.noCashNoSavings],
      }],
    };
  }
  const affordable = Math.trunc(state.cash / price);
  const max = Math.min(state.capacity - state.total, affordable);
  return {
    kind: 'quantity',
    price,
    max,
    defaultQuantity: max,
    name: GOODS[goodId].name,
    display: max !== 0
      ? `${state.cash}元人民币,最多可以买${max}个${GOODS[goodId].name}。`
      : `${state.cash}元人民币, 您租的房子放满了东西，所以不能再进货了。`,
    houseHint: max === 0 ? '为扩大生意规模，建议您去租更大的房子。' : '',
  };
}

/**
 * 原版 OnAdd → CBuyDlg IDOK → MoveListItems(list1,list2)。
 * qty 必须已通过数量对话框的 0..max 范围；0 是原版 DDV 允许的输入，其副作用也保留。
 */
export function buy(state, goodId, quantity) {
  if (!Number.isInteger(quantity) || quantity < 0) throw new RangeError('quantity must be an integer >= 0');
  const quote = buyQuote(state, goodId);
  if (quote.kind === 'error') return quote.timeline;
  if (quantity > quote.max) throw new RangeError(`quantity exceeds max ${quote.max}`);

  const price = quote.price;
  const timeline = [];
  pushSound(timeline, state, 'buy.wav');
  state.total += quantity;
  if (state.total > state.capacity) state.total = state.capacity;
  state.cash -= price * quantity;

  const existing = inventoryIndex(state, goodId);
  if (existing >= 0) {
    const item = state.inventory[existing];
    const oldCount = item.count;
    const oldPrice = item.avgCost;
    const newCount = oldCount + quantity;
    item.count = newCount;
    // 原版先按 int 相除再赋给 TEXT；仅用于“买进价格”列和以后合并成本。
    item.avgCost = Math.trunc((price * quantity + oldPrice * oldCount) / newCount);
  } else if (quantity !== 0) {
    state.inventory.unshift({ id: goodId, count: quantity, avgCost: price });
  } else {
    pushDiary(timeline, messages.houseFullForPurchase.replace('%d', String(state.capacity)));
  }
  return timeline;
}

export function sellQuote(state, itemIndex) {
  const item = state.inventory[itemIndex];
  if (!item) return { kind: 'error', timeline: [] };
  const price = state.prices[item.id];
  if (!price) {
    return {
      kind: 'error',
      timeline: [{
        type: 'message',
        kind: 'diary',
        lines: [`哦？仿佛没有人在这里做${GOODS[item.id].name}生意。`],
      }],
    };
  }
  return {
    kind: 'quantity',
    max: item.count,
    defaultQuantity: item.count,
    price,
    goodId: item.id,
    name: GOODS[item.id].name,
    display: `您有${item.count}个${GOODS[item.id].name}，想卖出多少？`,
  };
}

/**
 * 原版 OnRemove → CSellDlg IDOK → MoveListItems(list2,list1)。
 * 保留禁书/假酒的名声惩罚及“第一次买卖时提示”的会话级标记，也保留 qty=0 的后果。
 */
export function sell(state, itemIndex, quantity) {
  if (!Number.isInteger(quantity) || quantity < 0) throw new RangeError('quantity must be an integer >= 0');
  const quote = sellQuote(state, itemIndex);
  if (quote.kind === 'error') return quote.timeline;
  if (quantity > quote.max) throw new RangeError(`quantity exceeds max ${quote.max}`);
  const item = state.inventory[itemIndex];
  const good = GOODS[item.id];
  const timeline = [];
  pushSound(timeline, state, 'money.wav');
  state.total -= quantity;
  state.cash += quantity * quote.price;
  if (quantity === item.count) state.inventory.splice(itemIndex, 1);
  else item.count -= quantity;

  if (good.id === 4) {
    if (!state.warnedBook) {
      pushDiary(timeline, `买卖${good.name},污染社会,俺的名声变坏了啊!`);
      state.warnedBook = true;
    }
    state.fame -= 7;
    if (state.fame < 0) state.fame = 0;
  } else if (good.id === 3) {
    if (!state.warnedLiquor) {
      pushDiary(timeline, `买卖${good.name},危害社会，俺的名声下降了.`);
      state.warnedLiquor = true;
    }
    state.fame -= 10;
    if (state.fame < 0) state.fame = 0;
  }
  return timeline;
}

/**
 * 原版点击银行、医院、邮局、机场时先开门的音效。
 * 医院、银行、邮局都是 opendoor.wav；机场/网络俱乐部是 airport.wav。
 */
export function serviceEntry(state, service) {
  const timeline = [];
  if (service === 'bank' || service === 'hospital' || service === 'postoffice') {
    pushSound(timeline, state, 'opendoor.wav');
  } else if (service === 'airport') {
    pushSound(timeline, state, 'airport.wav');
  }
  return timeline;
}

export function bankQuote(state, direction) {
  const max = direction === 'withdraw' ? state.bank : state.cash;
  return { max, defaultQuantity: max };
}

export function bankTransfer(state, direction, amount) {
  const max = direction === 'withdraw' ? state.bank : state.cash;
  if (!Number.isInteger(amount) || amount < 0 || amount > max) throw new RangeError('invalid bank amount');
  if (direction === 'deposit') {
    state.cash -= amount;
    state.bank += amount;
  } else if (direction === 'withdraw') {
    state.bank -= amount;
    state.cash += amount;
  } else {
    throw new RangeError('unknown bank direction');
  }
  return [];
}

export function hospitalQuote(state) {
  if (state.health >= 100) {
    return {
      kind: 'message',
      timeline: [{ type: 'message', kind: 'diary', lines: ['小护士笑咪咪地望着俺："大哥！神经科这边挂号."'] }],
    };
  }
  return {
    kind: 'quantity',
    max: 100 - state.health,
    defaultQuantity: 100 - state.health,
    display: `大夫高兴地拍着手：“您的健康点数是${state.health}，需要治疗的点数是${100 - state.health}。`,
    price: HOSPITAL_PRICE,
  };
}

export function treat(state, points) {
  const quote = hospitalQuote(state);
  if (quote.kind === 'message') return quote.timeline;
  if (!Number.isInteger(points) || points < 1 || points > quote.max) throw new RangeError('invalid cure points');
  const cost = points * HOSPITAL_PRICE;
  if (cost > state.cash) {
    return [{ type: 'message', kind: 'diary', lines: ['医生说，“钱不够哎! 拒绝治疗。”'] }];
  }
  state.health += points;
  state.cash -= cost;
  return [];
}

export function postDebtMessage(state) {
  return `村长在电话中说："铁牛，你欠俺${state.debt}元，快还!"`;
}

/**
 * 原版 OnPostoffice 在欠债为 0 时按现金+存款显示五种原文并直接返回；
 * 有债时才进入还款对话框。
 */
export function postOfficeVisit(state) {
  if (state.debt !== 0) return { kind: 'repay', max: Math.min(state.cash, state.debt) };
  const wealth = state.cash + state.bank;
  let text;
  if (wealth < 1000) text = '村长嘿嘿笑道：“你没钱,有神经病!”';
  else if (wealth < 100000 && wealth > 1000) text = '村长朝俺点头："兄弟,您想支援家乡1000元吗？"';
  else if (wealth < 10000000 && wealth > 100000) text = '村长在电话中朝俺鞠躬:"富豪!我想把我女儿嫁给您."...';
  else if (wealth > 10000000) text = '村长在电话中朝俺下跪，说："您简直是我亲爹！"';
  else text = '村长说："您是农村年轻人的典范！"';
  return { kind: 'message', timeline: [{ type: 'message', kind: 'diary', lines: [text] }] };
}

export function repay(state, amount) {
  const max = Math.min(state.cash, state.debt);
  if (!Number.isInteger(amount) || amount < 0 || amount > max) throw new RangeError('invalid repayment');
  state.debt -= amount;
  state.cash -= amount;
  return [];
}

/**
 * 原版 OnHouseAgency 的原话与扣款是分开的：
 * 显示用 money/2（<=30000 时显示 20000），实际扣款却可能多 2000 或少 7000 等。
 * 这里把“显示”和“实际成交扣款”都按源代码保留。
 */
export function rentalVisit(state) {
  if (state.capacity === 140) {
    return { kind: 'message', timeline: [{ type: 'message', kind: 'diary', lines: ['中介说，您的房子比局长的还大!还租房?'] }] };
  }
  if (state.cash < 30000) {
    return { kind: 'message', timeline: [{ type: 'message', kind: 'diary', lines: ['中介说，您没有三万现金就想租房? 一边凉快去!'] }] };
  }
  const shownCost = state.cash > 30000 ? Math.trunc(state.cash / 2) : 20000;
  const remainingAfterDeal = state.cash <= 30000 ? state.cash - 25000 : Math.trunc(state.cash / 2) - 2000;
  const actualCost = state.cash - remainingAfterDeal;
  return {
    kind: 'offer',
    oldCapacity: state.capacity,
    nextCapacity: state.capacity + 10,
    shownCost,
    actualCost,
    say1: `想把生意做大?您现在的房子只能放${state.capacity}个物品，太小啦!`,
    say2: `您花费${shownCost}元，可以租能放${state.capacity + 10}个物品的房子。`,
  };
}

export function rental(state, accept) {
  const offer = rentalVisit(state);
  if (offer.kind === 'message') return offer.timeline;
  if (!accept) {
    return [{ type: 'message', kind: 'diary', lines: ['呵! 小心为妙! 传闻北京有的租房中介公司很能骗人....'] }];
  }
  if (state.cash <= 30000) state.cash -= 25000;
  else {
    state.cash = Math.trunc(state.cash / 2);
    state.cash -= 2000;
  }
  state.capacity += 10;
  return [{
    type: 'message',
    kind: 'diary',
    lines: [`我的房子可以放${state.capacity}个物品了!可是，好象中介公司骗了我一些钱...`],
  }];
}

/**
 * 到网吧：先做资格检查与次数递增，再显示网吧内容；奖励在关闭网吧时结算。
 * 原版注释说四次，但代码是 visits <= 2 时允许，所以实为三次。
 */
export function enterWangba(state) {
  if (state.visits > 2) {
    return { kind: 'message', timeline: [{ type: 'message', kind: 'diary', lines: ['村长放出话来：你别总是在网吧里鬼混，快去做正经买卖! '] }] };
  }
  if (state.cash < 15) {
    return { kind: 'message', timeline: [{ type: 'message', kind: 'diary', lines: ['进网吧至少身上要带15元，呵呵，取钱再来。'] }] };
  }
  state.visits += 1;
  return { kind: 'cafe', timeline: [] };
}

export function leaveWangba(state, rng) {
  const lucky = rng.next(10);
  state.cash += 1 + lucky;
  return [{
    type: 'message',
    kind: 'diary',
    lines: [`感谢电信改革，可以免费上网! 还挣了美国网络广告费${lucky + 1}元，嘿嘿!`],
  }];
}

function randomCommercial(state, rng, timeline) {
  // 原版 exist/j 的生命周期是整个 DoRandomStuff 调用；find 到已有行后不会复位。
  let exist = 0;
  let j = 0;
  for (let i = 0; i < COMMERCIAL_EVENTS.length; i++) {
    const event = COMMERCIAL_EVENTS[i];
    if (rng.next(950) % event.freq === 0) {
      if (state.prices[event.drug] === 0) continue;
      pushNews(timeline, event.msg);
      if (i === COMMERCIAL_EVENTS.length - 1) state.debt += 2500;
      if (event.plus > 0) state.prices[event.drug] *= event.plus;
      if (event.minus > 0) state.prices[event.drug] = Math.trunc(state.prices[event.drug] / event.minus);
      if (event.add > 0) {
        let addCount;
        if (event.add + state.total > state.capacity) addCount = state.capacity - state.total;
        else addCount = event.add;
        if (addCount === 0) {
          pushDiary(timeline, messages.houseFullForEvent.replace('%d', String(state.capacity)));
          return;
        }
        // 搜索每次都会执行；exist 粘滞只影响是否进入“已有行”分支。
        for (j = 0; j < state.inventory.length; j++) {
          if (state.inventory[j].id === event.drug) {
            exist = 1;
            break;
          }
        }
        if (exist) {
          const item = state.inventory[j];
          // 之前命中过已有行、这次却没找到时，j == 行数，是原版的无效 SetItemText；
          // 不会把货加到上次那行，但 myTotal 仍会增加，形成账面件数大于可见库存。
          if (item) item.count += addCount;
          state.total += addCount;
        } else {
          state.inventory.unshift({ id: event.drug, count: addCount, avgCost: 0 });
          state.total += addCount;
        }
      }
    }
  }
}

function randomHealthEvent(state, rng, timeline) {
  let triggered = false;
  for (const event of HEALTH_EVENTS) {
    if (rng.next(1000) % event.freq === 0) {
      triggered = true;
      pushSound(timeline, state, event.sound);
      pushDiary(timeline, `${event.msg}俺的健康减少了${event.hurt}点。`);
      state.health -= event.hurt;
      break;
    }
  }

  if (state.health < 85 && state.timeLeft > 3) {
    const delayDays = 1 + rng.next(2);
    const placeIndex = 10 * (state.city - 1) + state.location - 1;
    const place = PASS_OUT_PLACES[placeIndex];
    const detail = PASS_OUT_DETAILS[rng.next(29)];
    const load = delayDays * (1000 + rng.next(8500));
    // CRijiDlg(NULL,msg1,msg2,msg3) 把 msg2 放最上、msg1 放中间、msg3 放最下。
    pushDiaryLines(timeline, [
      `由于不注意身体,我被人发现昏迷在${place}附近的${detail}。`,
      `好心的市民把我抬到医院，医生让我治疗${delayDays}天。`,
      `村长让人为我垫付了住院费用${load}元。`,
    ]);
    state.debt += load;
    state.health += 10;
    if (state.health > 100) state.health = 100;
    state.timeLeft -= delayDays;
    return;
  }
  if (state.health < 20 && state.health > 0) {
    pushDiary(timeline, messages.healthWarning);
    return;
  }
  if (state.health < 0) {
    pushSound(timeline, state, 'death.wav');
    pushDiary(timeline, messages.dead);
    state.died = true;
  }
  return triggered;
}

function randomTheft(state, rng, timeline) {
  for (let i = 0; i < STEAL_EVENTS.length; i++) {
    const event = STEAL_EVENTS[i];
    if (rng.next(1000) % event.freq === 0) {
      if (i !== 4 && i !== 5) {
        pushDiary(timeline, `${event.msg}俺的银子减少了${event.ratio}%。`);
        // 原式是 (MyCash/100)*(100-ratio)，先整除再乘；不能直接写成百分比小数。
        state.cash = Math.trunc(state.cash / 100) * (100 - event.ratio);
      } else if (state.bank > 0) {
        pushDiary(timeline, `${event.msg}俺的存款减少了${event.ratio}%。，哎呀!`);
        state.bank = Math.trunc(state.bank / 100) * (100 - event.ratio);
      }
      break;
    }
  }

  // 注意：RandomNum(1000) 在判断 hackActs 之前总会执行，原版会消耗这个随机数。
  if (rng.next(1000) % 25 === 0 && state.hackActs === true) {
    if (state.bank > 100000) {
      const num = Math.trunc(state.bank / (2 + rng.next(20)));
      if (rng.next(20) % 3 !== 0) {
        pushDiary(timeline, `黑客入侵银行网络，疯狂修改数据库，我的存款减少了${num}`);
        state.bank -= num;
      } else {
        pushDiary(timeline, `黑客入侵银行网络，疯狂修改数据库，我的存款增加了${num}`);
        state.bank += num;
      }
    } else if (state.bank >= 1000) {
      const num = Math.trunc(state.bank / (1 + rng.next(15)));
      pushDiary(timeline, `黑客入侵银行网络，疯狂修改数据库，我的存款增加了${num}`);
      state.bank += num;
    }
  }

  if (state.cash < 0) {
    state.cash = 0;
    pushDiary(timeline, '俺不好办了。');
  }
}

/** 原版 CTopPlayerDlg.cpp 的称号阈值；10–19 的怪异归类也照原代码保留。 */
export function fameTitle(fame) {
  if (fame >= 100) return '德高望重';
  if (fame < 100 && fame >= 90) return '杰出青年';
  if (fame < 90 && fame >= 80) return '一般般';
  if (fame < 80 && fame >= 60) return '不佳';
  if (fame < 60 && fame >= 40) return '争议人物';
  if (fame < 40 && fame >= 20) return '差';
  if (fame < 10) return '江湖唾弃';
  return '江湖唾弃';
}

export function scoreOf(state) {
  return state.cash + state.bank - state.debt;
}

/** 原版 GetMyOrder：返回 0..9 的名次下标，没进前十返回 100。 */
export function getMyOrder(score, highscores = DEFAULT_SCORES) {
  for (let i = 0; i < 10; i++) {
    if (score >= highscores[i].score) return i;
  }
  return 100;
}

/** 原版 InsertScore：同分时新记录排旧记录之前。返回新数组，不改传入名单。 */
export function insertScore(highscores, entry) {
  const next = highscores.map((row) => ({ ...row }));
  let i = 0;
  let j = 0;
  let selected = 0;
  while (i < 10) {
    if (entry.score >= next[i].score) {
      for (j = 9; j > i; j--) next[j] = { ...next[j - 1] };
      next[i] = {
        name: entry.name,
        score: entry.score,
        health: entry.health,
        fame: fameTitle(entry.fame),
      };
      selected = i;
      break;
    }
    i++;
  }
  return { highscores: next, selected };
}

/**
 * OnExit 的结算部分。返回和原版一致的分支，不写存储。
 * 原版在真正的最高分对话框出现前就用 rand()%5 抽取称号，这里也在此时消耗 RNG。
 */
export function settleRun(state, rng, highscores = DEFAULT_SCORES) {
  const score = scoreOf(state);
  const timeline = [];
  const settlement = {
    kind: 'settled',
    score,
    health: state.health,
    fame: state.fame,
    qualifies: false,
    rank: 100,
    award: '',
    bigScoreMessage: '',
    replayPrompt: false,
  };

  if (score <= 0) {
    pushNews(timeline, '《北京游戏报》报道: 玩家“无名氏”在北京没挣着钱，被遣送回家。');
    settlement.kind = 'broke';
  } else {
    const order = getMyOrder(score, highscores);
    settlement.rank = order;
    settlement.qualifies = order !== 100;
    settlement.replayPrompt = true;
    if (order !== 100) {
      settlement.award = AWARDS[rng.next(5)];
    } else {
      pushNews(timeline, `您挣的钱${score}元人民币太少，没能进入富人前10名，下次努力哦!`);
    }
    if (score > 10000000) {
      settlement.bigScoreMessage = `您挣的钱${score}元人民币很高，建议您发给作者进行高手排行。`;
    }
  }
  timeline.push({ type: 'settlement', settlement });
  return timeline;
}

export function exitRun(state, rng, highscores = DEFAULT_SCORES) {
  const timeline = settleRun(state, rng, highscores);
  state.phase = 'ended';
  return timeline;
}

/**
 * CSelectionDlg::HandleNormalEvents 的完整顺序。
 * 返回事件时间线；调用方必须按顺序呈现/播放。数值本身在调用时已按原顺序算完。
 */
export function advanceDay(state, rng, highscores = DEFAULT_SCORES) {
  if (state.phase !== 'playing') return { timeline: [], settlement: null };
  const timeline = [];
  makeDrugPrices(state, rng, state.timeLeft <= 2 ? 0 : 3);
  handleCashAndDebt(state);
  randomCommercial(state, rng, timeline);
  randomHealthEvent(state, rng, timeline);
  // 原版的 OnCancel() 只是结束模态窗，后面的函数没有 return；仍需走完当日余下步骤。
  randomTheft(state, rng, timeline);
  if (state.debt > 100000) {
    pushDiary(timeline, '俺欠钱太多，村长叫一群老乡揍了俺一顿!');
    state.health -= 30;
    pushSound(timeline, state, 'kill.wav');
  }
  state.timeLeft -= 1;
  if (state.timeLeft === 1) pushDiary(timeline, messages.tomorrowGoHome);
  let settlement = null;
  if (state.timeLeft === 0) {
    pushDiary(timeline, messages.fortyDaysDone);
    if (state.inventory.length !== 0) {
      const names = state.inventory.map((item) => GOODS[item.id].name).join('');
      pushDiary(timeline, `系统替我卖了剩余货物: ${names}。`);
      for (const item of state.inventory) {
        const price = state.prices[item.id];
        if (price) state.cash += item.count * price;
      }
    }
    const taken = settleRun(state, rng, highscores);
    timeline.push(...taken);
    settlement = taken.find((entry) => entry.type === 'settlement')?.settlement ?? null;
    state.phase = 'ended';
  }
  if (state.died && state.phase === 'playing') state.phase = 'dead';
  return { timeline, settlement };
}

/**
 * 原版点击地点按钮：同一地点不响应；换地点先关门声、写地点，然后走完整一天。
 * 返回值 total 是调用后状态，供界面层排空时间线。
 */
export function travelTo(state, destination, rng, highscores = DEFAULT_SCORES) {
  if (state.phase !== 'playing') return { timeline: [], settlement: null, moved: false };
  if (destination === state.location) return { timeline: [], settlement: null, moved: false };
  const opening = [];
  pushSound(opening, state, 'shutdoor.wav');
  state.location = destination;
  const day = advanceDay(state, rng, highscores);
  return { timeline: [...opening, ...day.timeline], settlement: day.settlement, moved: true };
}
