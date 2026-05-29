package com.hnk24cntt3dangkhanhan_004.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class MovieLoggingAspect {
    @Pointcut("""
            execution(* com.hnk24cntt3dangkhanhan_004.service.MovieService.createMovie(..))
            || execution(* com.hnk24cntt3dangkhanhan_004.service.MovieService.updateMovie(..))
            || execution(* com.hnk24cntt3dangkhanhan_004.service.MovieService.patchMovie(..))
            """)
    public void movieMutationMethods() {
    }
    @Before("movieMutationMethods()")
    public void logMovieMutationMethod(JoinPoint joinPoint) {
        log.info("Movie method called: {}", joinPoint.getSignature().getName());
    }
}
