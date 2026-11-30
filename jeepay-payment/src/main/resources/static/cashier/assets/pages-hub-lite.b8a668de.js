import {c as i, f as s, g as t, h as o, i as u, j as n, l as a, o as r, s as e, t as c} from "./index-667c8958.js";
import {o as d} from "./uni-app.es.777d25bd.js";
import {$ as l} from "./apiManager.8b97bffd.js";
import {m} from "./http.eb26526f.js";
import {n as E} from "./member.a8c4ef1a.js";

const f={__name:"lite",setup(f){function p(e, t, o){if(!t)return n(),c("登录失败");{let t="jeepayChannelUserId_"+e;if(m.channelUserId(t))return E(m.channelUserId(t)),void n();o&&(o.isUseSubmchAccount=s.isUseSubmchAccount),l(o).then((({bizData:e})=>{console.log("channelUserId",e),e&&m.channelUserId(t,e),E(e),n()})).catch((e=>{n(),console.log(e)}))}}return d((r=>{e(),s.currentPageType==s.PAGE_TYPE_ENUM.WECHAT_LITE?function(e){let r=e.q||"";t(decodeURIComponent(r)),o({title:"加载中..."}),a({success(e){p(s.PAGE_TYPE_ENUM.WECHAT_LITE,e.code,{code:e.code})},fail(){n(),c("登录失败")}})}(r):s.currentPageType==s.PAGE_TYPE_ENUM.ALIPAY_LITE&&function(e){if(e&&e.isNeedParseQrc){let s=e.q||"";t(decodeURIComponent(s))}o({title:"加载中..."}),my.getAuthCode({success: e=>{p(s.PAGE_TYPE_ENUM.ALIPAY_LITE,e.authCode,{auth_code:e.authCode})},fail: e=>{n(),c("登录失败")}})}(r)})),(e, s)=>{const t=u;return r(),i(t)}}};export{f as default};
