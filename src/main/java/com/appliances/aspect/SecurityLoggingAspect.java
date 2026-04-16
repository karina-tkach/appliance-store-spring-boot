package com.appliances.aspect;

import com.appliances.security.dto.AuthRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class SecurityLoggingAspect {

    @Before("execution(* com.appliances.security.AuthController.login(..))")
    public void logBeforeLogin(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length > 0 && args[0] != null) {
            log.info("SECURITY: Login attempt for user");
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.appliances.security.AuthService.login(..))",
            returning = "result"
    )
    public void logLoginResult(JoinPoint joinPoint, Object result) {
        AuthRequest req = (AuthRequest) joinPoint.getArgs()[0];

        if (result == null) {
            log.warn("SECURITY: Failed login attempt for user={}", req.getUsername());
        } else {
            log.info("SECURITY: Successful login for user={}", req.getUsername());
        }
    }

    @Before("execution(* com.appliances.security.AuthController.register(..))")
    public void logBeforeRegister(JoinPoint joinPoint) {
        log.info("SECURITY: New user registration attempt");
    }

    @AfterReturning("execution(* com.appliances.security.AuthController.register(..))")
    public void logAfterSuccessfulRegister(JoinPoint joinPoint) {
        log.info("SECURITY: User successfully registered");
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.security.AuthController.register(..))", throwing = "exception")
    public void logAfterFailedRegister(JoinPoint joinPoint, Exception exception) {
        log.warn("SECURITY: Failed registration attempt - {}", exception.getMessage());
    }

    @AfterReturning("execution(* com.appliances.security.AuthController.logout(..))")
    public void logAfterLogout(JoinPoint joinPoint) {
        log.info("SECURITY: User logged out");
    }

    @Before("execution(* com.appliances.security.AuthController.refreshToken(..))")
    public void logBeforeRefreshToken(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();

        if (args.length == 0 || args[0] == null) {
            log.warn("SECURITY: Refresh token missing");
        } else {
            log.info("SECURITY: Refresh token attempt");
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.appliances.security.AuthService.refreshToken(..))",
            returning = "result"
    )
    public void logRefreshResult(JoinPoint joinPoint, Object result) {
        if (result == null) {
            log.warn("SECURITY: Invalid refresh token");
        } else {
            log.info("SECURITY: Token refreshed successfully");
        }
    }
}
