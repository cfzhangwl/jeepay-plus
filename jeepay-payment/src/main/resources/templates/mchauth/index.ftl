<!DOCTYPE HTML>
<html>
<head>
    <meta charset="utf-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1, user-scalable=no">
    <title>提示信息</title>
    <link rel="stylesheet" href="//cdn.bootcss.com/weui/1.1.1/style/weui.min.css">
    <link rel="stylesheet" href="//cdn.bootcss.com/jquery-weui/1.0.1/css/jquery-weui.min.css">
    <style>
        .auth-result {
            width: 100%;
            padding-top: 80px;
            display: flex;
            flex-direction: column;
            align-items: center;
        }
        .demos-title {
            padding-top: 10px;
        }
    </style>
</head>
<body ontouchstart>
<header class='demos-header auth-result'>
    <#if errMsg ??>
        <img style="width: 80px;height: 80px;" src="https://jeequan.oss-cn-beijing.aliyuncs.com/jeepay/zft/mch/close.png">
        <h2 class="demos-title">授权失败</h2>
        <p> 错误信息：${errMsg}</p>
    <#else>
        <img style="width: 80px;height: 80px;" src="https://jeequan.oss-cn-beijing.aliyuncs.com/jeepay/zft/mch/success.png">
        <h1 class="demos-title">授权成功</h1>
        <center style="margin-top: 20px">
            <h3 style="color: red">请长按下方二维码图片并关注公众号</h3>
            <#if wxmpQrUrl ??>
                <img style="width: 200px;height: 200px;" src="${wxmpQrUrl}">
            </#if>
        </center>
    </#if>

</header>
<div class="page__bd">
    <div class="weui_msg">
        <div class="weui_icon_area"><i class="weui_icon_warn weui_icon_msg"></i></div>
        <div class="weui_text_area">
        </div>
        <div class="weui_extra_area">
        </div>
    </div>
</div>
<script src="//cdn.bootcss.com/jquery/1.11.0/jquery.min.js"></script>
<script src="//cdn.bootcss.com/jquery-weui/1.0.1/js/jquery-weui.min.js"></script>
</body>

</html>
