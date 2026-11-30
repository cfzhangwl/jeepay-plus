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
package com.jeequan.jeepay.mgr.ctrl.common;

import cn.hutool.core.io.FileUtil;
import com.google.zxing.WriterException;
import com.jeequan.jeepay.components.oss.config.OssYmlConfig;
import com.jeequan.jeepay.components.oss.model.OssFileConfig;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.utils.FileKit;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.thirdparty.util.CodeImgUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.File;
import java.io.IOException;

/*
 * 静态文件下载/预览 ctrl
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/6/8 17:08
 */
@Controller
public class StaticController extends CommonCtrl {

    /** 本地上传文件的访问地址路径前缀， 注意需要拼接上 servletContext , 详见 函数。  */
    private static final String LOCAL_OSS_MAPPING_PREFIX = "/api" + "/anon/localOssFiles";

    @Autowired private OssYmlConfig ossYmlConfig;

    /** 图片预览 **/
    @GetMapping(LOCAL_OSS_MAPPING_PREFIX + "/*/**")
    public ResponseEntity<InputStreamResource> imgView() {

        try {

            String pathAndFileName = cleanPath(this.getResultFilePath());

            //查找图片文件
            File imgFile = new File(ossYmlConfig.getOss().getFilePublicPath() + File.separator + pathAndFileName);
            if(!imgFile.isFile() || !imgFile.exists()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            //输出文件流（图片格式）
            HttpHeaders httpHeaders = new HttpHeaders();
            String mediaType = FileUtil.getMimeType(imgFile.getPath());

            // 如果获取不到文件类型， 则使用流的形式进行下载。
            if(StringUtils.isEmpty(mediaType)){
                httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                httpHeaders.setContentDisposition(ContentDisposition.attachment().filename(imgFile.getName()).build());
            }else{
                httpHeaders.setContentType(MediaType.parseMediaType(mediaType));

                // apk格式需要放置文件名称 -- linux环境可能能查询出inline类型， 但是win查询不到。 此处做下兼容。
                String suffix = FileKit.getFileSuffix(pathAndFileName, false);
                if(StringUtils.isNotEmpty(suffix) && suffix.equalsIgnoreCase("apk")){
                    httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                    httpHeaders.setContentDisposition(ContentDisposition.attachment().filename(imgFile.getName()).build());
                }

            }

            return new ResponseEntity<>(new InputStreamResource(FileUtil.getInputStream(imgFile)), httpHeaders, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("static file error", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 渠道订单号条形码图片预览
     * @return
     */
    @RequestMapping("/api/anon/localOssFiles/bar/{content}")
    @ResponseBody
    public void couponCode(@PathVariable("content") String content) throws IOException, WriterException {

        int width = getValIntegerDefault("width", 230);
        int height = getValIntegerDefault( "height", 75);
        CodeImgUtil.writeBarCode(response.getOutputStream(), content, width, height);
    }

    /** 地址过滤： 1. 非法路径过滤 2.特殊字符过滤。
     * 添加自： 20230629   Fortify 漏洞检测问题
     * **/
    private String cleanPath(String pathAndFileName){

        if(pathAndFileName == null){
            return null;
        }

        // 获取到文件路径地址
        String[] fileAndPathArray = pathAndFileName.split("\\/");

        // 安全验证是否和读取该文件
        if(fileAndPathArray.length < 1 || OssFileConfig.getOssFileConfigByBizType(fileAndPathArray[0]) == null){
            throw new BizException("路径不合法");
        }

        pathAndFileName = pathAndFileName.replaceAll("\\.\\.", "");

        String result = "";
        for (int i = 0 ; i < pathAndFileName.length(); i++ ){
            result += cleanChar(pathAndFileName.charAt(i));
        }

        return result;
    }

    private char cleanChar(char ac){

        for(int i = 48; i < 58; i++ ){
            if(ac == i){
                return (char) i;
            }
        }

        for(int i = 65; i < 91;  i++ ){
            if(ac == i){
                return (char) i;
            }
        }

        for(int i = 97; i < 123;  i++ ){
            if(ac == i){
                return (char) i;
            }
        }

        switch (ac){
            case '/': return '/';
            case '.': return '.';
            case '-': return '-';
            case '_': return '_';
            default: return '?';
        }
    }





    /** 返回请求文件的路径： 示例： oem/a989ea0e-1fc2-4c3c-8a82-26498ff2a199.png  **/
    private String getResultFilePath(){

        String requestURI = request.getRequestURI();

        // application.yml 配置的路径， 必须为 /开头
        String servletContextPath = request.getContextPath();
        if(StringUtils.isNotEmpty(servletContextPath) && !"/".equals(servletContextPath)){  // 当配置的不为空时，需要删除该路径。
            requestURI = requestURI.replace(servletContextPath, ""); // 删除前缀
        }

        // 实际文件路径 不包含开头的 /
        return requestURI.substring(LOCAL_OSS_MAPPING_PREFIX.length() + 1 );

    }



}
