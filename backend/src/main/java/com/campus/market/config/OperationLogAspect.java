package com.campus.market.config;

import com.campus.market.annotation.OpLog;
import com.campus.market.entity.OperationLog;
import com.campus.market.repository.OperationLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

/**
 * 操作日志切面（AOP 环绕通知）。
 *
 *   · 拦截所有贴了 @OpLog 注解的 Controller 方法
 *   · 方法执行前后记录耗时；无论成功失败都写一条 operation_logs
 *   · 记录内容：操作人、模块、动作、参数摘要、IP、耗时、是否成功
 *   · 日志写入失败不影响业务（try/catch 吞掉）
 */
@Aspect
@Component
public class OperationLogAspect {

    private final OperationLogRepository repo;
    public OperationLogAspect(OperationLogRepository repo) { this.repo = repo; }

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint pjp, OpLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        boolean ok = true;
        try {
            return pjp.proceed();
        } catch (Throwable e) {
            ok = false;
            throw e;
        } finally {
            try {
                saveLog(pjp, opLog, System.currentTimeMillis() - start, ok);
            } catch (Exception ignored) {
                // 日志失败不能影响主流程
            }
        }
    }

    private void saveLog(ProceedingJoinPoint pjp, OpLog opLog, long costMs, boolean ok) {
        HttpServletRequest req = currentRequest();
        OperationLog log = new OperationLog();
        log.setModule(opLog.module());
        log.setAction(opLog.action());
        log.setCostMs(costMs);
        log.setSuccess(ok);
        log.setDetail(summarize(pjp.getArgs()));
        if (req != null) {
            Object u = req.getAttribute("username");
            log.setUsername(u == null ? "匿名" : String.valueOf(u));
            String ip = req.getHeader("X-Forwarded-For");
            log.setIp(ip != null && !ip.isBlank() ? ip.split(",")[0].trim() : req.getRemoteAddr());
        } else {
            log.setUsername("系统");
        }
        repo.save(log);
    }

    private HttpServletRequest currentRequest() {
        try {
            return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        } catch (Exception e) {
            return null;
        }
    }

    /** 把方法参数压成一行摘要，跳过 request/response/文件流这类不适合记录的参数 */
    private String summarize(Object[] args) {
        if (args == null || args.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (Object a : args) {
            if (a == null) continue;
            if (a instanceof HttpServletRequest || a instanceof HttpServletResponse || a instanceof MultipartFile) continue;
            String s;
            try { s = String.valueOf(a); } catch (Exception e) { continue; }
            if (s.length() > 90) s = s.substring(0, 90) + "...";
            if (sb.length() > 0) sb.append(" | ");
            sb.append(s);
        }
        String out = sb.toString();
        return out.length() > 240 ? out.substring(0, 240) : out;
    }
}
