<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
    <title>支付完成</title>
    <link rel="stylesheet" href="${staticCdnHost}/layui/2.4.3/css/layui.css">
    <style>
        .mainDiv1 {color:lightseagreen; text-align:center; margin-top: 50px;}
        .mainDiv2 {text-align:center; margin-top: 10px;}
        .mainDiv3 {text-align:center; margin-top: 200px;}
        .mainDivTitle {text-align:center; margin-top: 20px; color:orangered }
    </style>
</head>
<body>

<div class="mainDiv1 layui-fluid">
    <i class="layui-icon" style="font-size:100px;">&#x1005;</i>
</div>
<div class="mainDiv2 layui-fluid">
    <span style="font-size:16px">支付成功</span>
</div>

<div class="mainDiv3 layui-fluid">
    <a class="layui-btn layui-btn-primary closeBtn">关闭页面</a>
</div>

<script src="${staticCdnHost}/layui/2.4.3/layui.min.js"></script>
<script>
    layui.use(['jquery'], function(){
        layui.$(".closeBtn").click(function(){
            var ua = navigator.userAgent.toLowerCase();
            if(ua.match(/MicroMessenger/i)=="micromessenger") {
                WeixinJSBridge.call('closeWindow');

                if (typeof WeixinJSBridge == "undefined"){
                    document.addEventListener('WeixinJSBridgeReady', function () {
                        WeixinJSBridge.call('closeWindow')
                    }, false);
                }

            }else if(ua.indexOf("alipay") != -1 || ua.match(/Alipay/i)=="alipay"){
                AlipayJSBridge.call('exitApp');

                if (!window.AlipayJSBridge) {
                    document.addEventListener('AlipayJSBridgeReady', function () {
                        AlipayJSBridge.call('exitApp')
                    }, false);
                }

            }else{
                window.close();
            }
        });
    });
</script>
</body>
</html>
