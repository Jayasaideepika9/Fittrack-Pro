package com.fittrackpro.notification.aop;

import java.util.Arrays;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("within(com.fittrackpro.notification.controller..*) || within(com.fittrackpro.notification.service..*) || within(com.fittrackpro.notification.repository..*)")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String signature = joinPoint.getSignature().toShortString();
        if (LOGGER.isInfoEnabled()) {
            LOGGER.info("Entering {} with args={}", signature, Arrays.toString(joinPoint.getArgs()));
        }
        try {
            Object result = joinPoint.proceed();
            if (LOGGER.isInfoEnabled()) {
                LOGGER.info("Exiting {} in {} ms", signature, System.currentTimeMillis() - start);
            }
            return result;
        } catch (Exception ex) {
            LOGGER.warn("Execution failed in {} after {} ms", signature, System.currentTimeMillis() - start, ex);
            throw ex;
        }
    }
}
