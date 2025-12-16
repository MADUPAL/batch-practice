package com.batchp.global.aspect;

import com.batchp.global.resultData.ResultData;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ResponseAspect {

    private final HttpServletResponse response;

    public ResponseAspect(HttpServletResponse response) {
        this.response = response;
    }

    /**
     * Around에 쓰여진 어노테이션에 해당하는 메서드에 AOP적용
     * 원래 함수는 실행하고 결과가 ResultData라면 statusCode를 ResultCode.split(~~)[0]으로 대체
     */
    @Around("""
                execution(public com.batchp.global.resultData.ResultData *(..)) &&
                (
                    within(@org.springframework.stereotype.Controller *) ||
                    within(@org.springframework.web.bind.annotation.RestController *)
                ) &&
                (
                    @annotation(org.springframework.web.bind.annotation.GetMapping) ||
                    @annotation(org.springframework.web.bind.annotation.PostMapping) ||
                    @annotation(org.springframework.web.bind.annotation.PutMapping) ||
                    @annotation(org.springframework.web.bind.annotation.DeleteMapping) ||
                    @annotation(org.springframework.web.bind.annotation.RequestMapping)
                )
            """)
    public Object handleResponse(ProceedingJoinPoint joinPoint) throws Throwable {
        Object proceed = joinPoint.proceed();

        ResultData<?> resultData = (ResultData<?>) proceed;
        response.setStatus(resultData.statusCode());

        return proceed;
    }
}
