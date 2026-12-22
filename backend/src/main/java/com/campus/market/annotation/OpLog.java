package com.campus.market.annotation;

import java.lang.annotation.*;

/**
 * 业务操作日志注解。
 * 贴在 Controller 方法上，由 OperationLogAspect 环绕拦截：自动记录「谁、在哪个模块、做了什么、耗时多少」。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OpLog {
    /** 模块名，如：商品 / 订单 / 系统 */
    String module();
    /** 动作名，如：发布商品 / 审核通过 / 导出CSV */
    String action();
}
