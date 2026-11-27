package com.bank.aop;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

import java.util.Objects;
import java.util.function.Consumer;

public final class LoggingAspect implements MethodInterceptor {
    private final Consumer<String> logger;

    public LoggingAspect(Consumer<String> logger) {
        this.logger = Objects.requireNonNull(logger, "logger must not be null");
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        String methodName = invocation.getMethod().getName();
        logger.accept("ENTER " + methodName);
        try {
            Object result = invocation.proceed();
            logger.accept("EXIT " + methodName);
            return result;
        } catch (Throwable failure) {
            logger.accept("ERROR " + methodName + ": " + failure.getClass().getSimpleName());
            throw failure;
        }
    }
}
