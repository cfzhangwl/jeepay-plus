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
package com.jeequan.jeepay.components.oss.model;

import cn.hutool.core.io.file.FileWriter;
import com.jeequan.jeepay.core.exception.BizException;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/***
* 构建一个MultipartFile 用作自定义上传
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/1/18 12:33
*/
public class MockMultipartFile implements MultipartFile {

    private String originalFilename;

    private Long size;

    private InputStream inputStream;

    public MockMultipartFile(String originalFilename, Long size, InputStream inputStream){
        this.originalFilename = originalFilename;
        this.size = size;
        this.inputStream = inputStream;
    }

    @Override
    public String getName() {
        return this.originalFilename;
    }

    @Override
    public String getOriginalFilename() {
        return this.originalFilename;
    }

    @Override
    public String getContentType() {
        throw new BizException("方法未实现");
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public long getSize() {
        return this.size;
    }

    @Override
    public byte[] getBytes() throws IOException {
        throw new IOException("方法未实现");
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return this.inputStream;
    }

    @Override
    public void transferTo(File dest) throws IOException, IllegalStateException {
        FileWriter.create(dest).writeFromStream(inputStream);
    }
}
