package com.ABL.AirBnb.Exceptions;

import lombok.*;
import org.springframework.http.HttpStatus;

import java.net.http.HttpClient;
@Getter
@Setter
@Builder
@AllArgsConstructor
public class EmptyResultSetException extends RuntimeException{
    private HttpStatus status;
    private String message;
    public EmptyResultSetException(){
        this.status = HttpStatus.NOT_FOUND;
    }
    public EmptyResultSetException(String message){
        this();
        this.message = message;
    }
}
