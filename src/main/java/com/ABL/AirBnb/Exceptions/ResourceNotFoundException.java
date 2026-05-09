package com.ABL.AirBnb.Exceptions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import lombok.NoArgsConstructor;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class ResourceNotFoundException extends RuntimeException{
    private HttpStatus status;
    private String message;
    public ResourceNotFoundException(){
        this.status = HttpStatus.NOT_FOUND;
    }
    public ResourceNotFoundException(String message){
        this();
        this.message = message;
    }
}
