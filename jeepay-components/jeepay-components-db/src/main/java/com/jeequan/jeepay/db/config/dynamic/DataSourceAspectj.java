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
package com.jeequan.jeepay.db.config.dynamic;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
*
* 数据源切面
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/3/8 11:35
*/
@Component
@Aspect
@Order(0)
public class DataSourceAspectj {

    /**
     * 切入点
     */
    @Pointcut("@annotation(com.jeequan.jeepay.db.config.dynamic.DataSourceSwitch)")
    public void dsPointCut() { }

    /**
     * 围绕事件
     */
    @Around("dsPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {

        //获取方法注解
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        DataSourceSwitch dataSource = method.getAnnotation(DataSourceSwitch.class);
        if (dataSource != null) {
            DynamicDataSource.setDataSource(dataSource.value());
        }

        try {
            return point.proceed();  //处理函数
        }finally {
            // 销毁数据源 在执行方法之后
            DynamicDataSource.clear();
        }
    }

}
