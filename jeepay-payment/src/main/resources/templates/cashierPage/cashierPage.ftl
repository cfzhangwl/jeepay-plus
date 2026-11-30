<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>便捷收银台</title>
    <style>
        body,
        html {
            padding: 0;
            margin: 0;
            width: 100%;
            min-height: 100%;
        }

        body {
            background-color: #fafafa;
        }

        .flex-center {
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .cas-wrapper {
            position: relative;
            box-sizing: border-box;
            margin: 50px auto;
            padding: 50px;
            width: 1200px;
            min-height: 583px;
            background-color: #fff;
        }

        .title {
            font-size: 16px;
            font-weight: 400;
        }

        .store-name {
            color: #468FF5;
        }

        .store-title {
            display: flex;
            font-size: 20px;
            font-weight: 600;
        }

        .amount {
            display: flex;
            align-items: center;
            margin: 70px 0;
        }

        .input-box {
            display: flex;
            margin-left: 20px;
            width: 304px;
            height: 50px;
            border: 1px solid #0000001f;
        }

        .amount-input {
            flex: 1;
            text-indent: 10px;
            font-size: 18px;
            border: none;
        }

        /* 去除输入框边框 */
        .amount-input:focus {
            outline: none;
        }

        .unit {
            flex-shrink: 0;
            display: flex;
            align-items: center;
            justify-content: center;
            width: 48px;
            height: 50px;
            border-radius: 0 3px 3px 0;
            color: #808080ff;
            font-size: 16px;
            font-weight: 400;
            background: #fafafaff;

        }

        .pay-type {
            display: flex;
        }

        .pay-list-content {
            flex-grow: 1;
        }

        .pay-title-list {
            display: flex;
            margin-left: 20px;
            border-bottom: 1px solid #0000000d;
        }

        .list-title {
            width: 94px;
            height: 50px;
            line-height: 50px;
            text-align: center;
            color: #808080;
            font-size: 16px;
            font-weight: 500;
            cursor: pointer;
            border-bottom: 2px solid transparent;
        }
        .list-title:nth-child(1){
            border-color: rgb(70, 143, 245);
            color: rgb(70, 143, 245);
        }
        .list-content {
            display: flex;
            flex-wrap: wrap;
            padding: 36px 0;
        }

        .pay-button {
            position: absolute;
            right: 50px;
            bottom: 50px;
            width: 164px;
            height: 50px;
            border-radius: 3px;
            cursor: pointer;
            background: linear-gradient(90deg, #66b3ffff 0%, #3377ffff 100%);
            color: #fff;
        }

        /* 卡片 */
        .pay-card {
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 20px;
            width: 154px;
            height: 60px;
            border-radius: 3px;
            border: 1px solid #0000001f;
            cursor: pointer;
        }

        .pay-card-img {
            margin-right: 10px;
            width: 30px;
            height: 30px;
            vertical-align: middle;
            border-radius: 7px;
        }

        .pay-name {
            color: #000000ff;
            font-size: 16px;
            font-weight: 400;

        }

        /* 支付弹窗样式 */
        .popup-mask {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: #00000080;
            transition: .3s ease-in;
            opacity: 0;
            z-index: -10;
        }

        .pay-popup {
            position: fixed;
            top: 50%;
            left: 50%;
            width: 500px;
            transform: translate(-50%, -50%);
            border-radius: 10px;
            background: #ffffffff;
            transition: .3s ease-in;
            opacity: 0;
            z-index: -10;
        }

        .popup-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            height: 60px;
            border-bottom: 1px solid #0000000f;
        }

        .popup-title {
            text-indent: 20px;
            color: #000000ff;
            font-size: 15px;
            font-weight: 400;
        }

        .popup-close {
            margin: 20px;
            width: 15px;
            height: 15px;
            cursor: pointer;

        }

        .popup-content {
            display: flex;
            flex-direction: column;
            align-items: center;
            margin: 50px 0 20px 0;
        }

        .popup-content img {
            width: 260px;
            height: 260px;

        }

        .popup-amount {
            margin: 20px 0;
            font-weight: 600;

        }

        .popup-amount span {
            font-size: 13px;
        }

        .popup-amount .amount-number {
            font-size: 22px;
        }

        .order-content {
            font-size: 15px;
            font-weight: 400;
        }

        .order-content span {
            color: #595959;
        }

        .order-content .order-number span {
            color: #000;
        }

        .popup-footer {
            display: flex;
            justify-content: center;
            align-items: center;
            height: 90px;
            border-top: 1px solid #0000000f;
            color: #808080ff;
            font-size: 15px;
            font-weight: 400;
        }

        .time-out {
            margin: 0 5px;
            color: #FF8718;
        }
        .cas-header {
            width: 100%;
            height: 80px;
            background-color: #fff;
        }

        .header-content {
            margin: 0 auto;
            width: 1200px;
            height: 100%;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .header-title {
            color: #000000ff;
            font-size: 20px;
            font-weight: 400;
        }

        .footer {
            margin-bottom: 50px;
            width: 100%;
            color: #a6a6a6ff;
            font-size: 16px;
            font-weight: 400;
            text-align: center;
        }
        .footer-fixed{
            position: fixed;
            bottom: 50px;
            margin-bottom: 0;
        }

        .order-remarks {
            display: flex;
            align-items: center;
            height: 0;
            max-height: 180px;
            margin-bottom: 70px;
            overflow: hidden;
            transition: .3s ease-out;
        }

        .order-remarks .title {
            white-space: nowrap;
        }

        .re-textaret {
            display: flex;
            align-items: center;
            width: 100%;
        }

        .order-remarks textarea {
            font-size: 16px;
            padding: 5px;
            width: 100%;
        }

        /* 去除输入框边框 */
        .order-remarks textarea:focus {
            outline: none;
        }

        .remarks-number {
            margin: 0 20px;
            color: #b3b3b3ff;
            font-size: 14px;
            font-weight: 400;
        }
        .remarks-but{
            margin-left: 50px;
            color: #468FF5;
            cursor: pointer;
        }
        .selected-pay-card {
            position: relative;
            border-color: #468FF5;
        }

        .selected-pay-card::before {
            content: '';
            position: absolute;
            top: 0;
            right: 0;
            display: block;
            width: 18px;
            height: 18px;
            background-image: url('/cashier/static/img/selfcashier-icon-check.svg');
            background-repeat: no-repeat;
            background-position: center;
            background-size: 100% 100%;
        }
    </style>
</head>
<body style="display: none">
<div class="cas-header">
    <div class="header-content">
        <#if cashierConfig.siteInfoType == 'DEFAULT'>
            <#if oemConfig.cashierLogoUrl ?? && oemConfig.cashierLogoUrl != '' >
                <img src="${oemConfig.cashierLogoUrl }" style="height: 30px; " alt="">
            <#else>
                <img src="${oemConfig.sysLogoUrl }" style="height: 30px; " alt="">
            </#if>
        </#if>
        <div class="header-title">便捷收银台</div>
    </div>
</div>
<div class="cas-wrapper">
    <div class="store-title">
        付款给：
        <#--        <div class="store-name">${mchName}</div>-->
        <div class="store-name">${storeName}</div>
    </div>
    <div class="amount">
        <div class="title">付款金额：</div>
        <div class="input-box">
            <input type="number" name="" id="" class="amount-input">
            <div class="unit">元</div>
        </div>
        <div class="remarks-but" data-value="add">添加备注</div>
    </div>
    <div class="order-remarks">
        <div class="title">备注：</div>
        <div class="re-textaret">
            <textarea name="" id="" cols="30" rows="3" class="remarks-input"></textarea>
            <span class="remarks-number">0/128</span>
        </div>
    </div>
    <div class="pay-type">
        <div class="title" style="line-height: 50px">支付方式：</div>
        <div class="pay-list-content">
            <div class="pay-title-list">
                <div class="list-title" data-value="onLine">在线支付</div>
                <div class="list-title" data-value="unionPay">银联模式</div>
            </div>
            <div class="list-content">

            </div>
        </div>
    </div>
    <div class="pay-button flex-center">立即支付</div>
</div>
<!-- 蒙层 -->
<div class="popup-mask"></div>
<!-- 支付弹窗 -->
<div class="pay-popup">
    <div class="popup-header">
        <p class="popup-title">扫码支付</p>
        <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 15 16" class="design-iconfont popup-close">
            <path fill-rule="evenodd" clip-rule="evenodd" d="M7.92847 7.29272L1.56445 0.928711L0.857346 1.63582L7.22136 7.99983L0.857422 14.3638L1.56453 15.0709L7.92847 8.70694L14.2924 15.0708L14.9995 14.3637L8.63557 7.99983L14.9996 1.63585L14.2925 0.928741L7.92847 7.29272Z" fill="#000"/>
        </svg>
    </div>
    <div class="popup-content">
        <img src="" class="pay-code" alt="">
        <div class="popup-amount">
            <span>￥</span><span class="amount-number"></span>
        </div>
        <div class="order-content">
            <span>订单号：</span>
            <span class="order-number"></span>
        </div>
    </div>
    <div class="popup-footer">
        请在
        <div class="time-out"><span class="minute">15</span>分<span class="second">30</span>秒</div>
        内完成支付
    </div>
</div>

<#if cashierConfig.siteInfoType == 'DEFAULT'>
    <div class="footer">${oemConfig.sysName} 提供技术支持</div>
</#if>

<script src="${staticCdnHost}/layui/2.4.3/layui.min.js"></script>
<#--<script src="./js/cashier-index.js"></script>-->
<script src="${staticCdnHost}/jquery/2.0.0/jquery.min.js"></script>
<script>
    var appId = "${appId}";
    var storeId = "${storeId}";
    let isSubmit = true
    let queryOrderTimeOut = undefined
    // 全部支付方式
    var allWaycode = ${allWaycode};

    let payType = undefined
    let buyerRemark = "";
    let imgBaseUrl = "/cashier/static/img/";
    const dataList = {
        //银联支付
        UP_B2B: {
            title: '银联企业网银',
            imgUrl: 'selfcashier-icon-unionpay2b.svg',
            isUnPay: true
        },
        UP_PC: {
            title: '银联网关',
            imgUrl: 'selfcashier-yin-wangguan.svg',
            isUnPay: true
        },
        UP_QR: {
            title: '银联二维码',
            imgUrl: 'selfcashier-yinlian-code.svg',
            isUnPay: true
        },
        // 在线支付
        QR_CASHIER: {
            title: '聚合扫码',
            imgUrl: 'selfcashier-san-code.svg',
        },
        ALI_PC: {
            title: '支付宝PC网站',
            imgUrl: 'selfcashier-zfb-pc.svg',
        },
        ALI_QR: {
            title: '支付宝二维码',
            imgUrl: 'selfcashier-zfb-code.svg',
        },
        WX_NATIVE: {
            title: '微信二维码',
            imgUrl: 'selfcashier-icon-wechat.svg',
        },
    }
    const renderPayCardDataList = []

    allWaycode.forEach(v => {
        if (dataList[v]) {
            dataList[v].value = v
            renderPayCardDataList.push(dataList[v])
        }
    })

    // 倒计时： s
    var downSecond = 0;
    let timeOut = undefined;

    layui.use(['jquery', 'element', 'layer', 'util'], function () {

        let $ = layui.$;
        var element = layui.element;
        var layer = layui.layer;
        var util = layui.util;

        $("body").show();

        var payOrderId = '';
        var mchOrderNo = '';
        var mchNo = '';

        $('.list-title').click(switchPayType) //切换支付方式
        $('.pay-button').click(debounce(submitPay,500,true))// 立即支付
        $('.popup-close').click(popupClose) //关闭弹窗
        $('.popup-mask').click(popupClose)//关闭弹窗
        $('.remarks-input').bind('input propertychange', remarkesInput) //监听输入框事件
        $('.remarks-but').click(addOrRemoveRemarkerInput)

        let initFunc = function () {
            onLine()
        }

        // 初始化
        initFunc();

        // 请求后盾代码封装公共函数
        let $reqApi = function (url, method, data) {
            return new Promise((resolve, reject) => {
                $.ajax({
                    url: url,
                    type: method,
                    data: data,
                    success: function (data) {

                        if (data && data.code == 0) {
                            return resolve(data.data)
                        } else {
                            layer.alert(data.msg)
                            return reject(data.msg);
                        }

                    }, error: function () {
                        return reject('请求接口异常');
                    }
                });
            })
        }

        // 提交支付
        function submitPay () {
            if(!isSubmit ) return

            if (timeOut) {
                clearInterval(timeOut)
            }
            // 校验金额
            const amount = $('input').val()
            $('.amount-number').text(amount) //设置金额

            const reg = /^([1-9]\d{0,4}|0)(\.\d{1,2})?$/;
            if (!amount || !reg.test(amount) || amount <= 0) {
                layer.alert('请输入正确的金额，0-100000之间(不包含100000)，最多两位小数');
                return false;
            }

            // 支付方式
            let wayCode = payType;
            if (!wayCode) {
                return layer.msg('请选择支付方式')
            }

            if (buyerRemark.length > 128) {
                return layer.msg('备注不得超过128字符')
            }

            let payDataType = null;
            // 根据不同的支付方式， 设置不同的支付信息
            if (wayCode == 'QR_CASHIER' || wayCode == 'ALI_QR' || wayCode == 'WX_NATIVE' || wayCode == 'UP_QR') {
                payDataType = 'codeImgUrl'
            }
            isSubmit = false
            $reqApi('/api/cashierPage/convertPayway/' + appId + '/' + storeId, 'post', {
                wayCode: wayCode,
                payDataType: payDataType,
                amount: amount,
                buyerRemark: buyerRemark
            }).then((bizData) => {
                isSubmit = true
                downSecond = bizData.expiredTime
                if (bizData.orderState != 3) {
                    if (bizData.payDataType == 'codeImgUrl') {
                        $('.pay-code').attr('src', bizData.payData)
                        popupOpen()
                        downMinTask();
                    } else if (bizData.payDataType == 'payurl') {
                        window.open(bizData.payData);
                    }
                    payOrderId = bizData.payOrderId;
                    mchOrderNo = bizData.mchOrderNo;
                    mchNo = bizData.mchNo;
                    $('.order-number').text(payOrderId) //设置订单号
                    queryOrderTask(); //轮询查单
                    return
                }else {
                    return layer.msg(bizData.errMsg)
                }
            }).catch(err => {
                isSubmit = true
                console.log("err", err)
            });
        }

        // 定时轮询查询订单
        let queryOrderTask = () => {
            queryOrderTimeOut = setInterval(()=>{
                if (mchOrderNo) {
                    $reqApi('/api/cashierPage/orderState/' + mchNo + '/' + mchOrderNo, 'post').then((bizData) => {
                        if (bizData.state == 2) {   // 支付成功
                            if (bizData.returnUrl) {  // 跳转到对应的页面（如果有）
                                location.href = bizData.returnUrl;
                            } else {
                                layer.msg('支付成功', {icon: 1, time: 0});
                            }
                        }
                    })
                }
            },5000)

        }


        // 定时更新倒计时内容
        let downMinTask = () => {
            timeOut = setInterval(() => {
                let hour = parseInt(downSecond / 3600);
                let min = parseInt((downSecond - hour * 3600) / 60);
                let second = (downSecond - hour * 3600) % 60;

                // 包含小时
                if (hour > 0) {
                    $('#downMinSpan').text((hour < 10 ? ('0' + hour) : hour) + ":" + (min < 10 ? ('0' + min) : min) + ":" + (second < 10 ? ('0' + second) : second))

                } else {
                    $('.minute').text(min)
                    $('.second').text(second)
                }

                downSecond--;

                if (downSecond < 0) {

                    return clearInterval(timeOut);
                }
                // setTimeout(downMinTask, 1000);
            }, 1000)
        }
    });

    const funObj = {
        onLine: onLine,
        unionPay: unionPay
    }

    function switchPayType () {
        payType = undefined

        $('.list-title').css({
            'color': '#808080',
            'borderColor': 'transparent'
        })
        this.style.borderColor = '#468ff5ff'
        this.style.color = '#468FF5'
        const objKey = this.getAttribute('data-value')
        funObj[objKey]()
    }

    // 在线支付
    function onLine () {
        // 清除所有子元素
        $('.list-content').children().remove()
        renderPayCardDataList.forEach(v => {
            if (!v.isUnPay) {
                // 重新渲染
                $('.list-content').append(
                    `<div class="pay-card" data-value="<#noparse>$</#noparse>{v.value}">
                <img class="pay-card-img" src="<#noparse>$</#noparse>{ imgBaseUrl + v.imgUrl}">
                <p class="pay-name"><#noparse>$</#noparse>{v.title}</p>
            </div> `
                )
            }
        })
        $('.pay-card').click(handlePayCard)
    }
    // 银联模式
    function unionPay () {
        // 清除所有子元素
        $('.list-content').children().remove()
        renderPayCardDataList.forEach(v => {
            if (v.isUnPay) {
                // 重新渲染
                $('.list-content').append(
                    `<div class="pay-card" data-value="<#noparse>$</#noparse>{v.value}">
                        <img class="pay-card-img" src="<#noparse>$</#noparse>{ imgBaseUrl + v.imgUrl}">
                        <p class="pay-name"><#noparse>$</#noparse>{v.title}</p>
                    </div> `
                )
            }
        })
        $('.pay-card').click(handlePayCard)
    }

    function handlePayCard(){
        $('.pay-card').removeClass('selected-pay-card')
        this.classList.add('selected-pay-card')

        payType = this.getAttribute('data-value')
    }

    // 控制弹窗开启关闭
    function popupOpen () {
        if (timeOut) {
            clearInterval(timeOut)
        }
        $('.popup-mask').css({
            'opacity': '1',
            'z-index': '10'
        })
        $('.pay-popup').css({
            'opacity': '1',
            'z-index': '100'
        })
    }
    function popupClose () {
        if (timeOut) {
            clearInterval(timeOut)
        }
        if(queryOrderTimeOut){
            clearInterval(queryOrderTimeOut)
        }
        $('.popup-mask').css({
            'opacity': '0',
            'z-index': '-10'
        })
        $('.pay-popup').css({
            'opacity': '0',
            'z-index': '-10'
        })
    }

    // 防抖函数
    function debounce(fn, delay, immdiate = false) {
        let timer = null
        let isInvoke = false
        return function _debounce(...arg) {
            if (timer) clearTimeout(timer)
            if (immdiate && !isInvoke) {
                fn.apply(this, arg)
                isInvoke = true
            } else {
                timer = setTimeout(() => {
                    fn.apply(this, arg)
                    isInvoke = false
                }, delay)
            }
        }
    }

    function remarkesInput () {
        let num = this.value.length

        var max = 128 // 最大字数

        if (this.value.length > max) {
            buyerRemark = this.value.slice(0, max);
            $('.remarks-input').val(buyerRemark)
            $('.remarks-input').blur()
            num = 128
            layer.msg("备注不得超过128字符")
        } else {
            buyerRemark = this.value
        }

        $('.remarks-number').text(num + '/128')
    }
    // 控制 备注输入框展示隐藏
    function addOrRemoveRemarkerInput () {
        const value = this.getAttribute('data-value')
        if (value == 'add') {
            this.innerText = '取消备注'
            $('.order-remarks').css({
                'height': 'auto',
                'maxHeight': '180px',
                'marginBottom': '70px'
            })
            this.setAttribute('data-value', 'remove')
        } else {
            this.innerText = '添加备注'
            $('.remarks-input').val('') //取消添加后清空输入框的值
            buyerRemark = ""
            $('.order-remarks').css({
                'height': 0,
                'margin': 0
            })
            this.setAttribute('data-value', 'add')
        }
    }

    // 判断视口大小
    window.addEventListener('resize',()=>{
        footerIsFixed()
    })

    function footerIsFixed() {
        const windowsHeight = document.documentElement.clientHeight
        if(windowsHeight > 750 ){
            $('.footer').addClass('footer-fixed')
        }else{
            $('.footer').removeClass('footer-fixed')
        }
    }
    footerIsFixed()
</script>
</body>
</html>
