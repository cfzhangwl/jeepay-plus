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
package com.jeequan.jeepay.core.model;

import com.jeequan.jeepay.core.model.applyment.ApplymentBasicInfo;
import lombok.Data;

/**
 * OCR识别参数
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/1/12 11:06
 */
@Data
public class OCRImgParams extends ApplymentBasicInfo {

    /** [营业执照]法人姓名 **/
    private String licensePerson;
    /** [营业执照]经营范围 **/
    private String licenseBusiness;
    /** 法人性别 **/
    private String idcardSex;

}
