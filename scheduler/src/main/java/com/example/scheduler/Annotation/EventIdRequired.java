package com.example.scheduler.Annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Controllerメソッドに付けることで、ログイン（セッション）チェックを強制する。
 */
@Target(ElementType.METHOD) // メソッドに使う
@Retention(RetentionPolicy.RUNTIME) // 実行時に使う（Interceptorで検出可能）
public @interface EventIdRequired {
}
