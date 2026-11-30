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

import com.alibaba.fastjson.JSON;
import lombok.Data;

@Data
public class DBOSSConfig {

    private String ossUseType;
    private String aliyunOssConfig;
    /** oss公共读文件地址 **/
    private String ossPublicSiteUrl;

    private AliyunOssConfigModel aliyunOssConfigModel;

    public AliyunOssConfigModel getAliyunOssConfigModel(){
        if(aliyunOssConfigModel != null){
            return aliyunOssConfigModel;
        }

        AliyunOssConfigModel parseObject = JSON.parseObject(this.aliyunOssConfig, AliyunOssConfigModel.class);
        this.aliyunOssConfigModel = parseObject;
        return parseObject;
    }

    @Data
    public static class AliyunOssConfigModel{
        private String endpoint;
        private String publicBucketName;
        private String privateBucketName;
        private String accessKeyId;
        private String accessKeySecret;
        private Long expireTime;
    }

}

