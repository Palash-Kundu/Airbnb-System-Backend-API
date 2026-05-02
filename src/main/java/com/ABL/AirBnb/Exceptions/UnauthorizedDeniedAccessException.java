package com.ABL.AirBnb.Exceptions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@AllArgsConstructor
@Builder
public class UnauthorizedDeniedAccessException extends  RuntimeException{
    private HttpStatus status;
    private String message;
    public UnauthorizedDeniedAccessException(){
        this.status = HttpStatus.UNAUTHORIZED;
    }
    public UnauthorizedDeniedAccessException(String message){
        this();
        this.message = message;
    }

}
