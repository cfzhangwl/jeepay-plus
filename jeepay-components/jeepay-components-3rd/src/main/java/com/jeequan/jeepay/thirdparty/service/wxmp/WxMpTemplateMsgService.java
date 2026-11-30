/*
 * Copyright (c) 2021-2031, 河北计全科技有限公司 (https://www.jeequan.com & jeequan@126.com).
 * <p>
 * Licensed under the GNU LESSER GENERAL PUBLIC LICENSE 3.0;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.gnu.org/licenses/lgpl.html
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jeequan.jeepay.thirdparty.service.wxmp;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.jeequan.jeepay.core.cache.RedisUtil;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchWxmpUser;
import com.jeequan.jeepay.core.interfaces.wxmp.IWxMpTemplateMsgService;
import com.jeequan.jeepay.core.model.DBWxMpConfig;
import com.jeequan.jeepay.core.model.wx.wxmp.WxUserInfo;
import com.jeequan.jeepay.thirdparty.model.WxmpServerContext;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.service.WxOAuth2Service;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpOAuth2ServiceImpl;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 微信公众号授权回调 code -> openid  实现类
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/6/8 17:22
 */
@Service
@Slf4j
@AllArgsConstructor
public class WxMpTemplateMsgService implements IWxMpTemplateMsgService {

    @Autowired
    private WxmpServerContext wxmpServerContext;

    @Override
    public WxUserInfo code2WxUserInfo(String code, DBWxMpConfig wxMpConfig) {

        try {
            WxMpService wxMpService = wxmpServerContext.getWxService(wxMpConfig);

            WxOAuth2Service wxOAuth2Service = new WxMpOAuth2ServiceImpl(wxMpService);
            WxOAuth2AccessToken accessToken = wxOAuth2Service.getAccessToken(code);

            WxOAuth2UserInfo wxOAuth2UserInfo = wxOAuth2Service.getUserInfo(accessToken, "zh_CN");

            WxUserInfo wxUserInfo = new WxUserInfo();
            BeanUtil.copyProperties(wxOAuth2UserInfo, wxUserInfo);

            return wxUserInfo;
        } catch (WxErrorException e) {
            log.error("获取微信授权信息失败", e);
        }

        return null;
    }

    @Override
    public void sendTemplateMessage(List<MchWxmpUser> userList, String templateMessage, DBWxMpConfig wxMpConfig) {

        // 构造模板消息
        WxMpTemplateMessage wxMpTemplateMessage = new WxMpTemplateMessage();
        wxMpTemplateMessage.setTemplateId(wxMpConfig.getPaySuccMsgTemplateId()); //模板ID

        List<WxMpTemplateData> dataList = JSON.parseArray(templateMessage, WxMpTemplateData.class);
        wxMpTemplateMessage.setData(dataList); // 模板内容

        WxMpService wxService = wxmpServerContext.getWxService(wxMpConfig);

        Set<String> openIdSet = userList.stream().map(MchWxmpUser::getWxOpenId).collect(Collectors.toSet());

        for (String openId : openIdSet) {

            try {
                wxMpTemplateMessage.setToUser(openId);

                wxService.getTemplateMsgService().sendTemplateMsg(wxMpTemplateMessage);

                log.info("微信公众号消息获取access_token={}", RedisUtil.getString(CS.CACHE_KEY_WX_JAVA+":access_token:"+wxMpConfig.getWxAppId()));

                log.info("微信公众号消息发送成功，toOpenId={}, templateMessage={}", openId, templateMessage);
            }catch (Exception e) {
                log.error("微信公众号消息发送失败：{}", e.getMessage(), e);
            }
        }
    }
}

