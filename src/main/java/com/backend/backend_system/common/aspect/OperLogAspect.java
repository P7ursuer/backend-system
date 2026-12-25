package com.backend.backend_system.common.aspect;

import com.backend.backend_system.common.annotation.OperLog;
import com.backend.backend_system.entity.SysOperLog;
import com.backend.backend_system.mapper.SysOperLogMapper;
import com.backend.backend_system.security.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志切面：只记录标注了 {@link OperLog} 的 Controller 非 GET 请求，
 * 记录失败不影响业务主流程。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private static final int MAX_LENGTH = 2000;

    private final SysOperLogMapper operLogMapper;
    private final ObjectMapper objectMapper;

    @Around("execution(public * com.backend.backend_system.controller..*.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        OperLog annotation = resolveAnnotation(joinPoint);
        HttpServletRequest request = currentRequest();
        if (annotation == null || request == null || !shouldRecord(request)) {
            return joinPoint.proceed();
        }
        try {
            Object result = joinPoint.proceed();
            record(joinPoint, annotation, request, null);
            return result;
        } catch (Throwable ex) {
            record(joinPoint, annotation, request, ex);
            throw ex;
        }
    }

    private OperLog resolveAnnotation(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog annotation = AnnotatedElementUtils.findMergedAnnotation(method, OperLog.class);
        if (annotation == null) {
            annotation = AnnotatedElementUtils.findMergedAnnotation(
                    AopUtils.getTargetClass(joinPoint.getTarget()), OperLog.class);
        }
        return annotation;
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private boolean shouldRecord(HttpServletRequest request) {
        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method)) {
            return false;
        }
        String uri = request.getRequestURI();
        return !(uri.startsWith("/api/app/") || uri.startsWith("/api/open/")
                || uri.startsWith("/api/file/") || uri.startsWith("/api/auth/"));
    }

    private void record(ProceedingJoinPoint joinPoint, OperLog annotation,
                        HttpServletRequest request, Throwable error) {
        try {
            SysOperLog operLog = new SysOperLog();
            String title = annotation.title();
            operLog.setTitle(truncate(title, 64));
            operLog.setBusinessType(truncate(businessType(annotation, request.getMethod()), 32));
            operLog.setMethod(truncate(joinPoint.getSignature().getDeclaringTypeName()
                    + "." + joinPoint.getSignature().getName(), 255));
            operLog.setRequestMethod(request.getMethod());
            operLog.setOperName(truncate(currentUsername(), 64));
            operLog.setOperUrl(truncate(request.getRequestURI(), 255));
            operLog.setOperIp(truncate(request.getRemoteAddr(), 64));
            operLog.setOperParam(truncate(serializeArgs(joinPoint.getArgs()), MAX_LENGTH));
            operLog.setStatus(error == null ? 0 : 1);
            operLog.setErrorMsg(error == null ? null : truncate(error.getMessage(), MAX_LENGTH));
            operLogMapper.insert(operLog);
        } catch (Exception ex) {
            log.warn("操作日志记录失败: {}", ex.getMessage());
        }
    }

    private String businessType(OperLog annotation, String requestMethod) {
        if (annotation.businessType() != null && !annotation.businessType().isBlank()) {
            return annotation.businessType();
        }
        return switch (requestMethod.toUpperCase()) {
            case "POST" -> "新增";
            case "PUT", "PATCH" -> "修改";
            case "DELETE" -> "删除";
            default -> "操作";
        };
    }

    private String currentUsername() {
        try {
            return SecurityUtils.getUsername();
        } catch (Exception ex) {
            return null;
        }
    }

    private String serializeArgs(Object[] args) {
        List<Object> payload = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null || arg instanceof HttpServletRequest || arg instanceof HttpServletResponse
                    || arg instanceof MultipartFile || arg instanceof MultipartFile[]) {
                continue;
            }
            payload.add(arg);
        }
        if (payload.isEmpty()) {
            return null;
        }
        try {
            String json = objectMapper.writeValueAsString(payload);
            return json.replaceAll("(\"(?:password|oldPassword|newPassword)\"\\s*:\\s*)\"[^\"]*\"", "$1\"***\"");
        } catch (Exception ex) {
            return payload.toString();
        }
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
