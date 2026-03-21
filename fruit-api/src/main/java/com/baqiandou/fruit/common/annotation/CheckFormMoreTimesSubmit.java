package com.baqiandou.fruit.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 表单重复提交校验.
 * @author surjur
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface CheckFormMoreTimesSubmit {

    /** 多久之后能够重复点击，单位：秒 **/
    int delaySeconds() default 2;
}
