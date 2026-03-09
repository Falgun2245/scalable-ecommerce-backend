package com.ecommerce.project.exception;

import java.util.HashMap;
import java.util.Map;

import com.ecommerce.project.customException.APIException;
import com.ecommerce.project.customException.ResourceNotFoundException;
import com.ecommerce.project.DTO.APIResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class MyGlobalExceptionHandler {

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, String>> handleValidation(
                MethodArgumentNotValidException ex) {

            Map<String, String> errors = new HashMap<>();

            ex.getBindingResult().getFieldErrors()
                    .forEach(error ->
                            errors.put(error.getField(),
                                    error.getDefaultMessage()));
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(errors);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<APIResponse> handleMyResourceNotFoundException(ResourceNotFoundException r1){

            String message = r1.getMessage();
            APIResponse apiResponse = new APIResponse(message,false);
            return new ResponseEntity<APIResponse>(apiResponse,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(APIException.class)
    public ResponseEntity<APIResponse> handleMyAPIException(APIException e){

            String message = e.getMessage();
            APIResponse apiResponse = new APIResponse(message,false);
            return new ResponseEntity<APIResponse>(apiResponse,HttpStatus.BAD_REQUEST);
    }
}