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
package com.jeequan.jeepay.service.impl;

import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IOCRApiService;
import com.jeequan.jeepay.core.model.DBOCRConfig;
import com.jeequan.jeepay.core.model.OCRImgParams;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/1/12 15:21
 */
@Service
public class ImgInfoService {

    @Autowired private SysConfigService sysConfigService;

    public OCRImgParams getImgInfo(String imgUrl, String type) {
        OCRImgParams ocrImgParams = new OCRImgParams();
        // OCR配置
        DBOCRConfig ocrConfig = sysConfigService.getOcrConfig();
        // 是否开启了ocr图片识别
        if (ocrConfig.getOcrState() == CS.NO) {
            return ocrImgParams;
        }

        // 当前OCR开启类型
        byte ocrType = ocrConfig.getOcrType();
        String ocrTypeStr = "";
        if (DBOCRConfig.OCR_TYPE_TENCENT == ocrType) {
            ocrTypeStr = DBOCRConfig.OCR_TENCENT;
        }else if (DBOCRConfig.OCR_TYPE_ALI == ocrType) {
            ocrTypeStr = DBOCRConfig.OCR_ALI;
        }

        IOCRApiService ocrApiService = SpringBeansUtil.getBean( ocrTypeStr + "OCRApiService", IOCRApiService.class);

        // 身份证信息
        if (DBOCRConfig.OCR_TYPE_ID_CARD.equals(type)) {
            ocrImgParams = ocrApiService.getIdCardInfo(imgUrl);

        //  银行卡信息
        }else if (DBOCRConfig.OCR_TYPE_BANK_CARD.equals(type)) {
            ocrImgParams = ocrApiService.getBankCardInfo(imgUrl);

        // 营业执照信息
        }else if (DBOCRConfig.OCR_TYPE_LICENSE.equals(type)) {
            ocrImgParams = ocrApiService.getBusinessLicenceInfo(imgUrl);

        }
        if (ocrImgParams == null) {
            throw new BizException("图片识别异常，请联系管理员");
        }
        return ocrImgParams;
    }

}
