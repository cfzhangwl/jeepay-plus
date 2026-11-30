<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <title>支付成功</title>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0,maximum-scale=1.0,minimum-scale=1.0,user-scalable=no"/>
    <script type="text/javascript" charset="UTF-8" src="https://wx.gtimg.com/pay_h5/goldplan/js/jgoldplan-1.0.0.js"></script>
    <style>
        * {
            margin: 0;
            padding: 0;
        }
        body {
            margin-top: 5vh;
            width: 100%;
            height: 95vh;
            display: flex;
            flex-direction: column;
            justify-content: space-around;
            align-items: center;
        }
        .pay-success, .pay-mch {
            display: flex;
            flex-direction: column;
            align-items: center;
        }
        .pay-success .img {
            width: 40px;
            object-fit: cover;
        }
        .pay-success .title {
            color: rgba(0, 0, 0, 1);
            font-size: 18px;
            font-weight: 600;
            padding-top: 15px;
            padding-bottom: 30px;
        }
        .pay-amount {
            display: flex;
            flex-direction: row;
            align-items: flex-start;
            transform: translateY(-20px);
            color: rgba(0, 0, 0, 1);
            font-size: 40px;
            font-weight: 600;
        }
        .pay-amount .tips {
            color: rgba(0, 0, 0, 1);
            font-size: 20px;
            font-weight: 700;
            padding-top: 10px;
        }
        .pay-mch .name {
            color: rgba(153, 153, 153, 1);
            font-size: 14px;
            font-weight: 500;

        }
        .pay-mch .btn {
            margin-top: 20px;
            width: 160px;
            padding: 8px 15px;
            display: flex;
            justify-content: center;
            align-items: center;
            border-radius: 5px;
            background: rgba(0, 194, 80, 1);
            color: rgba(255, 255, 255, 1);
            font-size: 18px;
            font-weight: 500;
            opacity: 0;
        }
    </style>
</head>
<body>
    <div class="pay-success">
        <image class="img" src="https://jeepaypublic.oss-cn-beijing.aliyuncs.com/oem/4f124f94-adb0-4072-be6e-54e51ed3cee4.png"></image>
        <div class="title">支付成功</div>
    </div>
    <div class="pay-amount">
        <span class="tips">￥</span>
        <span class="amount">${(amount/100)?string("#.##")}</span>
    </div>
    <div class="pay-mch">
        <div class="name">付款给${mchShortName}</div>
        <div class="btn" id="jumpBtn" onClick="jumpOut()">完成</div>
    </div>

    <script>
        // 订单同步跳转地址
        let returnUrl = '${returnUrl}'
        if (returnUrl) {
            jumpBtn.style.opacity = 1
        }

        // 初始化
        function init() {
            let mchData = {action: 'onIframeReady', displayStyle: 'SHOW_CUSTOM_PAGE'}
            let postData = JSON.stringify(mchData)
            parent.postMessage(postData, 'https://payapp.weixin.qq.com')
        }
        init()

        function jumpOut() {
            if (returnUrl) {
                let mchData = {action: 'jumpOut', jumpOutUrl: returnUrl}
                let postData = JSON.stringify(mchData)
                parent.postMessage(postData, 'https://payapp.weixin.qq.com')
                /*var ua = navigator.userAgent.toLowerCase();
                if (ua.match(/MicroMessenger/i) == "micromessenger") {
                    if (typeof WeixinJSBridge == "undefined"){
                        document.addEventListener('WeixinJSBridgeReady', function () {
                            WeixinJSBridge.call('closeWindow')
                        }, false);
                    }else {
                        WeixinJSBridge.call('closeWindow');
                    }
                } else {
                    window.close();
                }*/
            }
        }
    </script>
</body>
</html>
