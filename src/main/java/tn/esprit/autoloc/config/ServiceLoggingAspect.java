package tn.esprit.autoloc.config;

import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/** Journalise les appels publics aux services sans enregistrer leurs données métier. */
@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

    @Pointcut("execution(public * tn.esprit.autoloc.service..*.*(..))")
    public void serviceMethod() {
    }

    @Before("serviceMethod()")
    public void logStart(JoinPoint point) {
        log.info("[AOP] @Before | {} | Début", method(point));
    }

    @AfterReturning("serviceMethod()")
    public void logSuccess(JoinPoint point) {
        log.info("[AOP] @AfterReturning | {} | Succès", method(point));
    }

    @AfterThrowing(pointcut = "serviceMethod()", throwing = "error")
    public void logFailure(JoinPoint point, Throwable error) {
        log.warn("[AOP] @AfterThrowing | {} | {}", method(point), error.getClass().getSimpleName());
    }

    @After("serviceMethod()")
    public void logEnd(JoinPoint point) {
        log.info("[AOP] @After | {} | Fin", method(point));
    }

    @Around("serviceMethod()")
    public Object measureDuration(ProceedingJoinPoint point) throws Throwable {
        long start = System.nanoTime();
        try {
            return point.proceed();
        } finally {
            long micros = TimeUnit.NANOSECONDS.toMicros(System.nanoTime() - start);
            log.info("[AOP] @Around | {} | Durée = {} µs", method(point), micros);
        }
    }

    private String method(JoinPoint point) {
        return point.getTarget().getClass().getSimpleName() + "." + point.getSignature().getName();
    }
}
