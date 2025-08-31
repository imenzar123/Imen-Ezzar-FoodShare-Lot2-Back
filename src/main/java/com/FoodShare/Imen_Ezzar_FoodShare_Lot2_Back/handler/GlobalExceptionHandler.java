package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.handler;



import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.Exception.OperationNotPermitedException;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashSet;
import java.util.Set;

import static com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.handler.BusinessErrorCode.*;
import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
@Hidden
public class GlobalExceptionHandler {
   @ExceptionHandler(LockedException.class)
    public ResponseEntity<ExceptionResponse>handleException(LockedException exp){
      return ResponseEntity
              .status(UNAUTHORIZED)
              .body(
                      ExceptionResponse
                              .builder()
                              .BusinessErrorCode(ACCOUNT_LOCKED.getCode())
                              .BusinessErrorDescription(ACCOUNT_LOCKED.getDescription())
                              .error(exp.getMessage())
                              .build()

              );


    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ExceptionResponse>handleException(DisabledException exp){
        return ResponseEntity
                .status(UNAUTHORIZED)
                .body(
                        ExceptionResponse
                                .builder()
                                .BusinessErrorCode(ACCOUNT_DISABLED.getCode())
                                .BusinessErrorDescription(ACCOUNT_DISABLED.getDescription())
                                .error(exp.getMessage())
                                .build()

                );


    }
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ExceptionResponse>handleException(BadCredentialsException exp){
        return ResponseEntity
                .status(UNAUTHORIZED)
                .body(
                        ExceptionResponse
                                .builder()
                                .BusinessErrorCode(BAD_CREDENTIALS.getCode())
                                .BusinessErrorDescription(BAD_CREDENTIALS.getDescription())
                                .error(BAD_CREDENTIALS.getDescription())
                                .build()

                );


    }
    @ExceptionHandler(MessagingException.class)
    public ResponseEntity<ExceptionResponse>handleException(MessagingException exp){
        return ResponseEntity
                .status(INTERNAL_SERVER_ERROR)
                .body(
                        ExceptionResponse
                                .builder()
                                .error(exp.getMessage())
                                .build()

                );


    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse>handleException(MethodArgumentNotValidException exp){
       Set<String> errors = new HashSet<>();
       exp.getBindingResult().getAllErrors().forEach(error -> {
           var errorMessage = error.getDefaultMessage();
           errors.add(errorMessage);
       });
        return ResponseEntity
                .status(BAD_REQUEST)
                .body(
                        ExceptionResponse
                                .builder()
                                .validationErrors(errors)
                                .build()

                );


    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse>handleException(Exception exp){
       // log the exception for reading from the console
        exp.printStackTrace();
        return ResponseEntity
                .status(INTERNAL_SERVER_ERROR)
                .body(
                        ExceptionResponse
                                .builder()
                                .BusinessErrorDescription("Internal Server Error,contact admin")
                                .build()

                );


    }

    @ExceptionHandler(OperationNotPermitedException.class)
    public ResponseEntity<ExceptionResponse>handleException(OperationNotPermitedException exp){
        return ResponseEntity
                .status(BAD_REQUEST)
                .body(
                        ExceptionResponse
                                .builder()
                                .error(exp.getMessage())
                                .build()

                );


    }
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ExceptionResponse>handleException(EntityNotFoundException exp){
        return ResponseEntity
                .status(BAD_REQUEST)
                .body(
                        ExceptionResponse
                                .builder()
                                .error(exp.getMessage())
                                .build()

                );


    }
}
