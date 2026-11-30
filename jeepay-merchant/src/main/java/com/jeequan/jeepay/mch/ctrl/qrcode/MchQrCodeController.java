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
package com.jeequan.jeepay.mch.ctrl.qrcode;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchInfo;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.QRCodeParams;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.MchQrcodeCard;
import com.jeequan.jeepay.db.entity.MchStore;
import com.jeequan.jeepay.db.entity.MchStoreDevice;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchAppService;
import com.jeequan.jeepay.service.impl.MchInfoService;
import com.jeequan.jeepay.service.impl.MchQrcodeCardService;
import com.jeequan.jeepay.service.impl.MchStoreService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户应用管理类
 *
 * @author zhuxiao
 * @site https://www.jeequan.com
 * @date 2021-06-16 09:15
 */
@RestController
@RequestMapping("/api/mchQrCodes")
public class MchQrCodeController extends CommonCtrl {

    @Autowired private MchQrcodeCardService mchQrcodeCardService;
    @Autowired private MchStoreService mchStoreService;
    @Autowired private MchAppService mchAppService;
    @Autowired private MchInfoService mchInfoService;

    @PreAuthorize("hasAuthority('ENT_MCH_QR_CODE_LIST')")
    @GetMapping
    public ApiRes list() {

        // 构造查询条件
        MchQrcodeCard mchQrCode = getObject(MchQrcodeCard.class);
        mchQrCode.setBindState(CS.YES);
        mchQrCode.setMchNo(getCurrentMchNo());

        // 融合搜索内容，包括ID、金额、名称
        String appSearchData = getValString("appSearchData");
        mchQrCode.addExt("appSearchData", appSearchData);
        LambdaQueryWrapper<MchQrcodeCard> wrapper = MchQrcodeCard.gw();
        // 门店条件
        List<Long> storeIdList = getCurrentUser().getStoreIdList();
        if (CollectionUtil.isNotEmpty(storeIdList)) {
            wrapper.in(MchQrcodeCard::getStoreId, storeIdList);
        }

        return ApiRes.page(mchQrcodeCardService.selectPageRecords(getIPage(), mchQrCode, wrapper));
    }

    @PreAuthorize("hasAuthority('ENT_MCH_QR_CODE_ADD')")
    @MethodLog(remark = "新建商户自制码牌")
    @PostMapping
    public ApiRes add() {

        // 处理金额类型
        handleParamAmount("fixedPayAmount");

        MchQrcodeCard mchQrCode = getObject(MchQrcodeCard.class);
        mchQrCode.setMchNo(getCurrentMchNo());
        mchQrCode.setQrcBelongType(MchQrcodeCard.QRC_BELONG_TYPE_MCH); // 商户自制码牌

        // ID
        mchQrCode.setQrcId(SeqKit.genQrcodeCardId());

        // 未传入商户appId 则使用默认应用
        if(StringUtils.isEmpty(mchQrCode.getAppId())){
            mchQrCode.setAppId(mchAppService.getDefaultApp(getCurrentMchNo()).getAppId());
        }

        MchStore mchStore = mchStoreService.queryDefaultStore(getCurrentMchNo());
        if(mchStore == null){
            throw new BizException("门店不存在！");
        }
        mchQrCode.setStoreId(mchStore.getStoreId());
        mchQrCode.setBindState(CS.YES); // 默认已绑定

        boolean result = mchQrcodeCardService.save(mchQrCode);
        if (!result) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }
        return ApiRes.ok();
    }

    @PreAuthorize("hasAnyAuthority('ENT_MCH_QR_CODE_VIEW', 'ENT_MCH_QR_CODE_EDIT')")
    @GetMapping("/{recordId}")
    public ApiRes detail(@PathVariable("recordId") Long recordId) {

        MchQrcodeCard dbRecord = mchQrcodeCardService.getById(recordId);

        if (dbRecord == null || !dbRecord.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        // 添加商户、门店、应用名称
        if (dbRecord.getBindState() == CS.YES) {
            if (dbRecord.getStoreId() != null) {
                MchStore mchStore = mchStoreService.getById(dbRecord.getStoreId());
                if (mchStore != null) {
                    dbRecord.addExt("storeName", mchStore.getStoreName());
                }
            }

            if (StringUtils.isNotBlank(dbRecord.getAppId())) {
                MchApp mchApp = mchAppService.getById(dbRecord.getAppId());
                if (mchApp != null) {
                    dbRecord.addExt("appName", mchApp.getAppName());
                }
            }
        }

        // 封装URL
        dbRecord.addExt("qrUrl", sysConfigService.getDBApplicationConfig().genUniJsapiPayUrl(QRCodeParams.TYPE_QRC, dbRecord.getEntryPage(), recordId + "", dbRecord.getUrlPlaceholder()));
        return ApiRes.ok(dbRecord);
    }

    @PreAuthorize("hasAuthority('ENT_MCH_QR_CODE_EDIT')")
    @MethodLog(remark = "更新二维码信息")
    @PutMapping("/{recordId}")
    public ApiRes update(@PathVariable("recordId") Long recordId) {

        // 处理金额类型
        handleParamAmount("fixedPayAmount");

        MchQrcodeCard mchQrCode = getObject(MchQrcodeCard.class);
        mchQrCode.setQrcId(recordId);
        mchQrCode.setCreatedAt(null);
        mchQrCode.setUpdatedAt(null);

        MchQrcodeCard dbRecord = mchQrcodeCardService.getById(recordId);
        if (dbRecord == null || !dbRecord.getMchNo().equals(getCurrentMchNo())) {
            throw new BizException("无权操作！");
        }

        mchQrcodeCardService.updateOrReBindQR(mchQrCode, dbRecord);

        return ApiRes.ok();
    }

    @PreAuthorize("hasAuthority('ENT_MCH_QR_CODE_DEL')")
    @MethodLog(remark = "删除二维码")
    @DeleteMapping("/{recordId}")
    public ApiRes delete(@PathVariable("recordId") Long recordId) {
        MchQrcodeCard mchQrCode = mchQrcodeCardService.getById(recordId);

        if (!mchQrCode.getMchNo().equals(getCurrentMchNo())) {
            throw new BizException("无权操作！");
        }

        mchQrcodeCardService.removeById(recordId);
        return ApiRes.ok();
    }



    /** 解析二维码 && 验证二维码是否可绑定 **/
    @GetMapping("/parseQrCodeUrl")
    public ApiRes parseQrCodeUrl() {

        String url = getValStringRequired("qrUrl");

        // 不是支付平台开头的， 说明不是可用二维码
        if(!url.startsWith(sysConfigService.getDBApplicationConfig().getPaySiteUrl())){
            throw new BizException("二维码解析失败");
        }

        int tokenIndex = url.indexOf("jeepayToken=");
        if(tokenIndex <= 0){
            throw new BizException("二维码解析失败");
        }

        String jeepayToken = url.substring(tokenIndex + 12);

        QRCodeParams qrCodeParams = JSON.parseObject(JeepayKit.aesDecode(jeepayToken), QRCodeParams.class); //解析token

        MchQrcodeCard mchQrcodeCard = mchQrcodeCardService.getById( qrCodeParams.getId());

        // 不存在  不可用 已绑定
        if(mchQrcodeCard == null || mchQrcodeCard.getQrcState() != CS.YES || mchQrcodeCard.getBindState() != CS.NO){
            throw new BizException("二维码不存在");
        }

        return ApiRes.ok(mchQrcodeCard.getQrcId());
    }

    /** 绑定空码 **/
    @PostMapping("/bindEmptyQR")
    @PreAuthorize("hasAuthority('ENT_MCH_QR_CODE_ADD')")
    public ApiRes bindEmptyQR() {

        // 处理金额类型
        handleParamAmount("fixedPayAmount");

        MchQrcodeCard record = getObject(MchQrcodeCard.class);
        record.setMchNo(getCurrentMchNo());

        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());
        record.setAgentNo(mchInfo.getAgentNo());

        MchQrcodeCard mchQrcodeCard = mchQrcodeCardService.getById( record.getQrcId());

        // 不存在  不可用 已绑定
        if(mchQrcodeCard == null || mchQrcodeCard.getBindState() != CS.NO || mchQrcodeCard.getQrcState() != CS.YES){
            throw new BizException("二维码不存在");
        }

        // 未传入商户appId 则使用默认应用
        if(StringUtils.isEmpty(record.getAppId())){
            record.setAppId(mchAppService.getDefaultApp(getCurrentMchNo()).getAppId());
        }

        if(record.getStoreId() == null ){
            throw new BizException("请选择门店");
        }

        record.setBindState(CS.YES); //已绑定

        mchQrcodeCardService.bindEmptyQR(record);

        return ApiRes.ok();
    }

    /**
     * @Author: zx
     * @Description: 解绑码牌
     * @Date: 15:59 2022/5/30
    */
    @PreAuthorize("hasAuthority('ENT_MCH_QR_CODE_EDIT')")
    @PostMapping("/unbind/{qrcId}")
    public ApiRes unbind(@PathVariable("qrcId") Long qrcId) {

        MchQrcodeCard dbRecord = mchQrcodeCardService.getById(qrcId);
        if (dbRecord == null || !dbRecord.getMchNo().equals(getCurrentMchNo()) || dbRecord.getQrcBelongType() != MchQrcodeCard.QRC_BELONG_TYPE_ISV_PRE) {
            return ApiRes.customFail("解绑失败");
        }

        mchQrcodeCardService.unbind(dbRecord);

        return ApiRes.ok();
    }

    /**
     * @Author: zx
     * @Description: 查看码牌绑定的设备列表
     * @Date: 15:59 2022/5/30
     */
    @PreAuthorize("hasAnyAuthority('ENT_MCH_QR_CODE_EDIT', 'ENT_MCH_QR_CODE_VIEW')")
    @GetMapping("/bindDevice/{qrcId}")
    public ApiRes bindDevice(@PathVariable("qrcId") Long qrcId) {

        MchQrcodeCard dbRecord = mchQrcodeCardService.getById(qrcId);
        if (dbRecord == null || !dbRecord.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        IPage<MchStoreDevice> page = mchQrcodeCardService.getBindDevice(getIPage(), dbRecord, null);

        return ApiRes.page(page);
    }

}
