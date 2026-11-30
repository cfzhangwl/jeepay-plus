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

import com.jeequan.jeepay.bizcommons.manage.qrshell.AbstractGenerator;
import com.jeequan.jeepay.bizcommons.manage.qrshell.ShellQRGenerator;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.QRCodeParams;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.MchQrcShell;
import com.jeequan.jeepay.db.entity.MchQrcodeCard;
import com.jeequan.jeepay.db.entity.MchStore;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchQrcShellService;
import com.jeequan.jeepay.service.impl.MchQrcodeCardService;
import com.jeequan.jeepay.service.impl.MchStoreService;
import com.jeequan.jeepay.service.impl.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;


/**
 * 二维码模板管理
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2022/1/17 14:22
 */
@RestController
@RequestMapping("/api/mchQrcShells")
public class MchQrcShellController extends CommonCtrl {

    @Autowired private MchQrcodeCardService mchQrcodeCardService;
    @Autowired private MchQrcShellService mchQrcShellService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private MchStoreService mchStoreService;

    /** 根据qrcId获取图片base64 **/
    @GetMapping("/viewByQrc/{qrcId}")
    public ApiRes viewByQrc(@PathVariable("qrcId") Long qrcId) throws Exception {

        MchQrcodeCard dbRecord = mchQrcodeCardService.getById(qrcId);

        String mchStoreName = "";
        if(dbRecord.getBindState() == CS.YES && dbRecord.getStoreId() != null && dbRecord.getStoreId() != 0){
            MchStore mchStore = mchStoreService.getById(dbRecord.getStoreId());
            mchStoreName = mchStore != null ? mchStore.getStoreName() : "";
        }

        AbstractGenerator shellGenerator = SpringBeansUtil.getBean(ShellQRGenerator.class);

        // 封装URL
        String qrUrlContent = sysConfigService.getDBApplicationConfig().genUniJsapiPayUrl(QRCodeParams.TYPE_QRC, dbRecord.getEntryPage(), qrcId + "", dbRecord.getUrlPlaceholder());

        if(dbRecord.getQrcShellId() == null || dbRecord.getQrcShellId() <= 0){
            //给前端拼接上 【 data:image/jpg;base64 】
            return ApiRes.ok("data:image/jpg;base64,"+ AbstractGenerator.convertImgBase64(shellGenerator.genQrImgBuffer(null, qrUrlContent, qrcId, mchStoreName, false)));
        }

        MchQrcShell mchQrcShell = mchQrcShellService.getById(dbRecord.getQrcShellId());
        if (mchQrcShell == null) {
            //给前端拼接上 【 data:image/jpg;base64 】
            return ApiRes.ok("data:image/jpg;base64,"+ AbstractGenerator.convertImgBase64(shellGenerator.genQrImgBuffer(null, qrUrlContent, qrcId, mchStoreName, false)));
        }

        BufferedImage bufferedImage = getAbstractGenerator(mchQrcShell.getStyleCode()).genQrImgBuffer(mchQrcShell.getConfigInfo(), qrUrlContent, qrcId, mchStoreName, false);

        //给前端拼接上 【 data:image/jpg;base64 】
        return ApiRes.ok("data:image/jpg;base64,"+ AbstractGenerator.convertImgBase64(bufferedImage));
    }


    private AbstractGenerator getAbstractGenerator(String code){

        AbstractGenerator generator = SpringBeansUtil.getBean(code + "Generator", AbstractGenerator.class);
        if(generator == null){
            throw new BizException("选择模板[" + code + "]不存在！");
        }
        return generator;
    }

}
