// ============================================================
// mall-port 数据库初始化脚本
//
// 背景说明：
//   mall-swarm 仓库里【没有】MongoDB 的官方种子脚本，只有 MySQL 的
//   document/sql/mall.sql。MongoDB 在这里只负责"用户行为"数据：
//     - memberReadHistory      浏览记录
//     - memberProductCollection 商品收藏
//     - memberBrandAttention   品牌关注
//   这类数据本来由接口在运行时写入，所以全新部署时库是空的属于正常现象。
//
// 本文件的用途（仅本地学习环境）：
//   1) 建集合与索引（索引与实体类上的 @Indexed 对齐）
//   2) 给会员 test(id=1) 写入少量示例数据，便于验证相关接口
//   3) 幂等：已有数据时不会重复插入
//
// 自动执行：数据卷为空时，mongo 镜像的 entrypoint 会自动跑 /docker-entrypoint-initdb.d/
// 手动执行：docker exec mall-mongo mongo /docker-entrypoint-initdb.d/init.js
// ============================================================

db = db.getSiblingDB('mall-port');

// ---------- 1. 索引 ----------
db.memberReadHistory.createIndex({ memberId: 1 });
db.memberReadHistory.createIndex({ productId: 1 });
db.memberProductCollection.createIndex({ memberId: 1 });
db.memberProductCollection.createIndex({ productId: 1 });
db.memberBrandAttention.createIndex({ memberId: 1 });
db.memberBrandAttention.createIndex({ brandId: 1 });

// ---------- 2. 示例数据 ----------
// 会员 test，对应 mall.ums_member 里 id=1 的那条记录
var memberId = NumberLong(1);
var memberNickname = 'test';
var memberIcon = 'https://macro-oss.oss-cn-shenzhen.aliyuncs.com/mall/icon/github_icon_03.png';
var pic = 'http://macro-oss.oss-cn-shenzhen.aliyuncs.com/mall/images/20180522/web.png';
var now = new Date();
var DAY = 24 * 60 * 60 * 1000;

// 商品取自 mall.pms_product 中真实存在的记录（id 1~6）
var products = [
  { id: NumberLong(1), name: '银色星抖剧织网红底裤', price: '100.00', brandId: NumberLong(49), brandName: '七匹狼' },
  { id: NumberLong(2), name: '银色星抖剧织网红底裤2', price: '100.00', brandId: NumberLong(49), brandName: '七匹狼' },
  { id: NumberLong(3), name: '银色星抖剧织网红底裤3', price: '100.00', brandId: NumberLong(1), brandName: '万和' },
  { id: NumberLong(4), name: '银色星抖剧织网红底裤4', price: '100.00', brandId: NumberLong(1), brandName: '万和' }
];

// 2.1 浏览记录：4 条，时间倒序拉开，便于验证 findByMemberIdOrderByCreateTimeDesc
if (db.memberReadHistory.countDocuments({ memberId: memberId }) === 0) {
  db.memberReadHistory.insertMany(products.map(function (p, i) {
    return {
      memberId: memberId,
      memberNickname: memberNickname,
      memberIcon: memberIcon,
      productId: p.id,
      productName: p.name,
      productPic: pic,
      productSubTitle: '111',
      productPrice: p.price,
      createTime: new Date(now.getTime() - i * DAY)
    };
  }));
  print('[init] memberReadHistory  写入 ' + products.length + ' 条');
} else {
  print('[init] memberReadHistory  已有数据，跳过');
}

// 2.2 商品收藏：2 条
if (db.memberProductCollection.countDocuments({ memberId: memberId }) === 0) {
  db.memberProductCollection.insertMany([products[0], products[2]].map(function (p, i) {
    return {
      memberId: memberId,
      memberNickname: memberNickname,
      memberIcon: memberIcon,
      productId: p.id,
      productName: p.name,
      productPic: pic,
      productSubTitle: '111',
      productPrice: p.price,
      createTime: new Date(now.getTime() - i * DAY)
    };
  }));
  print('[init] memberProductCollection 写入 2 条');
} else {
  print('[init] memberProductCollection 已有数据，跳过');
}

// 2.3 品牌关注：2 条（品牌取自 mall.pms_brand）
if (db.memberBrandAttention.countDocuments({ memberId: memberId }) === 0) {
  db.memberBrandAttention.insertMany([
    {
      memberId: memberId,
      memberNickname: memberNickname,
      memberIcon: memberIcon,
      brandId: NumberLong(1),
      brandName: '万和',
      brandLogo: 'http://macro-oss.oss-cn-shenzhen.aliyuncs.com/mall/images/20200607/5b07ca8aN4e127d2f.jpg',
      brandCity: '广东顺德',
      createTime: new Date(now.getTime() - 1 * DAY)
    },
    {
      memberId: memberId,
      memberNickname: memberNickname,
      memberIcon: memberIcon,
      brandId: NumberLong(49),
      brandName: '七匹狼',
      brandLogo: 'http://macro-oss.oss-cn-shenzhen.aliyuncs.com/mall/images/20190525/qipilang.png',
      brandCity: null,
      createTime: new Date(now.getTime() - 2 * DAY)
    }
  ]);
  print('[init] memberBrandAttention 写入 2 条');
} else {
  print('[init] memberBrandAttention 已有数据，跳过');
}

// ---------- 3. 结果汇总 ----------
print('--- mall-port 汇总 ---');
print('collections: ' + db.getCollectionNames().sort().join(', '));
print('readHistory: ' + db.memberReadHistory.countDocuments({}) +
      ' / collection: ' + db.memberProductCollection.countDocuments({}) +
      ' / brandAttention: ' + db.memberBrandAttention.countDocuments({}));
