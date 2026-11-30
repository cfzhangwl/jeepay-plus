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
package com.jeequan.jeepay.mgr.ctrl.merchant;

import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.OCRImgParams;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.ImgInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 图片信息OCR
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/1/12 15:15
 */
@RestController
@RequestMapping("/api/imgInfo")
public class ImgInfoOCRController extends CommonCtrl {

    @Autowired private ImgInfoService imgInfoService;

    /** 图片信息 **/
    @PreAuthorize("hasAuthority('ENT_MCH_IMG_OCR_DETAIL')")
    @PostMapping("/detail")
    public ApiRes detail() {
        String imgUrl = getValStringRequired("imgUrl");
        String type = getValStringRequired("type");
        // 调用ocr接口
        OCRImgParams imgParams = imgInfoService.getImgInfo(imgUrl, type);
        return ApiRes.ok(imgParams);
    }


}
