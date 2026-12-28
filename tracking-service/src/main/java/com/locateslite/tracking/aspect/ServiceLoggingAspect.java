package com.locateslite.tracking.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    @Around("execution(public * com.locateslite.tracking.service..*(..))")
    public Object logExecution(ProceedingJoinPoint point) throws Throwable {
        long start = System.nanoTime();
        String operation = point.getSignature().toShortString();
        try {
            Object result = point.proceed();
            log.info("operation={} outcome=success durationMs={}", operation,
                    (System.nanoTime() - start) / 1_000_000);
            return result;
        } catch (Throwable ex) {
            log.warn("operation={} outcome=failure type={} durationMs={}", operation,
                    ex.getClass().getSimpleName(), (System.nanoTime() - start) / 1_000_000);
            throw ex;
        }
    }
}
