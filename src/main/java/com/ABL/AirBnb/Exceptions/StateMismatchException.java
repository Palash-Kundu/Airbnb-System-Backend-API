package com.ABL.AirBnb.Exceptions;

import com.ABL.AirBnb.Utility.ApiError;
import lombok.*;
import org.springframework.http.HttpStatus;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class StateMismatchException extends RuntimeException{
    private HttpStatus status;
    private String message;
    public StateMismatchException(){
        this.status = HttpStatus.PRECONDITION_FAILED;
    }
    public StateMismatchException(String message){
        this();
        this.message = message;
    }

}
