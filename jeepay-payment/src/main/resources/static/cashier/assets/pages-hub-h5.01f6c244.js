import {c as s, i as n, k as e, m as a, o as r} from "./index-667c8958.js";
import {o as t} from "./uni-app.es.777d25bd.js";
import {a as o} from "./apiManager.8b97bffd.js";
import {r as i} from "./navigateUtil.5c419058.js";
import {m} from "./http.eb26526f.js";
import {n as c} from "./member.a8c4ef1a.js";

const p={__name:"h5",setup: p=>(t((a=>e(a))),a((()=>{o().then((({bizData:e})=>e.channelUserIdCacheKey&&m.channelUserId(e.channelUserIdCacheKey)?(c(m.channelUserId(e.channelUserIdCacheKey)),!1):e.redirectFlag?(location.href=e.redirectUrl,!1):void i.redirectTo("/pages/payway/index")))})),(e, a)=>{const t=n;return r(),s(t)})};export{p as default};
