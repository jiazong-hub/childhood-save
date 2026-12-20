// 《北京浮生记》v1.2.2 的原版数据表（.js 以便现有 Android WebView MIME 表直接提供）。
// 本文件的名称、数值、顺序与文案均来自参考源码；请勿在这里重新平衡或润色。

export const GOODS = Object.freeze([
  Object.freeze({ id: 0, name: '进口香烟', base: 100, span: 350 }),
  Object.freeze({ id: 1, name: '走私汽车', base: 15000, span: 15000 }),
  Object.freeze({ id: 2, name: '盗版VCD、游戏', base: 5, span: 50 }),
  Object.freeze({ id: 3, name: '假白酒（剧毒！）', base: 1000, span: 2500 }),
  Object.freeze({ id: 4, name: '《上海小宝贝》（禁书）', base: 5000, span: 9000 }),
  Object.freeze({ id: 5, name: '进口玩具', base: 250, span: 600 }),
  Object.freeze({ id: 6, name: '水货手机', base: 750, span: 750 }),
  Object.freeze({ id: 7, name: '伪劣化妆品', base: 65, span: 180 }),
]);

// Message: { freq, msg, drug, plus, minus, add }
// plus/minus 是原版的乘法、整除；add 是免费增加的件数。
export const COMMERCIAL_EVENTS = Object.freeze([
  Object.freeze({ freq: 170, msg: '专家提议提高大学生“动手素质”，进口玩具颇受欢迎!', drug: 5, plus: 2, minus: 0, add: 0 }),
  Object.freeze({ freq: 139, msg: '有人自豪地说：生病不用打针吃药，喝假白酒（剧毒）就可以!', drug: 3, plus: 3, minus: 0, add: 0 }),
  Object.freeze({ freq: 100, msg: '医院的秘密报告：“《上海小宝贝》功效甚过伟哥”!', drug: 4, plus: 5, minus: 0, add: 0 }),
  Object.freeze({ freq: 41, msg: '文盲说：“2000年诺贝尔文学奖？呸！不如盗版VCD港台片。”', drug: 2, plus: 4, minus: 0, add: 0 }),
  Object.freeze({ freq: 37, msg: '《北京经济小报》社论：“走私汽车大力推进汽车消费!”', drug: 1, plus: 3, minus: 0, add: 0 }),
  Object.freeze({ freq: 23, msg: '《北京真理报》社论：“提倡爱美，落到实处”，伪劣化妆品大受欢迎!', drug: 7, plus: 4, minus: 0, add: 0 }),
  Object.freeze({ freq: 37, msg: '8858.com电子书店也不敢卖《上海小宝贝》，黑市一册可卖天价!', drug: 4, plus: 8, minus: 0, add: 0 }),
  Object.freeze({ freq: 15, msg: '谢不疯在晚会上说：“我酷!我使用伪劣化妆品!”，伪劣化妆品供不应求!', drug: 7, plus: 7, minus: 0, add: 0 }),
  Object.freeze({ freq: 40, msg: '北京有人狂饮山西假酒，可以卖出天价!', drug: 3, plus: 7, minus: 0, add: 0 }),
  Object.freeze({ freq: 29, msg: '北京的大学生们开始找工作，水货手机大受欢迎！!', drug: 6, plus: 7, minus: 0, add: 0 }),
  Object.freeze({ freq: 35, msg: '北京的富人疯狂地购买走私汽车！价格狂升!', drug: 1, plus: 8, minus: 0, add: 0 }),
  Object.freeze({ freq: 17, msg: '市场上充斥着来自福建的走私香烟!', drug: 0, plus: 0, minus: 8, add: 0 }),
  Object.freeze({ freq: 24, msg: '北京的孩子们都忙于上网学习，进口玩具没人愿意买。', drug: 5, plus: 0, minus: 5, add: 0 }),
  Object.freeze({ freq: 18, msg: '盗版业十分兴旺，“中国硅谷”——中关村全是卖盗版VCD的村姑!', drug: 2, plus: 0, minus: 8, add: 0 }),
  Object.freeze({ freq: 160, msg: '厦门的老同学资助俺两部走私汽车！发了！！', drug: 1, plus: 0, minus: 0, add: 2 }),
  Object.freeze({ freq: 45, msg: '工商局扫荡后，俺在黑暗角落里发现了老乡丢失的进口香烟。', drug: 0, plus: 0, minus: 0, add: 6 }),
  Object.freeze({ freq: 35, msg: '俺老乡回家前把一些山西假白酒（剧毒）给俺!', drug: 3, plus: 0, minus: 0, add: 4 }),
  Object.freeze({ freq: 140, msg: '媒体报道：又有日本出口到中国的产品出事了! 出事后日本人死不认帐,拒绝赔偿。村长得知此消息，托人把他用的水货手机（无任何厂商标识）硬卖给您，收您2500元。', drug: 6, plus: 0, minus: 0, add: 1 }),
]);

// BadEvent: { freq, msg, hurt, sound }
export const HEALTH_EVENTS = Object.freeze([
  Object.freeze({ freq: 117, msg: '大街上两个流氓打了俺!', hurt: 3, sound: 'kill.wav' }),
  Object.freeze({ freq: 157, msg: '俺在过街地道被人打了蒙棍! ', hurt: 20, sound: 'death.wav' }),
  Object.freeze({ freq: 21, msg: '工商局的追俺超过三个胡同。 ', hurt: 1, sound: 'dog.wav' }),
  Object.freeze({ freq: 100, msg: '北京拥挤的交通让俺心焦! ', hurt: 1, sound: 'harley.wav' }),
  Object.freeze({ freq: 35, msg: '开小巴的打俺一耳光!', hurt: 1, sound: 'hit.wav' }),
  Object.freeze({ freq: 313, msg: '一群民工打了俺!', hurt: 10, sound: 'flee.wav' }),
  Object.freeze({ freq: 120, msg: '附近胡同的一个小青年砸俺一砖头!', hurt: 5, sound: 'death.wav' }),
  Object.freeze({ freq: 29, msg: '附近写字楼一个假保安用电棍电击俺!', hurt: 3, sound: 'el.wav' }),
  Object.freeze({ freq: 43, msg: '北京臭黑的小河熏着我了! ', hurt: 1, sound: 'vomit.wav' }),
  Object.freeze({ freq: 45, msg: '守自行车的王大婶嘲笑俺没北京户口!', hurt: 1, sound: 'level.wav' }),
  Object.freeze({ freq: 48, msg: '北京高温40度!俺热...', hurt: 1, sound: 'lan.wav' }),
  Object.freeze({ freq: 33, msg: '申奥添了新风景，北京又来沙尘暴!', hurt: 1, sound: 'breath.wav' }),
]);

// StealEvent: { freq, msg, ratio }
export const STEAL_EVENTS = Object.freeze([
  Object.freeze({ freq: 60, msg: '俺怜悯地铁口扮演成乞丐的老太太。', ratio: 10 }),
  Object.freeze({ freq: 125, msg: '一个汉子在街头拦住俺：“哥们，给点钱用!”。', ratio: 10 }),
  Object.freeze({ freq: 100, msg: '一个大个子碰了俺一下，说：“别挤了!”。', ratio: 40 }),
  Object.freeze({ freq: 65, msg: '三个带红袖章的老太太揪住俺：“你是外地人?罚款!”', ratio: 20 }),
  Object.freeze({ freq: 35, msg: '两个猛男揪住俺：“交长话附加费、上网费。”', ratio: 15 }),
  Object.freeze({ freq: 27, msg: '副主任说：“办经商证?晚上不要去我家给我送钱哦。”', ratio: 10 }),
  Object.freeze({ freq: 40, msg: '北京空气污染得厉害,俺去氧吧吸氧...', ratio: 5 }),
]);

// 原版 m_MyCurrentLoc 是 1..10。北京、上海两套显示名分别对应同一批数值。
export const LOCATIONS = Object.freeze([
  Object.freeze({ id: 1, beijing: '建国门', shanghai: '永安里', passOutBejing: '建国门', passOutShanghai: '永安里' }),
  Object.freeze({ id: 2, beijing: '北京站', shanghai: '方 庄', passOutBejing: '北京站', passOutShanghai: '方 庄' }),
  Object.freeze({ id: 3, beijing: '西直门', shanghai: '海淀大街', passOutBejing: '西直门', passOutShanghai: '海淀大街' }),
  Object.freeze({ id: 4, beijing: '崇文门', shanghai: '永定门', passOutBejing: '崇文门', passOutShanghai: '永定门' }),
  Object.freeze({ id: 5, beijing: '东直门', shanghai: '三元西桥', passOutBejing: '东直门', passOutShanghai: '三元东桥' }),
  Object.freeze({ id: 6, beijing: '复兴门', shanghai: '府右街', passOutBejing: '复兴门', passOutShanghai: '文津街' }),
  Object.freeze({ id: 7, beijing: '积水潭', shanghai: '亚运村', passOutBejing: '积水潭', passOutShanghai: '北辰西路' }),
  Object.freeze({ id: 8, beijing: '长椿街', shanghai: '玉泉营', passOutBejing: '长椿街', passOutShanghai: '菜户营' }),
  Object.freeze({ id: 9, beijing: '公主坟', shanghai: '翠微路', passOutBejing: '公主坟', passOutShanghai: '翠微路' }),
  Object.freeze({ id: 10, beijing: '苹果园', shanghai: '八角西路', passOutBejing: '苹果园', passOutShanghai: '八角地铁' }),
]);

// 原版 CSelectionDlg::DoRandomEvent 里的昏迷地点表，索引 = 10*(m_City-1)+m_MyCurrentLoc-1。
export const PASS_OUT_PLACES = Object.freeze([
  '建国门', '北京站', '西直门', '崇文门', '东直门',
  '复兴门', '积水潭', '长椿街', '公主坟', '苹果园',
  '永安里', '方 庄', '海淀大街', '永定门', '三元东桥',
  '文津街', '北辰西路', '菜户营', '翠微路', '八角地铁', '',
]);

export const PASS_OUT_DETAILS = Object.freeze([
  '发廊里', '早点摊上', '报摊上', '烤羊肉摊上', '公共汽车里', '人力车上', '女厕所里',
  '男厕所里', '电话亭里', '三陪女怀里', '出租车里', '小巴里', '美容院里',
  '小商亭里', '小商场门口', '民工脚下', '无照游商摊里', '草地上', '电线杆顶端',
  '小饭馆里', '马路边', '人行道上', '街心公园里', '广告牌下', '公共汽车站里',
  '长途汽车站里', '卖盗版游戏的旁边', '网络公司尸体旁边', '行骗的知本家旁边', '',
]);

export const AWARDS = Object.freeze([
  '北京市优秀赚钱员',
  '北京十大杰出小青年',
  '京城最酷倒卖手',
  '京都捞钱大师',
  '北京第一金手指',
]);

// 没有 score.txt 时原版 CTopPlayerDlg::LoadSavedScore 使用的十条记录（从高到低）。
export const DEFAULT_SCORES = Object.freeze([
  Object.freeze({ name: '赖皮张', score: 12500720, health: 98, fame: '争议人物' }),
  Object.freeze({ name: '萧峰', score: 830050, health: 100, fame: '杰出青年' }),
  Object.freeze({ name: '二黑', score: 500447, health: 78, fame: '德高望重' }),
  Object.freeze({ name: 'Andy Rocky', score: 239403, health: 97, fame: '很差' }),
  Object.freeze({ name: 'li xing', score: 34900, health: 35, fame: '江湖唾弃' }),
  Object.freeze({ name: 'li xing', score: 13400, health: 100, fame: '江湖唾弃' }),
  Object.freeze({ name: 'li ', score: 2300, health: 77, fame: '不佳' }),
  Object.freeze({ name: 'li ', score: 45, health: 12, fame: '杰出青年' }),
  Object.freeze({ name: 'li', score: 34, health: 100, fame: '一般般' }),
  Object.freeze({ name: 'li', score: 3, health: 100, fame: '杰出青年' }),
]);

export const SERVICE_LABELS = Object.freeze({
  bank: '银  行',
  hospital: '医  院',
  postoffice: '邮  局',
  agency: '租房中介',
  wangba: '网  吧',
  airport: '机  场',
});
