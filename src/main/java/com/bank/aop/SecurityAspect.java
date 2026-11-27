package com.bank.aop;

import com.bank.security.AccessDeniedException;
import com.bank.security.RequiresRole;
import com.bank.security.SecurityContext;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

import java.lang.reflect.Method;

public final class SecurityAspect implements MethodInterceptor {
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        Method method = invocation.getMethod();
        RequiresRole requirement = method.getAnnotation(RequiresRole.class);
        if (requirement == null) {
            requirement = invocation.getThis().getClass()
                    .getMethod(method.getName(), method.getParameterTypes())
                    .getAnnotation(RequiresRole.class);
        }
        if (requirement != null && !SecurityContext.hasRole(requirement.value())) {
            throw new AccessDeniedException(
                    "role '" + requirement.value() + "' is required to call " + method.getName());
        }
        return invocation.proceed();
    }
}
