package tn.esprit.tpautoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Aspect de mesure de performance.
 * Mesure le temps d'exécution de chaque méthode de service
 * et affiche une alerte si le temps dépasse 1000 ms.
 */
@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("execution(* tn.esprit.tpautoloc.service..*(..))")
    public Object mesurerPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long duree = System.currentTimeMillis() - debut;
            String methode = joinPoint.getSignature().getName();
            log.info("Temps d'exécution de {} : {} ms", methode, duree);
            if (duree > 1000) {
                log.warn("ALERTE PERFORMANCE : {} a dépassé 1000 ms", methode);
            }
        }
    }
}
