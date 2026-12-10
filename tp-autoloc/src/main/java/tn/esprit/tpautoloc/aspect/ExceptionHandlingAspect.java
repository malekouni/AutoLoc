package tn.esprit.tpautoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Aspect de gestion des exceptions.
 * Intercepte les exceptions des méthodes de service
 * et affiche le nom de la méthode ainsi que le détail de l'exception.
 */
@Aspect
@Component
@Slf4j
public class ExceptionHandlingAspect {

    @AfterThrowing(
            pointcut = "execution(* tn.esprit.tpautoloc.service..*(..))",
            throwing = "exception"
    )
    public void gererException(JoinPoint joinPoint, Throwable exception) {
        log.error("Exception dans la méthode {} : {}",
                joinPoint.getSignature().getName(),
                exception.getMessage(), exception);
    }
}
