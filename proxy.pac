// Proxy SwitchyOmega 3 PAC File
// 代理地址为2026年7月1日验证可用的国内免费高匿代理
// 免费代理时效性强，失效后请前往以下网站获取最新地址：
//   https://www.zdaye.com/everyday_proxy/
//   https://proxy5.net/cn/free-proxy/china
//   http://www.ip3366.net/
// PAC支持故障转移：第一个不可用时自动尝试下一个

var PROXY = "PROXY 47.116.210.163:9098; PROXY 8.138.131.110:8008; PROXY 120.25.189.254:8008; PROXY 101.66.198.133:8085";
var DIRECT = "DIRECT";

// 国内常见域名列表，走直连
var cn_domains = [
  // 搜索引擎
  "baidu.com",
  "baidustatic.com",
  "bdstatic.com",
  "bdimg.com",
  "so.com",
  "sohu.com",
  "sogou.com",

  // 社交与通讯
  "qq.com",
  "qpic.cn",
  "qlogo.cn",
  "weixin.qq.com",
  "wechat.com",
  "weibo.com",
  "weibo.cn",
  "sina.com.cn",
  "sinaimg.cn",
  "sinajs.cn",
  "douban.com",
  "doubanio.com",
  "zhihu.com",
  "zhimg.com",
  "xiaohongshu.com",
  "xhscdn.com",

  // 电商
  "taobao.com",
  "tbcdn.cn",
  "tmall.com",
  "jd.com",
  "360buyimg.com",
  "pinduoduo.com",
  "pdd.net",
  "yangkeduo.com",
  "suning.com",
  "dangdang.com",
  "vip.com",

  // 视频与直播
  "bilibili.com",
  "biligame.com",
  "hdslb.com",
  "acgvideo.com",
  "cn163.net",
  "163.com",
  "126.com",
  "127.net",
  "netease.com",
  "mgtv.com",
  "iqiyi.com",
  "iq.com",
  "youku.com",
  "tudou.com",
  "kuaishou.com",
  "gifshow.com",
  "douyu.com",
  "huya.com",
  "cctv.com",
  "cctv.cn",
  "cntv.cn",

  // 音乐
  "music.163.com",
  "y.qq.com",
  "kugou.com",
  "kuwo.cn",

  // 云服务与CDN
  "aliyun.com",
  "aliyuncs.com",
  "tencentcloudapi.com",
  "qcloud.com",
  "myqcloud.com",
  "huaweicloud.com",
  "cloud.tencent.com",
  "cdn-go.cn",

  // 新闻与资讯
  "people.com.cn",
  "xinhuanet.com",
  "chinanews.com",
  "thepaper.cn",
  "ifeng.com",
  "163.com",

  // 政府与教育
  "gov.cn",
  "edu.cn",

  // 银行与金融
  "icbc.com.cn",
  "ccb.com",
  "boc.cn",
  "abchina.com",
  "bankcomm.com",
  "cmbchina.com",
  "psbc.com",
  "cgbchina.com.cn",
  "spdb.com.cn",
  "cebbank.com",
  "cmbc.com.cn",
  "cib.com.cn",
  "hxb.com.cn",

  // 出行与地图
  "amap.com",
  "autonavi.com",
  "didi.cn",
  "ctrip.com",
  "qunar.com",
  "12306.cn",
  "meituan.com",
  "dianping.com",

  // 开发者相关
  "csdn.net",
  "juejin.cn",
  "segmentfault.com",
  "gitee.com",
  "oschina.net",
  "cnblogs.com",
  "runoob.com",

  // 游戏相关
  "4399.com",
  "17173.com",
  "taptap.cn",

  // 输入法与工具
  "sogou.com",
  "iflytek.com",

  // 安全与杀毒
  "360.cn",
  "360safe.com",
  "qihoo.net",
  "rising.com.cn",
  "kingsoft.com",

  // 其他常用
  "meizu.com",
  "mi.com",
  "xiaomi.com",
  "oppo.com",
  "vivo.com.cn",
  "oneplus.cn",
  "lenovo.com.cn",
  "zte.com.cn",
  "huawei.com",
  "honor.cn"
];

// 国内IP地址段（CIDR），用于IP直连判断
var cn_cidrs = [
  // 部分常见国内IP段，可根据需要扩展
  "10.0.0.0/8",
  "172.16.0.0/12",
  "192.168.0.0/16",
  "127.0.0.0/8",
  "100.64.0.0/10",
  "119.0.0.0/8",
  "114.0.0.0/8",
  "115.0.0.0/8",
  "116.0.0.0/8",
  "117.0.0.0/8",
  "118.0.0.0/8",
  "120.0.0.0/8",
  "121.0.0.0/8",
  "122.0.0.0/8",
  "123.0.0.0/8",
  "124.0.0.0/8",
  "125.0.0.0/8",
  "139.0.0.0/8",
  "140.0.0.0/8",
  "171.0.0.0/8",
  "175.0.0.0/8",
  "180.0.0.0/8",
  "182.0.0.0/8",
  "183.0.0.0/8",
  "202.0.0.0/8",
  "210.0.0.0/8",
  "211.0.0.0/8",
  "218.0.0.0/8",
  "219.0.0.0/8",
  "220.0.0.0/8",
  "221.0.0.0/8",
  "222.0.0.0/8",
  "223.0.0.0/8"
];

// 将域名列表转为用于匹配的哈希集合（提升查找性能）
var cn_domain_map = {};
for (var i = 0; i < cn_domains.length; i++) {
  cn_domain_map[cn_domains[i]] = true;
}

// 判断域名是否匹配国内列表
function isCnDomain(domain) {
  if (!domain) return false;
  // 从完整域名逐级向上匹配，例如 a.b.baidu.com -> b.baidu.com -> baidu.com
  var parts = domain.split(".");
  for (var i = 0; i < parts.length; i++) {
    var suffix = parts.slice(i).join(".");
    if (cn_domain_map[suffix]) {
      return true;
    }
  }
  return false;
}

// CIDR匹配辅助函数
function ipToInt(ip) {
  var parts = ip.split(".");
  return (
    ((parseInt(parts[0]) << 24) |
    (parseInt(parts[1]) << 16) |
    (parseInt(parts[2]) << 8) |
    parseInt(parts[3])) >>> 0
  );
}

function isInCidr(ip, cidr) {
  var parts = cidr.split("/");
  var network = ipToInt(parts[0]);
  var mask = (~((1 << (32 - parseInt(parts[1]))) - 1)) >>> 0;
  return (ipToInt(ip) & mask) === (network & mask);
}

function isCnIp(ip) {
  for (var i = 0; i < cn_cidrs.length; i++) {
    if (isInCidr(ip, cn_cidrs[i])) {
      return true;
    }
  }
  return false;
}

// dnsResolve在某些PAC环境中可用，用于解析域名获取IP
function isResolvedCnIp(host) {
  var ip = dnsResolve(host);
  if (!ip) return false;
  return isCnIp(ip);
}

// 主判断函数
function FindProxyForURL(url, host) {
  // 去除端口
  var cleanHost = host;
  var colonIdx = host.indexOf(":");
  if (colonIdx !== -1) {
    cleanHost = host.substring(0, colonIdx);
  }

  // 本地地址直连
  if (
    cleanHost === "localhost" ||
    cleanHost === "127.0.0.1" ||
    cleanHost === "::1" ||
    cleanHost === "0.0.0.0"
  ) {
    return DIRECT;
  }

  // 内网地址直连
  if (
    isPlainHostName(cleanHost) ||
    shExpMatch(cleanHost, "*.local") ||
    shExpMatch(cleanHost, "*.localhost")
  ) {
    return DIRECT;
  }

  // 匹配国内域名 -> 直连
  if (isCnDomain(cleanHost)) {
    return DIRECT;
  }

  // 尝试通过DNS解析判断国内IP -> 直连
  if (isResolvedCnIp(cleanHost)) {
    return DIRECT;
  }

  // 其他流量 -> 代理
  return PROXY;
}
