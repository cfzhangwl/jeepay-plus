package com.jeequan.jeepay.core.annotate;

import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;

import java.lang.annotation.*;

/**
 * @description:
 * @author: zx
 * @date: 2023/04/07 12:09
 */
@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface ChannelMchId {

    ChannelMchIdTypeEnum type();

}
