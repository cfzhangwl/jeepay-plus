import {c as s, i as t, k as e, m as a, o as r} from "./index-667c8958.js";
import {o as n} from "./uni-app.es.777d25bd.js";
import {a as i} from "./apiManager.8b97bffd.js";
import {r as o} from "./navigateUtil.5c419058.js";
import {m} from "./http.eb26526f.js";
import {n as c} from "./member.a8c4ef1a.js";

const d={__name:"headerWalletRedirect",setup: d=>(n((a=>e(a))),a((()=>{i().then((({bizData:e})=>e.channelUserIdCacheKey&&m.channelUserId(e.channelUserIdCacheKey)?(c(m.channelUserId(e.channelUserIdCacheKey)),!1):e.redirectFlag?(location.href=e.redirectUrl,!1):void o.redirectTo("/pages/payway/index")))})),(e, a)=>{const n=t;return r(),s(n)})};export{d as default};
