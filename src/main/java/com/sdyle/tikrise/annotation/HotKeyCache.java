package com.sdyle.tikrise.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface HotKeyCache {

    /**
     * 缓存的 Key，支持 SpEL 表达式
     * 例如："'bank_detail_' + #id"
     */
    String key();

    /**
     * 是否强制更新本地缓存（即使已经是热 Key，也重新 smartSet）
     * 默认为 true，保证数据的一致性
     */
//    boolean update() default true;
}