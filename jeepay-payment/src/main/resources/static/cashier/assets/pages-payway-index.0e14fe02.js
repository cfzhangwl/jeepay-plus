import {
    a as t,
    A as n,
    b as c,
    B as u,
    c as s,
    C as y,
    d as f,
    D as C,
    E as v,
    e as P,
    F as r,
    f as k,
    G as j,
    h as g,
    H as w,
    i as d,
    I as F,
    j as b,
    J as V,
    K as S,
    n as m,
    o as a,
    r as e,
    S as R,
    t as h,
    u as p,
    v as _,
    w as o,
    x as i,
    y as I,
    z as l
} from "./index-667c8958.js";
import {_ as x} from "./_plugin-vue_export-helper.1b428a4d.js";
import {o as O, r as z} from "./uni-app.es.777d25bd.js";
import {_ as q} from "./arrow-black.1380356f.js";
import {b as D, c as K, d as N} from "./apiManager.8b97bffd.js";
import {d as T} from "./amount.d0f00b78.js";
import {m as U} from "./theme.99997537.js";
import {p as M} from "./payway.c0fdae31.js";
import "./http.eb26526f.js";

const A=x({__name:"jq-keyboard",props:{primaryColor:{type:String,default:"#FFFFFF"}},emits:["change","pay"],setup(y, {expose:p,emit:k}){const h=y,C=e({number:["1","2","3","4","5","6","7","8","9"],value:"0"});function g(e){let a=C.value;"0"===a&&"."!=e?a=e:a+=e,function(e){return/^(([1-9]{1}\d{0,5})|(0{1}))(\.\d{0,2})?$/.test(e)}(a)&&(C.value=a,u(),k("change",C.value))}function b(){let e=C.value;!e||e.length<=1?C.value="0":C.value=C.value.substring(0,e.length-1),u(),k("change",C.value)}function _(){C.value="0",u(),k("change",C.value)}function v(){u(),k("pay")}return p({setValue:function(e){C.value=e}}),(e, u)=>{const y=d,p=f;return a(),s(y,{class:"jq-keyboard"},{default:o((()=>[t(y,{class:"left"},{default:o((()=>[(a(!0),l(r,null,n(C.number,((e, t)=>(a(),s(y,{key:t,onClick: a=>g(e),class:"common","hover-class":"hover-but","hover-start-time":"10","hover-stay-time":"60"},{default:o((()=>[c(i(e),1)])),_:2},1032,["onClick"])))),128)),t(y,{onClick:u[0]||(u[0]= e=>g(".")),class:"common","hover-class":"hover-but","hover-start-time":"10","hover-stay-time":"60"},{default:o((()=>[c(".")])),_:1}),t(y,{onClick:u[1]||(u[1]= e=>g("0")),class:"common zero","hover-class":"hover-but","hover-start-time":"10","hover-stay-time":"60"},{default:o((()=>[c("0")])),_:1})])),_:1}),t(y,{class:"right"},{default:o((()=>[t(y,{class:"common del","hover-class":"hover-but","hover-start-time":"10","hover-stay-time":"60",onClick:b},{default:o((()=>[t(p,{src:"/cashier/assets/del-52beaba9.svg"})])),_:1}),t(y,{class:"common del","hover-class":"hover-but","hover-start-time":"10","hover-stay-time":"60",onClick:_},{default:o((()=>[c("C")])),_:1}),t(y,{class:"common pay","hover-class":"hover-but","hover-start-time":"10","hover-stay-time":"60",style:m({backgroundColor:h.primaryColor}),onClick:v},{default:o((()=>[c(" 付款 ")])),_:1},8,["style"])])),_:1})])),_:1})}}},[["__scopeId","data-v-26932adb"]]),B=x(y({__name:"index",setup(u){const y=p(),x=e({primaryColor:"",amount:"0",buyerRemark:"",modelRemark:"",remarkVisible:!1,doubleToThousands:T(),payOrderInfo:{},clearStorageFlag:0,payPassages:[],selectedIfCode:"",showIfCode:!1});function B(e){x.amount=e}function E(){if(x.payOrderInfo.amount=x.amount,x.amount<=0)return C({title:"金额必须大于0",icon:"none"});let e="";x.selectedIfCode&&(e=x.payPassages.filter((e=>e.ifCode==x.selectedIfCode))[0].oauth2Id),g({title:"请稍等...",mask:!0}),N(x.amount,x.buyerRemark,x.selectedIfCode,e).then((({bizData:e})=>{if(b(),"0"!=e.code)return h(e.msg);let a=e.data;return 1!=a.orderState?h(a.errMsg):a.payUrl?(location.href=a.payUrl,!1):void(0,M()[k.currentPageType])(a,x.payOrderInfo)})).catch((()=>{b()}))}function G(){x.modelRemark=x.buyerRemark,x.remarkVisible=!0}function H(){x.buyerRemark=x.modelRemark,x.remarkVisible=!1}function J(){x.modelRemark="",x.remarkVisible=!1}function $(){x.clearStorageFlag=x.clearStorageFlag+1,x.clearStorageFlag>=10&&(x.clearStorageFlag=0,w({title:"确认清除缓存？",success:function(e){if(e.confirm)return F(),C({title:"已清空"})}}))}return O((()=>{if(x.amount="0",x.selectedIfCode="",x.primaryColor=U.changeColors(),!k.tokenValue)return window.location.href="/cashier/pages/hub/default?"+k.tokenKey+"="+window.sessionStorage.getItem(k.tokenKey),!1;D().then((({bizData:e})=>{if(x.payOrderInfo=e,e.amount&&(x.amount=(e.amount/100).toString()),y.value.setValue(x.amount),e.state&&2===e.state)return h("订单已支付");e.autoPay&&E()})).catch((e=>{console.log(e)})),x.payPassages=[],K().then((({bizData:e})=>{if(x.payPassages=e||[],x.payPassages.length>0){const e=x.payPassages.filter((e=>1==e.configState));e&&e.length>0?x.selectedIfCode=e[0].ifCode:1==x.payPassages.length&&(x.selectedIfCode=x.payPassages[0].ifCode)}}))})),(e, u)=>{const p=d,k=P,h=f,C=R,g=z(V("jq-keyboard"),A),b=S;return a(),s(p,{class:"content"},{default:o((()=>[t(p,{class:"content-top-bg",style:m({backgroundColor:_(x).primaryColor})},null,8,["style"]),t(p,{class:"payment"},{default:o((()=>[t(p,{class:"payment-mchName",onClick:$},{default:o((()=>[c("付款给"+i(_(x).payOrderInfo.mchName),1)])),_:1}),t(p,{class:"payment-divider"}),t(p,{class:"payment-amountTips"},{default:o((()=>[c("付款金额：")])),_:1}),t(p,{class:"payment-amount",style:m({color:_(x).primaryColor})},{default:o((()=>[t(k,{class:"payment-amount-rmb"},{default:o((()=>[c("￥")])),_:1}),t(k,{class:"payment-amount-value"},{default:o((()=>[c(i(_(T)(_(x).amount)),1)])),_:1})])),_:1},8,["style"])])),_:1}),_(x).payPassages.length>0?(a(),s(p,{key:0,class:"select-ifcode"},{default:o((()=>[t(p,{class:"select-ifcode-title"},{default:o((()=>[c("选择支付渠道")])),_:1}),t(C,{class:v(["select-ifcode-content",{"show-selected-ifCode":_(x).showIfCode}]),"show-scrollbar":!1},{default:o((()=>[(a(!0),l(r,null,n(_(x).payPassages,((e, l)=>(a(),s(p,{key:e.ifCode,class:"select-ifcode-item",onClick: a=>_(x).selectedIfCode=e.ifCode},{default:o((()=>[t(p,{class:"image-body",style:m({background:e.bgColor})},{default:o((()=>[t(h,{src:e.icon,class:"image",mode:"aspectFit"},null,8,["src"])])),_:2},1032,["style"]),t(p,{class:"body"},{default:o((()=>[t(k,{class:"ifName"},{default:o((()=>[c(i(e.ifName),1)])),_:2},1024),t(k,{class:"remark"},{default:o((()=>[c(i(e.remark),1)])),_:2},1024)])),_:2},1024),t(p,{class:"circle-body"},{default:o((()=>[t(p,{class:v(["circle",_(x).selectedIfCode==e.ifCode?"circle-selected":""])},null,8,["class"])])),_:2},1024)])),_:2},1032,["onClick"])))),128))])),_:1},8,["class"]),_(x).showIfCode?I("",!0):(a(),s(p,{key:0,class:"show-ifCode",onClick:u[0]||(u[0]= e=>_(x).showIfCode=!0)},{default:o((()=>[c(" 展开 "),t(h,{src:q,class:"show-icon"})])),_:1}))])),_:1})):I("",!0),_(x).payOrderInfo.fixedFlag?(a(),s(p,{key:2,class:"payment-no-keyboard",style:m({backgroundColor:_(x).primaryColor}),onClick:E},{default:o((()=>[c("付 款")])),_:1},8,["style"])):(a(),s(p,{key:1,class:"payment-keyboard"},{default:o((()=>[_(x).buyerRemark?(a(),s(k,{key:1,class:"buyer-remark",onClick:G},{default:o((()=>[c(i(_(x).buyerRemark)+" ",1),t(k,{style:m({color:_(x).primaryColor,"padding-left":"6rpx"})},{default:o((()=>[c("修改")])),_:1},8,["style"])])),_:1})):(a(),s(k,{key:0,class:"buyer-remark",style:m({color:_(x).primaryColor}),onClick:G},{default:o((()=>[c("添加备注")])),_:1},8,["style"])),t(g,{ref_key:"jqKeyboardRef",ref:y,primaryColor:_(x).primaryColor,onChange:B,onPay:E},null,8,["primaryColor"])])),_:1})),_(x).remarkVisible?(a(),s(p,{key:3,class:"remark-model"},{default:o((()=>[t(p,{class:"remark-content"},{default:o((()=>[t(k,{class:"remark-content-title",style:m({color:_(x).primaryColor})},{default:o((()=>[c("添加备注")])),_:1},8,["style"]),t(b,{modelValue:_(x).modelRemark,"onUpdate:modelValue":u[1]||(u[1]= e=>_(x).modelRemark=e),focus:_(x).remarkVisible,maxlength:"20",placeholder:"最多输入12个字",class:"remark-content-body"},null,8,["modelValue","focus"]),t(p,{class:"remark-content-btn"},{default:o((()=>[t(k,{class:"btn-cancel",onClick:j(J,["stop"])},{default:o((()=>[c("取消")])),_:1},8,["onClick"]),t(k,{class:"btn-confirm",style:m({backgroundColor:_(x).primaryColor,borderColor:_(x).primaryColor}),onClick:j(H,["stop"])},{default:o((()=>[c("确认")])),_:1},8,["style","onClick"])])),_:1})])),_:1})])),_:1})):I("",!0),t(p,{style:{height:"50vh"}})])),_:1})}}}),[["__scopeId","data-v-3db1e94f"]]);export{B as default};
