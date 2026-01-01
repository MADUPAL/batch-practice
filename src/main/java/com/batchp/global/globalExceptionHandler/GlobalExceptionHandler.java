package com.batchp.global.globalExceptionHandler;

import com.batchp.domain.item.item.exception.NotEnoughStockException;
import com.batchp.global.globalException.DuplicateResourceException;
import com.batchp.global.globalException.ResourceNotFoundException;
import com.batchp.global.resultData.ResultData;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

/*@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    //NoSuchElementException터지면 내가 핸들링 한다는 뜻
    @ExceptionHandler(NoSuchElementException.class)//exception handling 하면 200(ok)라고 생각함
    @ResponseStatus(HttpStatus.NOT_FOUND)//이걸 붙이면 404가 터짐
    public ResultData<Void> handle() {
        return new ResultData<>(
                "404-1",
                "해당 데이터가 존재하지 않습니다."
        );
    }
}*/

//@ResponseStatus를 붙이는 방법이 있고 ResponseEntity로 감싸서 반환하는 방법이 있다.
//ResponseEntity를 쓰면 RestControllerAdvice가 아니라 ControllerAdvice를 쓴다.
//ResponseEntity를 쓰면 좀 더 유연하게 쓸 수 있으므로 추천
//ResponseEntity: 응답 객체 -> header와 body로 구성 -> 응답 상태코드도 조절 가능
//header: 제목, 글쓴이
//body: 본문

@ControllerAdvice //전체 컨트롤러에 적용되는 설정
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ResultData<Void>> handle(NoSuchElementException ex) {
        return new ResponseEntity<>(
          new ResultData<>(
                  "404-1",
                  "해당 데이터가 존재하지 않습니다."),
                NOT_FOUND
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResultData<Void>> handle(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .filter(error -> error instanceof FieldError)
                .map(error -> (FieldError) error)
                .map(error -> error.getField() + "-" + error.getCode() + "-" + error.getDefaultMessage())
                .sorted(Comparator.comparing(String::toString))
                .collect(Collectors.joining("\n"));

        return new ResponseEntity<>(
                new ResultData<>(
                        "400-1",
                        message
                ),
                BAD_REQUEST
        );
    }
    //잘못된json이 입력되었을 때
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResultData<Void>> handle(HttpMessageNotReadableException ex) {
        return new ResponseEntity<>(
                new ResultData<>(
                        "400-1",
                        "요청 본문이 올바르지 않습니다."
                ),
                BAD_REQUEST
        );
    }

    // @PathVariable에서 @Positive 검증 실패 시
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ResultData<Void>> handleConstraint(ConstraintViolationException e) {
        return ResponseEntity.status(BAD_REQUEST)
                .body(new ResultData<>("400-1", e.getMessage()));
    }

    //findById처럼, 찾았는데 없을 때
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ResultData<Void>> handle(ResourceNotFoundException e) {
        return new ResponseEntity<>(
                new ResultData<>(
                        "404-1",
                        e.getMessage()
                ),
                NOT_FOUND
        );
    }

    //column unique 제약 조건 위반했을 때
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ResultData<Void>> handle(DuplicateResourceException e) {
        return new ResponseEntity<>(
                new ResultData<>(
                        "409-1",
                        e.getMessage()
                ),
                CONFLICT
        );
    }
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ResultData<Void>> handle(IllegalStateException e) {
        return new ResponseEntity<>(
                new ResultData<>(
                        "400-1",
                        e.getMessage()
                ),
                BAD_REQUEST
        );
    }

    @ExceptionHandler(NotEnoughStockException.class)
    public ResponseEntity<ResultData<Void>> handle(NotEnoughStockException e) {
        return new ResponseEntity<>(
                new ResultData<>(
                        "400-1",
                        e.getMessage()
                ),
                BAD_REQUEST
        );
    }
}