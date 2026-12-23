// 北京浮生记 · 竖屏触屏界面。
// 规则只从 rules.mjs 进入；本文件只负责呈现、触摸输入、排队展示事件与本地榜单存储。

import {
  GOODS,
  LOCATIONS,
  DEFAULT_SCORES,
  PASS_OUT_PLACES,
} from './data.js';
import {
  CrtRandom,
  seedFromTime,
  createGame,
  startNewGame,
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
  postDebtMessage,
  repay,
  rentalVisit,
  rental,
  enterWangba,
  leaveWangba,
  travelTo,
  toggleCity,
  currentLocationLabel,
  currentMapTitle,
  cityToggleLabel,
  exitRun,
  insertScore,
  getMyOrder,
} from './rules.js';
import {
  ARCHIVE_IMAGES,
  RUNTIME_AUDIO,
  ARCHIVE_AUDIO,
} from './archive.js';
import { fitStageScale } from '../render-scale.js';

const $ = (id) => document.getElementById(id);
const app = $('app');
const splash = $('splash');
const modalLayer = $('modal-layer');
const modalDialog = $('modal-dialog');
const marketList = $('market-list');
const roomList = $('room-list');
const toastEl = $('toast');
const tickerEl = $('ticker-toggle');
const tickerHeadline = $('ticker-headline');
const tickerHeadlineClip = tickerHeadline.parentElement;
const tickerTime = $('ticker-time');
const ticksEl = $('ticks');

// The WebView viewport (including a tablet in landscape) only chooses the fit scale.
// All layout below is in the fixed design canvas; keyboard/visual viewport changes must not rescale it.
function fitGameStage() {
  const viewport = $('game-viewport'), stage = $('game-stage');
  if (!viewport || !stage) return;
  const style = getComputedStyle(viewport);
  const padLeft = parseFloat(style.paddingLeft), padTop = parseFloat(style.paddingTop);
  const availW = viewport.clientWidth - padLeft - parseFloat(style.paddingRight);
  const availH = viewport.clientHeight - padTop - parseFloat(style.paddingBottom);
  const scale = fitStageScale(availW, availH);
  const vr = viewport.getBoundingClientRect();
  const left = vr.left + padLeft + (availW - 390 * scale) / 2;
  const top = vr.top + padTop + (availH - 844 * scale) / 2;
  stage.style.transform = `translate(${left.toFixed(3)}px, ${top.toFixed(3)}px) scale(${scale.toFixed(6)})`;
}
fitGameStage();

const SCORE_KEY = 'beijing-fushengji.scores.v1';
const SOUND_ROOT = 'assets/audio/runtime/';
const ARCHIVE_SOUND_ROOT = 'assets/audio/archive/';
const SCORE_RANKS = ['第一名', '第二名', '第三名', '第四名', '第五名', '第六名', '第七名', '第八名', '第九名', '第十名'];

let rng = null;
let state = null;
let scores = loadScores();
let processing = false;
let modalState = null;
let toastTimer = 0;
let tickerText = '北京浮生记';
let tickerItems = [];
let tickerIndex = 0;
let tickerTimer = 0;
let tickerAnimation = null;
let tickerPaused = false;
let tickerRenderToken = 0;
let selectedMarketId = null;
let selectedRoomId = null;
let docsReady = Promise.resolve();
let tipsData = { root: [], product: [], release: [] };
let archiveAudio = null;
let archivePlaying = null;
let archiveRerender = null;
let archivePlayToken = 0;
let archiveViewer = null;
let preloadedAudio = [];
let splashIntroTimer = 0;
let splashIntroToken = 0;

const SPLASH_STATUS_LINES = [
  '初始化黑客信息....',
  '初始化二环路信息.....',
  '初始化黑市物品......',
  '初始化随机事件......',
  '加载北京实时新闻....',
];

// 普通 HTMLAudioElement 同时只保留一个播放实例，模拟原版 PlaySound(SND_ASYNC) 的单通道抢占。
const gameAudio = new Audio();
gameAudio.preload = 'auto';

const BOSS_TEXT = [
  '                              关于做好本月工作的一些具体想法  ',
  '一、坚持做好本职工作，把业务和技术方面的协调任务进一步',
  '抓起来。工作要专注。',
  '二、虚心听取同事的意见。这一点很重要。',
  '三、我目前工作情况很好，但是要争取更好，无止境地提高自己的能力。',
  '四、主动、积极、制定计划、按时完成计划，每一天都要问自己：',
  '我工作得怎么样了？',
  '五、老板、经理非常有能力，而且对我很关心很照顾，我一定要认',
  '真工作,',
  '六、每天下班后，把自己的办公桌收拾干净，因为整洁有助于营造',
  '高效益的工作气氛，也能给人空气清香的感觉。',
  '七、每周六半夜，应把下一周该做的事情考虑好，并且最好把较容',
  '易的事放在周四下午，半个星期都干劲十足。 ',
  '八、说话和做事不要自做主张，重要的事都要经理和老板指点，他们是',
  '绝对是正确的。',
].join('\n');

const ABOUT_TEXT = [
  '北京浮生记（TM）',
  'V 1.2.2 · PC 原版',
  '作者：郭祥昊，男，1970年4月生，1998年毕业于北京邮电大学，获博士学位，专业：人工智能与自然语言处理。热爱游戏到了自己开发的地步。',
  'Copyright(C) Guoly 工作室',
  '原版项目地址：github.com/chrisguo/beijing_fushengji',
  '',
  '本应用是玩家制作的 Android 竖屏触摸移植。原版《北京浮生记》由郭祥昊（Guoly 工作室）创作；规则、文字、图片与音效来自公开的 v1.2.2 PC 源码快照。',
].join('\n');

function h(tag, attrs = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(attrs)) {
    if (value === undefined || value === null || value === false) continue;
    if (key === 'class') node.className = value;
    else if (key === 'text') node.textContent = String(value);
    else if (key === 'checked') node.checked = Boolean(value);
    else if (key === 'disabled') node.disabled = Boolean(value);
    else if (key === 'selected') node.selected = Boolean(value);
    else if (key === 'value') node.value = String(value);
    else if (key === 'dataset') Object.assign(node.dataset, value);
    else if (key.startsWith('on') && typeof value === 'function') node.addEventListener(key.slice(2), value);
    else node.setAttribute(key, value === true ? '' : String(value));
  }
  append(node, children);
  return node;
}

function append(parent, children) {
  for (const child of children.flat(Infinity)) {
    if (child === null || child === undefined || child === false) continue;
    parent.append(child instanceof Node ? child : document.createTextNode(String(child)));
  }
}

function icon(name, size = 24, alt = '') {
  return h('img', { src: `assets/images/${name}`, width: size, height: size, alt, draggable: 'false' });
}

function clear(node) {
  while (node.firstChild) node.removeChild(node.firstChild);
}

function showToast(message, duration = 2100) {
  toastEl.textContent = message;
  toastEl.classList.add('is-visible');
  window.clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => toastEl.classList.remove('is-visible'), duration);
}

// ── 本地榜单（只存十行，没有局中进度）─────────────────────────────

function validScoreRow(row) {
  return row && typeof row === 'object'
    && typeof row.name === 'string' && row.name.length <= 80
    && Number.isInteger(row.score)
    && Number.isInteger(row.health)
    && typeof row.fame === 'string' && row.fame.length <= 60;
}

function loadScores() {
  try {
    const raw = window.localStorage.getItem(SCORE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed) && parsed.length === 10 && parsed.every(validScoreRow)) {
        return parsed.map((row) => ({ ...row }));
      }
    }
  } catch (_) { /* 本地存储不可用时沿用原版缺省榜，不阻断游戏 */ }
  return DEFAULT_SCORES.map((row) => ({ ...row }));
}

function saveScores() {
  try {
    window.localStorage.setItem(SCORE_KEY, JSON.stringify(scores));
    return true;
  } catch (_) {
    showToast('本机无法写入榜单，本次成绩仅在当前运行中保留');
    return false;
  }
}

// ── 声音：16 个原始 WAV；原字节、原单通道语义 ───────────────────────

function preloadRuntimeAudio() {
  if (preloadedAudio.length) return;
  for (const item of RUNTIME_AUDIO) {
    const a = new Audio(`${SOUND_ROOT}${item.name.toLowerCase()}`);
    a.preload = 'auto';
    a.load();
    preloadedAudio.push(a);
  }
}

function playCue(name) {
  if (!state || state.closeSound) return;
  try {
    gameAudio.pause();
    gameAudio.src = `${SOUND_ROOT}${name.toLowerCase()}`;
    const promise = gameAudio.play();
    if (promise && typeof promise.catch === 'function') promise.catch(() => {});
  } catch (_) { /* 声音失败不阻断规则 */ }
}

function stopGameAudio() {
  try {
    gameAudio.pause();
    gameAudio.currentTime = 0;
  } catch (_) {}
}

function stopArchiveAudio() {
  archivePlayToken += 1;
  if (archiveAudio) {
    try {
      archiveAudio.pause();
      archiveAudio.currentTime = 0;
    } catch (_) {}
  }
  archivePlaying = null;
  archiveRerender = null;
}

// ── 通用 Win9x 模态框 ─────────────────────────────────────────────

/**
 * @param {{title:string, body?:any, buttons?:Array, iconSrc?:string, wide?:boolean, sheet?:boolean,
 *   plainTitle?:boolean, dismissible?:boolean, dismissValue?:any, onOpen?:Function, onClose?:Function}} options
 * body 可以是 Node、字符串，或 (finish)=>Node。
 */
function openDialog(options) {
  const {
    title, body = null, buttons = [], iconSrc = null, wide = false, sheet = false,
    plainTitle = false, dismissible = true, dismissValue = null, onOpen = null, onClose = null,
  } = options;
  return new Promise((resolve) => {
    modalLayer.hidden = false;
    modalLayer.classList.toggle('is-sheet', sheet);
    modalDialog.className = `dialog${wide ? ' is-wide' : ''}${sheet ? ' is-sheet' : ''}${iconSrc ? ' with-icon' : ''}`;
    clear(modalDialog);

    let finished = false;
    const finish = (value) => {
      if (finished) return;
      finished = true;
      modalState = null;
      modalLayer.hidden = true;
      modalLayer.classList.remove('is-sheet');
      clear(modalDialog);
      if (typeof onClose === 'function') {
        try { onClose(); } catch (error) { console.error(error); }
      }
      resolve(value);
    };

    const titlebar = h('div', { class: `dialog-titlebar${plainTitle ? ' is-plain' : ''}` });
    const titleNode = h('div', { class: 'dialog-title', id: 'active-dialog-title', text: title });
    titlebar.append(titleNode);
    if (dismissible) {
      const close = h('button', { class: 'dialog-close', type: 'button', 'aria-label': '关闭对话框', text: '×' });
      close.addEventListener('click', () => finish(dismissValue));
      titlebar.append(close);
    }
    modalDialog.append(titlebar);

    const bodyWrap = h('div', { class: 'dialog-body' });
    if (iconSrc) bodyWrap.append(h('img', { class: 'dialog-icon', src: iconSrc, alt: '', draggable: 'false' }));
    append(bodyWrap, [typeof body === 'function' ? body(finish) : body]);
    modalDialog.append(bodyWrap);

    if (buttons.length) {
      const actions = h('div', { class: 'dialog-actions' });
      for (const item of buttons) {
        const classes = ['win-btn'];
        if (item.primary) classes.push('btn-primary');
        if (item.danger) classes.push('btn-danger');
        if (item.grow) classes.push('grow');
        if (item.className) classes.push(item.className);
        const button = h('button', { class: classes.join(' '), type: 'button', disabled: item.disabled === true, text: item.label });
        button.addEventListener('click', () => {
          if (typeof item.onClick === 'function') item.onClick({ finish, button, body: bodyWrap });
          else finish(item.value);
        });
        actions.append(button);
      }
      modalDialog.append(actions);
    }

    modalState = { finish };
    if (typeof onOpen === 'function') onOpen(bodyWrap, finish);
    window.requestAnimationFrame(() => {
      try { modalDialog.focus({ preventScroll: true }); } catch (_) {}
    });
  });
}

function showSimpleMessage(title, lines, options = {}) {
  const list = Array.isArray(lines) ? lines : [lines];
  const message = h('div', { class: 'dialog-message' }, list.map((line) => h('p', { text: line })));
  return openDialog({
    title,
    body: message,
    iconSrc: options.iconSrc || null,
    wide: options.wide === true,
    sheet: options.sheet === true,
    plainTitle: options.plainTitle === true,
    dismissValue: options.value ?? true,
    buttons: [{ label: options.buttonLabel || '确  定', value: options.value ?? true, primary: true }],
  });
}

function showNews(text) {
  return showSimpleMessage('北京新闻', text, { iconSrc: 'assets/images/news.png', buttonLabel: '确 定', wide: true });
}

function showDiary(lines) {
  return showSimpleMessage('我在北京的岁月', lines, { iconSrc: 'assets/images/riji.png', buttonLabel: '关上日记本', wide: true });
}

function showConfirm(text, yesLabel = '是', noLabel = '否') {
  return openDialog({
    title: '北京浮生记',
    plainTitle: true,
    dismissValue: false,
    body: h('p', { class: 'dialog-message', text }),
    buttons: [
      { label: noLabel, value: false },
      { label: yesLabel, value: true, primary: true },
    ],
  });
}

function showTimelineMessage(item) {
  if (item.kind === 'news') return showNews(item.lines[0]);
  return showDiary(item.lines);
}

// ── 数量面板 ─────────────────────────────────────────────────────

/**
 * @returns {Promise<number|null>} 确认的数量；取消/关闭为 null。
 * min/max 与原对话框 DDV 一致，允许 0 的入口仍保留 0。
 */
function quantityDialog({
  title, display, max, defaultQuantity, min = 0, priceLabel = '', note = '',
  confirmLabel = '确  定', cancelLabel = '取  消', iconSrc = null, quickSuggestions = null,
}) {
  let current = Math.max(min, Math.min(max, Number(defaultQuantity) || 0));
  let accepted = null;
  let input;
  let minus;
  let plus;

  const sync = () => {
    if (input) input.value = String(current);
    if (minus) minus.disabled = current <= min;
    if (plus) plus.disabled = current >= max;
  };

  const body = (finish) => {
    const fragment = document.createDocumentFragment();
    fragment.append(h('p', { class: 'amount-display', text: display }));
    minus = h('button', { class: 'win-btn step-btn', type: 'button', 'aria-label': '减少数量', text: '−' });
    input = h('input', {
      class: 'amount-input', type: 'text', inputmode: 'numeric', pattern: '[0-9]*',
      autocomplete: 'off', spellcheck: 'false', 'aria-label': '数量', value: String(current),
    });
    plus = h('button', { class: 'win-btn step-btn', type: 'button', 'aria-label': '增加数量', text: '+' });
    minus.addEventListener('click', () => { current = Math.max(min, current - 1); sync(); });
    plus.addEventListener('click', () => { current = Math.min(max, current + 1); sync(); });
    input.addEventListener('input', () => {
      const raw = input.value.trim();
      if (/^\d+$/.test(raw)) current = Number(raw);
      if (minus) minus.disabled = current <= min;
      if (plus) plus.disabled = current >= max;
    });
    fragment.append(h('div', { class: 'amount-control' }, minus, input, plus));

    const suggestions = quickSuggestions || [
      ...(min === 0 ? [{ label: '0', value: 0 }] : []),
      { label: '1', value: 1 },
      { label: `最大 ${max}`, value: max },
    ];
    const seen = new Set();
    const row = h('div', { class: 'quick-row', 'aria-label': '数量快捷值' });
    for (const suggestion of suggestions) {
      const value = Math.max(min, Math.min(max, suggestion.value));
      if (value !== suggestion.value || seen.has(value)) continue;
      const key = `${suggestion.label}:${value}`;
      if (seen.has(key)) continue;
      seen.add(key);
      const chip = h('button', { class: 'win-btn quick-chip', type: 'button', text: suggestion.label });
      chip.addEventListener('click', () => { current = value; sync(); });
      row.append(chip);
    }
    fragment.append(row);
    fragment.append(h('div', { class: 'amount-meta' },
      h('span', { text: priceLabel || '可用数量' }),
      h('strong', { text: `0–${max}` })));
    if (note) fragment.append(h('p', { class: 'dialog-note', text: note }));
    return h('div', { class: 'amount-form' }, fragment);
  };

  const validateAndFinish = (finish) => {
    const raw = input.value.trim();
    if (!/^\d+$/.test(raw)) {
      showToast('请输入整数数量');
      input.focus();
      return;
    }
    const value = Number(raw);
    if (!Number.isSafeInteger(value) || value < min || value > max) {
      showToast(`请输入 ${min} 到 ${max} 之间的整数`);
      input.focus();
      return;
    }
    accepted = value;
    finish('confirm');
  };

  return openDialog({
    title,
    iconSrc,
    sheet: true,
    dismissValue: 'cancel',
    body,
    buttons: [
      { label: cancelLabel, value: 'cancel' },
      { label: confirmLabel, primary: true, onClick: ({ finish }) => validateAndFinish(finish) },
    ],
    onOpen: () => {
      sync();
    },
  }).then((result) => (result === 'confirm' && accepted !== null ? accepted : null));
}

// ── 时间线：声音立即按序发出，消息/结算逐个等玩家 ─────────────────

async function runTimeline(timeline) {
  for (const item of timeline) {
    if (item.type === 'sound') {
      playCue(item.name);
    } else if (item.type === 'message') {
      await showTimelineMessage(item);
    } else if (item.type === 'settlement') {
      await handleSettlement(item.settlement);
    }
  }
  if (state && state.phase === 'dead') {
    await returnToSplash();
  }
}

async function perform(work) {
  if (processing || !state) return;
  processing = true;
  app.classList.add('is-busy');
  app.setAttribute('aria-busy', 'true');
  try {
    await work();
  } catch (error) {
    console.error(error);
    showToast('这一步没有完成，请重新进入游戏再试', 3200);
  } finally {
    processing = false;
    app.classList.remove('is-busy');
    app.removeAttribute('aria-busy');
    if (state) renderAll();
  }
}

// ── 渲染 ─────────────────────────────────────────────────────────

const DIGIT_SEGMENTS = {
  a: [4.5, 4, 19.5, 4], b: [21, 6, 21, 19], c: [21, 24, 21, 37], d: [4.5, 39, 19.5, 39],
  e: [3, 24, 3, 37], f: [3, 6, 3, 19], g: [4.5, 21, 19.5, 21],
};
const DIGIT_GLYPHS = {
  '0': 'abcdef', '1': 'bc', '2': 'abdeg', '3': 'abcdg', '4': 'bcfg', '5': 'acdfg',
  '6': 'acdefg', '7': 'abc', '8': 'abcdefg', '9': 'abcdfg', '-': 'g',
};
const SVG_NS = 'http://www.w3.org/2000/svg';

function makeLedDigit(ch) {
  const svg = document.createElementNS(SVG_NS, 'svg');
  svg.setAttribute('viewBox', '0 0 24 42');
  svg.setAttribute('aria-hidden', 'true');
  const lit = new Set((DIGIT_GLYPHS[ch] || '').split(''));
  for (const [name, coords] of Object.entries(DIGIT_SEGMENTS)) {
    const line = document.createElementNS(SVG_NS, 'line');
    line.setAttribute('class', `seg${lit.has(name) ? ' on' : ''}`);
    ['x1', 'y1', 'x2', 'y2'].forEach((attr, i) => line.setAttribute(attr, String(coords[i])));
    svg.append(line);
  }
  return svg;
}

function setLed(id, value, color = 'green') {
  const el = $(id);
  const text = String(value);
  el.dataset.value = text;
  clear(el);
  for (const ch of text) {
    if (DIGIT_GLYPHS[ch]) el.append(makeLedDigit(ch));
  }
  el.classList.toggle('green', color !== 'red');
  el.classList.toggle('red', color === 'red');
  for (let length = 5; length <= 9; length += 1) {
    el.classList.toggle(`d${length}`, text.length === length || (length === 9 && text.length > 9));
  }
  const label = el.parentElement.querySelector('.label')?.textContent || '';
  el.setAttribute('aria-label', `${label} ${text}`);
}

// 一行要同时装下五个状态，金额可能从三四位长到千万。每次渲染按实际位数、
// 标签宽度和视口宽度重新分配字段宽度；空间足够时优先给数码管更大宽度，
// 只有多个金额同时变长时才统一收窄，绝不换行、省略或改成“万”。
function fitStatusHud() {
  const hud = document.querySelector('.hud');
  if (!hud) return;
  const metrics = Array.from(hud.querySelectorAll('.lcd')).map((el) => {
    const stat = el.parentElement;
    const style = getComputedStyle(stat);
    return {
      el,
      stat,
      n: Math.max(1, (el.dataset.value || '0').length),
      small: el.classList.contains('small'),
      labelWidth: stat.querySelector('.label').offsetWidth,
      gap: parseFloat(style.columnGap || style.gap) || 0,
      padding: (parseFloat(style.paddingLeft) || 0) + (parseFloat(style.paddingRight) || 0),
    };
  });
  const available = hud.clientWidth;
  let scale = 1;
  for (let attempt = 0; attempt < 24; attempt += 1) {
    let total = 0;
    for (const item of metrics) {
      const base = item.small
        ? (item.n <= 2 ? 9 : item.n === 3 ? 8.2 : item.n === 4 ? 7.4 : 6.6)
        : (item.n <= 4 ? 11 : Math.max(5, 11 - (item.n - 4) * 0.75));
      const width = Math.max(4.4, base * scale);
      const digitGap = Math.max(.2, (item.n <= 4 ? 1 : Math.max(.45, 1 - (item.n - 4) * .09)) * Math.max(.7, scale));
      for (const digit of item.el.querySelectorAll('svg')) digit.style.width = `${width.toFixed(2)}px`;
      item.el.style.gap = `${digitGap.toFixed(2)}px`;
      const demand = item.labelWidth + item.gap + item.padding + item.n * width + (item.n - 1) * digitGap + 1;
      item.stat.style.flexGrow = String(demand);
      total += demand;
    }
    if (total <= available) break;
    scale *= .94;
  }
}

// 固定交易壳：两栏永远留八行容量。行的具体高度只由屏幕可用高度和
// 其他固定模块决定，与当天实际上架几种、仓库里有几种完全无关；换站只换文字。
function fitShellRows() {
  if (app.hidden) return;
  const style = getComputedStyle(app);
  const px = (value) => parseFloat(value) || 0;
  const outerHeight = (selector) => {
    const el = document.querySelector(selector);
    const computed = getComputedStyle(el);
    return el.offsetHeight + px(computed.marginTop) + px(computed.marginBottom);
  };
  const contentHeight = app.clientHeight - px(style.paddingTop) - px(style.paddingBottom);
  const trade = document.querySelector('.trade');
  const tradeStyle = getComputedStyle(trade);
  const frameStyle = getComputedStyle(document.querySelector('.list-frame'));
  const titleHeight = document.querySelector('.ledger-title').offsetHeight;
  const headHeight = document.querySelector('.list-head').offsetHeight;
  const frameBorders = px(frameStyle.borderTopWidth) + px(frameStyle.borderBottomWidth);
  const fixed = outerHeight('.hud') + outerHeight('.map-box') + outerHeight('.services') + outerHeight('.footer')
    + px(tradeStyle.marginTop) + px(tradeStyle.marginBottom) + titleHeight + headHeight + frameBorders;
  const raw = (contentHeight - fixed) / 8;
  // 上限定在52px：末尾再让出一小截，高屏的留白随高度分配到地图/服务/底栏之间。
  const rowHeight = Math.max(31, Math.min(52, Math.floor(raw * 4) / 4));
  app.style.setProperty('--row-h', `${rowHeight}px`);
  app.dataset.rowHeight = String(rowHeight);
  app.dataset.rowFit = raw.toFixed(2);
}

function goodName(id) {
  return GOODS[id].name;
}

function renderStatus() {
  const elapsed = 40 - state.timeLeft;
  $('day-count').textContent = `${elapsed}/40天`;
  ticksEl.setAttribute('aria-valuenow', String(elapsed));
  ticksEl.setAttribute('aria-valuetext', `已过 ${elapsed}/40 天`);
  Array.from(ticksEl.children).forEach((tick, index) => tick.classList.toggle('on', index < elapsed));
  setLed('stat-cash', state.cash);
  setLed('stat-bank', state.bank);
  setLed('stat-debt', state.debt, 'red');
  setLed('stat-health', state.health);
  setLed('stat-fame', state.fame, state.fame < 60 ? 'red' : 'green');
  fitStatusHud();
  $('room-ratio').textContent = `${state.total}/${state.capacity}`;
}

function makeGoodsRow(classes, attrs, ...children) {
  return h('button', { class: `goods-row ${classes}`, type: 'button', ...attrs }, ...children);
}

function selectTradeSide(side, goodId) {
  if (processing || !state) return;
  if (side === 'market') {
    selectedMarketId = goodId;
    selectedRoomId = null;
  } else {
    selectedRoomId = goodId;
    selectedMarketId = null;
  }
  renderMarket();
  renderRoom();
  renderDealButtons();
}

function pruneTradeSelections() {
  if (selectedMarketId !== null && !state.prices[selectedMarketId]) selectedMarketId = null;
  if (selectedRoomId !== null && !state.inventory.some((item) => item.id === selectedRoomId)) selectedRoomId = null;
}

function resetTradeSelections() {
  selectedMarketId = null;
  selectedRoomId = null;
}

function renderDealButtons() {
  $('buy-btn').disabled = selectedMarketId === null;
  $('sell-btn').disabled = selectedRoomId === null;
}

function renderMarket() {
  clear(marketList);
  for (const good of GOODS) {
    const price = state.prices[good.id];
    if (!price) continue;
    const selected = selectedMarketId === good.id;
    const row = makeGoodsRow('market-cols', {
      dataset: { good: String(good.id) },
      role: 'option',
      'aria-selected': selected ? 'true' : 'false',
      'aria-label': `${good.name}，黑市价格 ${price} 元，${selected ? '已选中，点买进按钮填写数量' : '点按选中'}`,
    },
    h('span', { class: 'goods-name-cell' }, icon('money.png', 14), h('span', { class: 'name', text: good.name })),
    h('span', { class: 'price market-price', text: price }));
    if (selected) row.classList.add('is-selected');
    marketList.append(row);
  }
}

function renderRoom() {
  clear(roomList);
  if (!state.inventory.length) {
    roomList.append(h('div', { class: 'empty-list', text: '出租屋是空的' }));
    return;
  }
  state.inventory.forEach((item, index) => {
    const good = GOODS[item.id];
    const selected = selectedRoomId === item.id;
    const row = makeGoodsRow('room-cols', {
      dataset: { good: String(item.id), item: String(index) },
      role: 'option',
      'aria-selected': selected ? 'true' : 'false',
      'aria-label': `${good.name}，买进价格 ${item.avgCost} 元，数量 ${item.count}，${selected ? '已选中，点卖出按钮填写数量' : '点按选中'}`,
    },
    h('span', { class: 'goods-name-cell' }, icon('money.png', 14), h('span', { class: 'name', text: good.name })),
    h('span', { class: 'avg', text: item.avgCost }),
    h('span', { class: 'qty', text: item.count }));
    if (selected) row.classList.add('is-selected');
    roomList.append(row);
  });
}

function renderTravel() {
  const mapTitle = currentMapTitle(state);
  $('map-title').textContent = mapTitle;
  $('city-toggle').textContent = cityToggleLabel(state);
  // 原版切换只换地名、标题和按钮；手机版给同一组地点按钮换一套地表街格底纹，
  // 让“地铁图 / 地面图”一眼可辨，不改变任何地点编号、行程、行情或随机数。
  document.querySelector('.map-box').classList.toggle('is-ground', mapTitle === '北京市地面示意图');
  for (const place of LOCATIONS) {
    const button = document.querySelector(`.station[data-location="${place.id}"]`);
    const label = currentLocationLabel(state, place);
    const current = state.location === place.id;
    button.textContent = label;
    button.classList.toggle('is-current', current);
    if (current) button.setAttribute('aria-current', 'true');
    else button.removeAttribute('aria-current');
    button.setAttribute('aria-label', current ? `当前站：${label}` : `前往${label}，会过一天`);
  }
}

function renderAll() {
  if (!state) return;
  pruneTradeSelections();
  renderStatus();
  renderMarket();
  renderRoom();
  renderDealButtons();
  renderTravel();
}

// 底栏简讯：一次只展示一条原版标题。标题超宽才在标题窗口内匀速滚动；
// 原版时间在独立固定块中，永远不参与裁剪或滚动。
function parseTickerItems(raw) {
  const parts = String(raw || '').split('|').map((part) => part.trim());
  const items = [];
  for (let i = 0; i + 1 < parts.length; i += 2) {
    const headline = parts[i].replace(/^R(?=北京新闻)/, '');
    if (headline) items.push({ headline, time: parts[i + 1] });
  }
  return items;
}

function renderTickerItem() {
  if (!tickerItems.length) return;
  tickerRenderToken += 1;
  const token = tickerRenderToken;
  window.clearTimeout(tickerTimer);
  tickerTimer = 0;
  if (tickerAnimation) {
    try { tickerAnimation.cancel(); } catch (_) {}
  }
  tickerAnimation = null;
  const item = tickerItems[tickerIndex % tickerItems.length];
  tickerHeadline.textContent = item.headline;
  tickerTime.textContent = item.time;
  tickerEl.setAttribute('aria-label', `简讯：${item.headline}，时间 ${item.time}。点按暂停或继续。`);
  window.requestAnimationFrame(() => {
    if (token !== tickerRenderToken || tickerPaused || app.hidden) return;
    const overflow = Math.max(0, Math.ceil(tickerHeadline.scrollWidth - tickerHeadlineClip.clientWidth));
    let duration = 3200;
    if (overflow > 1) {
      duration = Math.min(9000, Math.max(3400, overflow * 32));
      if (!window.matchMedia('(prefers-reduced-motion: reduce)').matches && tickerHeadline.animate) {
        tickerAnimation = tickerHeadline.animate([
          { transform: 'translateX(0)', offset: 0 },
          { transform: 'translateX(0)', offset: .16 },
          { transform: `translateX(-${overflow}px)`, offset: .82 },
          { transform: `translateX(-${overflow}px)`, offset: 1 },
        ], { duration, easing: 'linear', fill: 'forwards' });
      }
    }
    window.clearTimeout(tickerTimer);
    tickerTimer = window.setTimeout(() => {
      if (tickerPaused) return;
      tickerIndex = (tickerIndex + 1) % tickerItems.length;
      renderTickerItem();
    }, duration + 1100);
  });
}

function stopTicker() {
  tickerRenderToken += 1;
  window.clearTimeout(tickerTimer);
  tickerTimer = 0;
  if (tickerAnimation) {
    try { tickerAnimation.cancel(); } catch (_) {}
  }
  tickerAnimation = null;
}

function startTicker() {
  if (!tickerItems.length || app.hidden) return;
  renderTickerItem();
}

function setTickerPaused(paused) {
  tickerPaused = Boolean(paused);
  tickerEl.classList.toggle('is-paused', tickerPaused);
  tickerEl.setAttribute('aria-pressed', tickerPaused ? 'true' : 'false');
  if (tickerPaused) {
    tickerRenderToken += 1;
    window.clearTimeout(tickerTimer);
    tickerTimer = 0;
    if (tickerAnimation) {
      try { tickerAnimation.pause(); } catch (_) {}
    }
  } else if (!app.hidden) {
    renderTickerItem();
  }
}

function renderTicker(raw = tickerText) {
  tickerItems = parseTickerItems(raw);
  if (!tickerItems.length) tickerItems = [{ headline: String(raw || '北京新闻'), time: '' }];
  tickerIndex = 0;
  stopTicker();
  renderTickerItem();
}

async function loadDocs() {
  try {
    const [tickerResponse, tipsResponse] = await Promise.all([
      fetch('assets/docs/ticker.txt'),
      fetch('assets/docs/tips.json'),
    ]);
    if (tickerResponse.ok) {
      tickerText = await tickerResponse.text();
      renderTicker();
    }
    if (tipsResponse.ok) tipsData = await tipsResponse.json();
  } catch (_) {
    renderTicker();
  }
}

// ── 基本交易流程 ─────────────────────────────────────────────────

async function performBuy(goodId) {
  const quote = buyQuote(state, goodId);
  if (quote.kind === 'error') {
    await runTimeline(quote.timeline);
    return;
  }
  const quantity = await quantityDialog({
    title: '买多少？',
    display: quote.display,
    max: quote.max,
    defaultQuantity: quote.defaultQuantity,
    min: 0,
    priceLabel: `单价 ${quote.price} 元 · 最多可买`,
    note: quote.houseHint,
    confirmLabel: '确  定',
    cancelLabel: '取  消',
  });
  if (quantity === null) return;
  await runTimeline(buy(state, goodId, quantity));
  selectedMarketId = null;
  selectedRoomId = null;
}

async function performSell(itemIndex) {
  const quote = sellQuote(state, itemIndex);
  if (quote.kind === 'error') {
    await runTimeline(quote.timeline);
    return;
  }
  const quantity = await quantityDialog({
    title: '卖多少？',
    display: quote.display,
    max: quote.max,
    defaultQuantity: quote.defaultQuantity,
    min: 0,
    priceLabel: `今日黑市价 ${quote.price} 元 · 持有`,
    confirmLabel: '确 定',
    cancelLabel: '放 弃',
  });
  if (quantity === null) return;
  await runTimeline(sell(state, itemIndex, quantity));
  selectedMarketId = null;
  selectedRoomId = null;
}

async function performTravel(destination) {
  if (destination === state.location) return;
  const result = travelTo(state, destination, rng, scores);
  await runTimeline(result.timeline);
}

// ── 银行、医院、邮局、租房、网吧、机场 ────────────────────────────

async function openBank() {
  await runTimeline(serviceEntry(state, 'bank'));
  const greeting = `客户您好! 您的现金是${state.cash}, 您的存款是${state.bank}. 请问您要...`;
  const choice = await openDialog({
    title: '银行！',
    dismissValue: 'withdraw',
    body: h('p', { class: 'bank-greeting', text: greeting }),
    buttons: [
      { label: '存  钱', value: 'deposit', primary: true },
      { label: '取  钱', value: 'withdraw' },
      { label: '离  开', value: 'leave' },
    ],
  });
  if (!choice || choice === 'leave') return;
  const direction = choice === 'deposit' ? 'deposit' : 'withdraw';
  const quote = bankQuote(state, direction);
  const amount = await quantityDialog({
    title: '现金交易',
    display: direction === 'deposit' ? '您存多少钱?' : '您提走多少钱?',
    max: quote.max,
    defaultQuantity: quote.defaultQuantity,
    min: 0,
    confirmLabel: '确认交易',
    cancelLabel: '取消交易',
    priceLabel: direction === 'deposit' ? '最多可存' : '最多可取',
  });
  // 原版在存取子框取消后，外层银行也一并关闭。
  if (amount === null) return;
  await runTimeline(bankTransfer(state, direction, amount));
}

async function openHospital() {
  await runTimeline(serviceEntry(state, 'hospital'));
  const quote = hospitalQuote(state);
  if (quote.kind === 'message') {
    await runTimeline(quote.timeline);
    return;
  }
  const points = await quantityDialog({
    title: '在医院里',
    iconSrc: 'assets/images/hosp.png',
    display: quote.display,
    max: quote.max,
    defaultQuantity: quote.defaultQuantity,
    min: 1,
    priceLabel: '可治疗点数',
    note: '坚决抵制腐败！每个健康点数俺只收您3500元红包。”',
    confirmLabel: '确 认',
    cancelLabel: '你太黑了!俺告你去!',
  });
  if (points === null) return;
  await runTimeline(treat(state, points));
}

async function openPostOffice() {
  await runTimeline(serviceEntry(state, 'postoffice'));
  const visit = postOfficeVisit(state);
  if (visit.kind === 'message') {
    await runTimeline(visit.timeline);
    return;
  }
  const amount = await quantityDialog({
    title: '给村长还钱',
    display: postDebtMessage(state),
    max: visit.max,
    defaultQuantity: visit.max,
    min: 0,
    priceLabel: '本次最多能还',
    confirmLabel: '确  定',
    cancelLabel: '缓几天吧',
  });
  if (amount === null) return;
  await runTimeline(repay(state, amount));
}

async function openAgency() {
  const visit = rentalVisit(state);
  if (visit.kind === 'message') {
    await runTimeline(visit.timeline);
    return;
  }
  const text = [
    '欢迎来到北京“扁子居”租房中介公司!',
    '我们的理念：免费看房，成交补款，童叟全欺，无耻无畏!',
    visit.say1,
    visit.say2,
  ];
  const accepted = await openDialog({
    title: '租房中介',
    dismissValue: false,
    body: h('div', { class: 'dialog-message' }, text.map((line) => h('p', { text: line }))),
    buttons: [
      { label: '怕上当，下次吧', value: false },
      { label: '成  交', value: true, primary: true },
    ],
  });
  await runTimeline(rental(state, accepted === true));
}

async function openWangba() {
  const entered = enterWangba(state);
  if (entered.kind === 'message') {
    await runTimeline(entered.timeline);
    return;
  }
  const content = h('div', { class: 'doc-layout' },
    h('p', { class: 'dialog-lead', text: '请您在网吧选择做什么：' }),
    h('p', { class: 'dialog-message', text: '给本游戏作者写信' }),
    h('p', { class: 'doc-original', text: 'mailto:guoxh@hotmail.com' }),
    h('p', { class: 'dialog-message', text: '参加讨论组，得到最新版本和最新信息。' }),
    h('p', { class: 'doc-original', text: 'http://groups.yahoo.com/group/BeijingHell' }),
    h('p', { class: 'dialog-message', text: '访问“北京浮生记”主页' }),
    h('ul', { class: 'old-web-links' },
      h('li', { text: 'http://www.guoly.com' }),
      h('li', { text: 'http://guolycomtypeb.51.net' })),
    h('p', { class: 'dialog-message', text: '游戏相关：免费游戏 / 游戏开发' }),
    h('ul', { class: 'old-web-links' },
      h('li', { text: 'http://www.freegames.com' }),
      h('li', { text: 'http://www.gamedev.net/' })),
    h('p', { class: 'dialog-note', text: '以上是原版网吧页面里留下的旧网址与旧日文字。' }));
  await openDialog({
    title: '街头网吧',
    wide: true,
    dismissValue: true,
    body: content,
    buttons: [{ label: '离开网吧', value: true, primary: true }],
  });
  await runTimeline(leaveWangba(state, rng));
}

async function openAirport() {
  await runTimeline(serviceEntry(state, 'airport'));
  const lines = [
    '您想飞到美国，在全球建立贸易网？',
    '即将到来的2.0版本中，您可以在世界各大城市（纽约、东京、伦敦、巴黎、上海、孟买、新加坡和朝鲜的平壤）间从事国际贸易。',
    '给朝鲜卖粮食？从巴黎倒化妆品？在纽约卖印度特产？还是到新加坡进口东南亚水果？',
    '最刺激的恐怕是在东京!  倒卖日本特产----“死不认帐药”和“卑鄙丸子”? ',
  ];
  await showSimpleMessage('首都机场', lines, { buttonLabel: 'OK', wide: true, sheet: false });
}

async function openService(service) {
  if (service === 'bank') await openBank();
  else if (service === 'hospital') await openHospital();
  else if (service === 'postoffice') await openPostOffice();
  else if (service === 'agency') await openAgency();
  else if (service === 'wangba') await openWangba();
  else if (service === 'airport') await openAirport();
}

async function showBoss() {
  while (true) {
    const result = await openDialog({
      title: '写作',
      plainTitle: true,
      wide: true,
      sheet: true,
      dismissValue: 'close',
      body: h('pre', { class: 'boss-sheet', text: BOSS_TEXT }),
      buttons: [
        { label: '存 盘', value: 'save', disabled: true },
        { label: '拼写检查', value: 'spell' },
        { label: '确 定', value: 'close', primary: true },
      ],
    });
    if (result !== 'spell') return;
    await showSimpleMessage('北京浮生记', '拼写检查建议：“空气清香”改为“空气清新”\n“老板”改为“老板娘”。', {
      plainTitle: true,
      wide: true,
      buttonLabel: '确  定',
    });
  }
}

async function openSettings() {
  let closeBox;
  let hackBox;
  const result = await openDialog({
    title: '游戏设置',
    dismissValue: false,
    body: h('div', {},
      h('label', { class: 'form-check' }, (hackBox = h('input', { type: 'checkbox', checked: state.hackActs })), h('span', { text: '允许黑客攻击银行网络' })),
      h('p', { class: 'form-help', text: '您的存款可能疯狂减少或者增加，小心为妙。' }),
      h('label', { class: 'form-check' }, (closeBox = h('input', { type: 'checkbox', checked: state.closeSound })), h('span', { text: '关闭声音' })),
      h('p', { class: 'dialog-note', text: '设置只在点“确定”后生效。开始新游戏会把黑客开关恢复为关闭；关闭声音与原版一样会保留。' })),
    buttons: [
      { label: '取  消', value: false },
      { label: '确  定', value: true, primary: true },
    ],
  });
  if (result === true) {
    state.closeSound = closeBox.checked;
    state.hackActs = hackBox.checked;
  }
}

// ── 榜单与结算 ───────────────────────────────────────────────────

function scoreTable(rows, highlightIndex = -1) {
  const tbody = h('tbody');
  rows.forEach((row, index) => {
    const tr = h('tr', { class: index === highlightIndex ? 'is-mine' : '' },
      h('td', { class: 'rank', text: SCORE_RANKS[index] }),
      h('td', { class: 'name', text: row.name }),
      h('td', { class: 'money', text: String(row.score) }),
      h('td', { text: String(row.health) }),
      h('td', { class: 'fame', text: row.fame }));
    tbody.append(tr);
  });
  return h('div', { class: 'score-wrap' },
    h('table', { class: 'score-table' },
      h('thead', {}, h('tr', {},
        h('th', { text: '名次' }), h('th', { text: '姓名' }), h('th', { text: '金钱' }),
        h('th', { text: '健康程度' }), h('th', { text: '名声' }))),
      tbody));
}

async function showScores(rows, highlightIndex = -1) {
  await openDialog({
    title: '高手榜',
    wide: true,
    sheet: true,
    dismissValue: true,
    body: h('div', {},
      h('p', { class: 'dialog-lead', text: '北京浮生高手前10名' }),
      scoreTable(rows, highlightIndex),
      h('p', { class: 'score-foot', text: '成绩保存在本机、本游戏的本地存储中。原版没有局中存档。' })),
    buttons: [{ label: 'OK', value: true, primary: true }],
  });
}

async function askWinnerName(settlement) {
  const input = h('input', {
    class: 'name-input', type: 'text', maxlength: 20, autocomplete: 'off', spellcheck: 'false',
    placeholder: '大名（可留空）', 'aria-label': '请输入您的大名',
  });
  const body = h('div', {},
    h('div', { class: 'congrats' },
      h('p', { text: '恭喜恭喜! “北京金钱年鉴”通知您：' }),
      h('p', { text: `您的财富${settlement.score}人民币已经进入北京富人前${settlement.rank + 1}名。` }),
      h('p', {}, '您还被授予“', h('strong', { text: settlement.award }), '”。'),
      h('p', { text: '历史将永远记住您白手起家、劳动致富的光辉事迹。' })),
    h('label', { class: 'name-field' }, h('span', { text: '请输入您的大名：' }), input));
  await openDialog({
    title: '恭喜',
    dismissible: false,
    sheet: true,
    body,
    buttons: [{ label: 'OK', value: true, primary: true }],
  });
  return input.value.slice(0, 20);
}

async function handleSettlement(settlement) {
  if (settlement.kind === 'broke') {
    await returnToSplash();
    return;
  }
  let selected = -1;
  if (settlement.qualifies) {
    const name = await askWinnerName(settlement);
    const inserted = insertScore(scores, {
      name,
      score: settlement.score,
      health: settlement.health,
      fame: settlement.fame,
    });
    scores = inserted.highscores;
    selected = inserted.selected;
    saveScores();
  }
  await showScores(scores, selected);
  if (settlement.bigScoreMessage) await showNews(settlement.bigScoreMessage);
  if (settlement.replayPrompt) {
    const again = await showConfirm('嗨, 再玩一把吗?');
    if (again) {
      startNewGame(state, rng);
      resetTradeSelections();
      renderAll();
      return;
    }
  }
  await returnToSplash();
}

// ── 原版资料馆 ───────────────────────────────────────────────────

async function showArchive() {
  await docsReady;
  let activeArchiveTab = 'images';
  let page = 0;
  const PAGE_SIZE = 9;
  const allAudio = [
    ...RUNTIME_AUDIO.map((item) => ({ ...item, active: true })),
    ...ARCHIVE_AUDIO.map((item) => ({ ...item, active: false })),
  ];
  let contentHost;
  let tabsHost;
  const body = h('div', { class: 'archive-shell' },
    h('p', { class: 'archive-top', text: '这里收藏着《北京浮生记》原版源码中保存的旧画面与声音：有未及采用的界面设想，也有曾经在游戏里响起、后来又静静留下的声音。它们都是那段岁月的一部分。点开一张图，放一段声音，慢慢找回当年的感觉。' }),
    (tabsHost = h('div', { class: 'archive-tabs', role: 'tablist', 'aria-label': '原版资料分类' })),
    (contentHost = h('div', { class: 'archive-content' })));

  function stopPlaybackButKeepView() {
    archivePlayToken += 1;
    if (archiveAudio) {
      try { archiveAudio.pause(); archiveAudio.currentTime = 0; } catch (_) {}
    }
    archivePlaying = null;
  }

  function closeArchiveViewer(restoreFocus = true) {
    if (!archiveViewer) return;
    const { layer, opener } = archiveViewer;
    archiveViewer = null;
    layer.remove();
    modalDialog.inert = false;
    modalDialog.removeAttribute('aria-hidden');
    if (restoreFocus && opener && opener.isConnected) {
      window.requestAnimationFrame(() => {
        try { opener.focus({ preventScroll: true }); } catch (_) {}
      });
    }
  }

  function openArchiveViewer(index, opener) {
    if (archiveViewer) closeArchiveViewer(false);
    let current = index;
    const total = ARCHIVE_IMAGES.length;
    const heading = h('div', { class: 'archive-viewer-heading', id: 'archive-viewer-heading' });
    const image = h('img', { class: 'archive-viewer-image', alt: '', draggable: 'false' });
    const caption = h('strong', { class: 'archive-viewer-caption' });
    const note = h('span', { class: 'archive-viewer-note' });
    const counter = h('span', { class: 'archive-viewer-counter', 'aria-live': 'polite' });
    const previous = h('button', { class: 'win-btn archive-viewer-prev', type: 'button', text: '‹ 上一张' });
    const next = h('button', { class: 'win-btn archive-viewer-next', type: 'button', text: '下一张 ›' });
    const close = h('button', { class: 'dialog-close archive-viewer-close', type: 'button', 'aria-label': '关闭大图', text: '×' });
    const panel = h('div', { class: 'archive-viewer-panel' },
      h('div', { class: 'archive-viewer-bar' }, heading, close),
      h('div', { class: 'archive-viewer-stage' }, image),
      h('div', { class: 'archive-viewer-info' }, caption, note),
      h('div', { class: 'archive-viewer-nav' }, previous, counter, next));
    const layer = h('div', {
      class: 'archive-viewer', role: 'dialog', 'aria-modal': 'true',
      'aria-labelledby': 'archive-viewer-heading', tabindex: '-1',
    }, panel);
    const paint = () => {
      const item = ARCHIVE_IMAGES[current];
      heading.textContent = `旧稿图像 · ${current + 1} / ${total}`;
      counter.textContent = `${current + 1} / ${total}`;
      image.src = `assets/archive/images/${item.file}`;
      image.alt = item.title;
      caption.textContent = item.title;
      note.textContent = item.note;
      previous.disabled = current === 0;
      next.disabled = current === total - 1;
    };
    const step = (delta) => {
      const target = Math.max(0, Math.min(total - 1, current + delta));
      if (target === current) return;
      current = target;
      paint();
    };
    previous.addEventListener('click', () => step(-1));
    next.addEventListener('click', () => step(1));
    close.addEventListener('click', () => closeArchiveViewer(true));
    layer.addEventListener('click', (event) => {
      if (event.target === layer) closeArchiveViewer(true);
    });
    archiveViewer = { layer, opener, close: closeArchiveViewer, previous: () => step(-1), next: () => step(1) };
    modalDialog.inert = true;
    modalDialog.setAttribute('aria-hidden', 'true');
    modalLayer.append(layer);
    paint();
    window.requestAnimationFrame(() => {
      try { close.focus({ preventScroll: true }); } catch (_) {}
    });
  }

  function renderArchive() {
    clear(tabsHost);
    for (const [id, label] of [['images', '旧稿图像'], ['audio', '原声留声机'], ['tips', '旧版提示'], ['draft', '旧版文稿']]) {
      const tab = h('button', {
        class: `win-btn archive-tab${activeArchiveTab === id ? ' is-active' : ''}`,
        type: 'button', role: 'tab', 'aria-selected': activeArchiveTab === id ? 'true' : 'false', text: label,
      });
      tab.addEventListener('click', () => {
        stopPlaybackButKeepView();
        activeArchiveTab = id;
        page = 0;
        renderArchive();
      });
      tabsHost.append(tab);
    }
    clear(contentHost);
    if (activeArchiveTab === 'images') {
      const grid = h('div', { class: 'archive-grid' });
      for (const item of ARCHIVE_IMAGES) {
        const card = h('button', {
          class: 'archive-card', type: 'button', 'aria-label': `放大欣赏：${item.title}`,
        },
          h('img', { src: `assets/archive/images/${item.file}`, alt: item.title, loading: 'lazy', draggable: 'false' }),
          h('span', { class: 'archive-caption' }, item.title, h('small', { text: item.note })));
        const index = ARCHIVE_IMAGES.indexOf(item);
        card.addEventListener('click', () => openArchiveViewer(index, card));
        grid.append(card);
      }
      contentHost.append(grid);
      return;
    }
    if (activeArchiveTab === 'tips') {
      const host = h('div', {});
      const tipSets = [
        ['root', '提示稿一 · 20 条'],
        ['product', '提示稿二 · 24 条（条目最全）'],
        ['release', '提示稿三 · 22 条'],
      ];
      const hasTips = tipSets.some(([key]) => Array.isArray(tipsData?.[key]) && tipsData[key].length);
      if (!hasTips) host.append(h('p', { class: 'dialog-message', text: '提示原文暂不可用。' }));
      if (hasTips) {
        host.append(h('div', { class: 'tip-toolbar' },
          h('span', { class: 'tip-title-icon' }, h('img', { src: 'assets/images/lightbulb.png', width: 30, height: 30, alt: '原版提示灯泡' })),
          h('span', { text: '“发财之日积月累”：原版留下的三份提示稿，翻给还记得它们的你。' })));
      }
      for (const [key, label] of tipSets) {
        const rows = Array.isArray(tipsData?.[key]) ? tipsData[key] : [];
        if (!rows.length) continue;
        const section = h('section', { class: 'tip-section' }, h('h4', { text: `${label}` }));
        for (const fields of rows) {
          const main = fields[0] || '';
          const source = fields.slice(1).filter(Boolean).join(' · ');
          section.append(h('blockquote', { class: 'tip-item' },
            h('p', { text: main }),
            source ? h('footer', { text: `—— ${source}` }) : null));
        }
        host.append(section);
      }
      host.append(h('p', { class: 'dialog-note', text: '“发财之日积月累”曾是旧版界面的提示页。后来它不再出现在游戏里，但那些当年写下的话还留在这里。' }));
      contentHost.append(host);
      return;
    }
    if (activeArchiveTab === 'draft') {
      contentHost.append(
        h('p', { class: 'dialog-lead', text: '这是更早一版的《北京浮生记》游戏简介（Version 1.1.0，Build 0102）。后来的版本调整了数值、菜单与措辞，这一页仍保留它当初的样子。' }),
        h('iframe', {
          class: 'doc-frame', src: 'assets/docs/old-help-v1.1.html',
          title: '北京浮生记 v1.1 游戏简介历史稿', sandbox: '', loading: 'lazy',
        }));
      return;
    }
    if (!archiveAudio) {
      archiveAudio = new Audio();
      archiveAudio.preload = 'auto';
    }
    const totalPages = Math.max(1, Math.ceil(allAudio.length / PAGE_SIZE));
    page = Math.max(0, Math.min(totalPages - 1, page));
    const list = h('div', {});
    for (const item of allAudio.slice(page * PAGE_SIZE, page * PAGE_SIZE + PAGE_SIZE)) {
      const playButton = h('button', { class: 'win-btn play-sound', type: 'button' }, archivePlaying === item.name ? '■ 停止' : '▶ 试听');
      const row = h('div', { class: `sound-item${archivePlaying === item.name ? ' is-active' : ''}` },
        playButton,
        h('div', { class: 'sound-meta' },
          h('span', { class: 'sound-name', text: item.name }),
          h('span', { class: 'sound-desc', text: item.note })));
      playButton.addEventListener('click', () => {
        if (archivePlaying === item.name) {
          stopPlaybackButKeepView();
          renderArchive();
          return;
        }
        stopPlaybackButKeepView();
        archivePlaying = item.name;
        const attempt = archivePlayToken;
        const path = item.active
          ? `${SOUND_ROOT}${item.name.toLowerCase()}`
          : `${ARCHIVE_SOUND_ROOT}${item.name}`;
        try {
          archiveAudio.src = path;
          archiveRerender = renderArchive;
          archiveAudio.addEventListener('ended', () => {
            if (attempt !== archivePlayToken) return;
            archivePlaying = null;
            if (archiveRerender) archiveRerender();
          }, { once: true });
          const promise = archiveAudio.play();
          if (promise && typeof promise.catch === 'function') {
            promise.catch((error) => {
              if (attempt !== archivePlayToken) return; // 已被下一次试听/关闭替换，旧请求的 reject 不得改写新状态
              archivePlaying = null;
              if (error?.name !== 'AbortError') showToast('这段原声音频无法在当前设备解码');
              renderArchive();
            });
          }
        } catch (_) {
          archivePlaying = null;
          showToast('这段原声音频无法在当前设备解码');
        }
        renderArchive();
      });
      list.append(row);
    }
    contentHost.append(list);
    if (totalPages > 1) {
      const prev = h('button', { class: 'win-btn', type: 'button', disabled: page === 0, text: '上一页' });
      const next = h('button', { class: 'win-btn', type: 'button', disabled: page >= totalPages - 1, text: '下一页' });
      prev.addEventListener('click', () => { stopPlaybackButKeepView(); page -= 1; renderArchive(); });
      next.addEventListener('click', () => { stopPlaybackButKeepView(); page += 1; renderArchive(); });
      contentHost.append(h('div', { class: 'archive-pager' }, prev, h('span', { text: `${page + 1} / ${totalPages}` }), next));
    }
  }

  renderArchive();
  await openDialog({
    title: '原版资料馆',
    wide: true,
    sheet: true,
    dismissValue: true,
    body,
    buttons: [{ label: '返 回', value: true, primary: true }],
    onClose: () => {
      closeArchiveViewer(false);
      stopArchiveAudio();
      if (archiveAudio) archiveAudio.src = '';
    },
  });
}

async function showHelpDoc() {
  const frame = h('iframe', {
    class: 'doc-frame',
    src: 'assets/docs/help.html',
    title: '北京浮生记 V1.2.2 文档',
    sandbox: '',
    loading: 'lazy',
  });
  await openDialog({
    title: '北京浮生记 V1.2.2 文档',
    wide: true,
    sheet: true,
    dismissValue: true,
    body: frame,
    buttons: [{ label: '关上文档', value: true, primary: true }],
  });
}

// ── 菜单 ─────────────────────────────────────────────────────────

function menuItem(label, detail, action, finish, extraClass = '') {
  const button = h('button', { class: `win-btn menu-item ${extraClass}`, type: 'button' },
    h('span', { text: label }),
    detail ? h('small', { text: detail }) : null);
  button.addEventListener('click', () => finish(action));
  return button;
}

function buildMenu(finish) {
  const wrap = h('div', {});
  function group(title, items) {
    wrap.append(h('section', { class: 'menu-group' },
      h('h3', { class: 'menu-heading', text: title }),
      h('div', { class: 'menu-list' }, items.map(([label, detail, action, extra]) => menuItem(label, detail, action, finish, extra)))));
  }
  group('系统', [
    ['新游戏', '放弃本局重新开始', 'newgame'],
    ['高手排行', '本机前十名', 'scores'],
    ['游戏设置', '声音、黑客开关', 'settings'],
    ['退出', '按原版结算本局', 'exit', 'btn-danger'],
  ]);
  group('重要场所', [
    ['银行', '存款年息 / 交易', 'bank'],
    ['邮局', '给村长还钱', 'postoffice'],
    ['医院', '治疗 3500 元/点', 'hospital'],
    ['机场', '原版 2.0 预告', 'airport'],
    ['租房中介', '扩大出租屋', 'agency'],
    ['网吧', '前三次有广告费', 'wangba'],
  ]);
  group('帮助', [
    ['北京简介', '原版说明', 'beijing'],
    ['游戏故事', '开场原文', 'story'],
    ['游戏文档', '离线原版帮助', 'docs'],
    ['关于本游戏', '作者与移植说明', 'about'],
  ]);
  wrap.append(h('section', { class: 'menu-group' },
    h('h3', { class: 'menu-heading', text: '原版资料馆' }),
    h('div', { class: 'menu-list' },
      menuItem('旧稿与原声', '旧日画面与原声，点开慢慢欣赏', 'archive', finish, 'full'))));
  wrap.append(h('p', { class: 'menu-note', text: '原版没有局中存档。退出菜单会按原版直接结算；从启动器暂停菜单退出则直接结束本局。' }));
  return wrap;
}

async function handleMenuAction(action) {
  if (!action) return;
  if (action === 'newgame') {
    if ((40 - state.timeLeft) >= 3) {
      const yes = await showConfirm('您正在玩一个游戏，要放弃它并开始新的吗?');
      if (!yes) return;
    }
    startNewGame(state, rng);
    resetTradeSelections();
    renderAll();
  } else if (action === 'scores') {
    await showScores(scores);
  } else if (action === 'settings') {
    await openSettings();
  } else if (action === 'exit') {
    await runTimeline(exitRun(state, rng, scores));
  } else if (['bank', 'hospital', 'postoffice', 'agency', 'wangba', 'airport'].includes(action)) {
    await openService(action);
  } else if (action === 'beijing') {
    await showSimpleMessage('北京介绍', [
      '北京简介',
      '北京是具有3000多年建城史和800多年建都史的世界历史文化名城。',
      '它地处华北大平原北端，市中心位于北纬39度56分，东经116度20分。',
      '北京环境污染严重。最近几年的治理非常有成效，有时半夜甚至能够看见夜空中的星星。',
    ], { buttonLabel: 'OK', wide: true });
  } else if (action === 'story') {
    await showSimpleMessage('“北京浮生记”的故事', [
      '您扮演一位从外地到北京谋生的青年。一开始，您只有2000元钱，并且还欠村长（一个流氓头子）5500元 债务。这些债务每天的利息高达10%.如果不及时还清，村长会叫在北京的老乡们来扁您，您可能牺牲在北京街头。',
      '您决定在北京各地铁口黑市倒卖各种物品来发财致富，不仅还掉债务，而且要荣登北京富人排行榜.',
      '您将体念在北京卖盗版VCD和走私汽车的刺激以及我们这个时代才有的搞笑事件。',
      '您只能在北京呆40天，每次奔走一个黑市算一天。一开始，您租的房子只能放100个东西。 您会在北京遭遇到各种事件，您需要与流氓、小偷、凶手、贪官、骗子等斗智斗勇，还需要在北京恶劣的自然环境下设法生存下来。',
    ], { buttonLabel: '继续游戏', wide: true });
  } else if (action === 'docs') {
    await showHelpDoc();
  } else if (action === 'about') {
    const aboutBody = h('div', { class: 'dialog-message' },
      h('p', { text: ABOUT_TEXT }),
      h('img', { class: 'legacy-email', src: 'assets/images/email.png', width: 149, height: 17, alt: '原版关于框的旧邮箱图片', draggable: 'false' }),
      h('p', { class: 'dialog-note', text: '原版留下的旧联系图。' }));
    await openDialog({
      title: '关于北京浮生记',
      wide: true,
      iconSrc: 'assets/images/logo.png',
      dismissValue: true,
      body: aboutBody,
      buttons: [{ label: '确 定', value: true, primary: true }],
    });
  } else if (action === 'archive') {
    await showArchive();
  }
}

// ── 开场、退出、事件绑定 ──────────────────────────────────────────

function runSplashIntro() {
  window.clearTimeout(splashIntroTimer);
  splashIntroToken += 1;
  const token = splashIntroToken;
  const statusEl = $('splash-status');
  const enterButton = $('enter-game');
  enterButton.disabled = true;
  enterButton.textContent = '开始游戏 >>';
  statusEl.textContent = '';
  let step = 0;
  const tick = () => {
    if (token !== splashIntroToken) return;
    if (step < SPLASH_STATUS_LINES.length) {
      statusEl.textContent = SPLASH_STATUS_LINES[step];
      step += 1;
      splashIntroTimer = window.setTimeout(tick, 250);
    } else {
      statusEl.textContent = '游戏初始化完毕,准备进入北京...';
      enterButton.disabled = false;
    }
  };
  splashIntroTimer = window.setTimeout(tick, 140);
}

async function returnToSplash() {
  stopTicker();
  stopGameAudio();
  if (archiveViewer) archiveViewer.close(false);
  stopArchiveAudio();
  state = null;
  rng = null;
  resetTradeSelections();
  app.hidden = true;
  modalLayer.hidden = true;
  splash.hidden = false;
  tickerPaused = false;
  tickerEl.classList.remove('is-paused');
  tickerEl.setAttribute('aria-pressed', 'false');
  window.scrollTo(0, 0);
  splash.scrollTop = 0;
  scores = loadScores();
  processing = false;
  runSplashIntro();
}

async function enterGame() {
  if (processing) return;
  processing = true;
  splashIntroToken += 1;
  window.clearTimeout(splashIntroTimer);
  $('enter-game').disabled = true;
  try {
    rng = new CrtRandom(seedFromTime());
    state = createGame(rng);
    scores = loadScores();
    // 防止 Android WebView 的同一触摸在开屏消失后穿透到下面的邮局按钮。
    // 这 300ms 只影响层切换，不推进日期、行情、事件或随机数。
    await new Promise((resolve) => window.setTimeout(resolve, 300));
    splash.hidden = true;
    app.hidden = false;
    fitShellRows();
    preloadRuntimeAudio();
    resetTradeSelections();
    tickerPaused = false;
    tickerEl.classList.remove('is-paused');
    tickerEl.setAttribute('aria-pressed', 'false');
    renderAll();
    startTicker();
  } finally {
    processing = false;
  }
}

$('enter-game').addEventListener('click', enterGame);

$('menu-btn').addEventListener('click', () => {
  perform(async () => {
    const action = await openDialog({
      title: '北京浮生记',
      sheet: true,
      dismissValue: null,
      body: buildMenu,
    });
    await handleMenuAction(action);
  });
});

marketList.addEventListener('click', (event) => {
  const row = event.target.closest('[data-good]');
  if (!row || processing || !state) return;
  const goodId = Number(row.dataset.good);
  selectTradeSide('market', goodId);
});

roomList.addEventListener('click', (event) => {
  const row = event.target.closest('[data-good]');
  if (!row || processing || !state) return;
  selectTradeSide('room', Number(row.dataset.good));
});

$('buy-btn').addEventListener('click', () => {
  if (processing || selectedMarketId === null) return;
  const goodId = selectedMarketId;
  perform(() => performBuy(goodId));
});

$('sell-btn').addEventListener('click', () => {
  if (processing || selectedRoomId === null || !state) return;
  const index = state.inventory.findIndex((item) => item.id === selectedRoomId);
  if (index < 0) return;
  perform(() => performSell(index));
});

for (const button of document.querySelectorAll('.station')) {
  button.addEventListener('click', () => {
    if (processing) return;
    const destination = Number(button.dataset.location);
    perform(() => performTravel(destination));
  });
}

$('city-toggle').addEventListener('click', () => {
  if (processing) return;
  perform(async () => {
    toggleCity(state);
    renderAll();
  });
});

for (const button of document.querySelectorAll('[data-service]')) {
  button.addEventListener('click', () => {
    if (processing) return;
    perform(() => openService(button.dataset.service));
  });
}

$('boss-btn').addEventListener('click', () => {
  if (processing) return;
  perform(showBoss);
});

$('ticker-toggle').addEventListener('click', () => {
  setTickerPaused(!tickerPaused);
});

document.addEventListener('keydown', (event) => {
  if (archiveViewer) {
    if (event.key === 'Escape') {
      event.preventDefault();
      archiveViewer.close(true);
    } else if (event.key === 'ArrowLeft') {
      event.preventDefault();
      archiveViewer.previous();
    } else if (event.key === 'ArrowRight') {
      event.preventDefault();
      archiveViewer.next();
    } else if (event.key === 'Tab') {
      const buttons = Array.from(archiveViewer.layer.querySelectorAll('button:not([disabled])'));
      if (buttons.length) {
        const first = buttons[0];
        const last = buttons[buttons.length - 1];
        const active = document.activeElement;
        if (!archiveViewer.layer.contains(active)) {
          event.preventDefault();
          first.focus();
        } else if (event.shiftKey && active === first) {
          event.preventDefault();
          last.focus();
        } else if (!event.shiftKey && active === last) {
          event.preventDefault();
          first.focus();
        }
      }
    }
    return;
  }
  if (event.key === 'Escape' && modalState) {
    event.preventDefault();
    // 各对话框自己定义关闭/取消值；Esc 只对可关闭的当前模态生效。
    const closeButton = modalDialog.querySelector('.dialog-close');
    if (closeButton) closeButton.click();
  }
});

clear(ticksEl);
for (let i = 0; i < 40; i += 1) ticksEl.append(h('i', {}));
renderTicker();
runSplashIntro();
docsReady = loadDocs();
window.addEventListener('resize', () => {
  fitGameStage();
  if (!state) return;
  fitShellRows();
  fitStatusHud();
  if (!tickerPaused) renderTickerItem();
});
// 防止页面隐藏时系统把进行中的长音效留下来；游戏状态不依赖定时器。
document.addEventListener('visibilitychange', () => {
  if (document.hidden && archiveAudio) {
    archivePlayToken += 1;
    try { archiveAudio.pause(); } catch (_) {}
    archivePlaying = null;
    if (archiveRerender) archiveRerender();
  }
});
void docsReady;
