package com.ABL.AirBnb.Exceptions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.net.http.HttpClient;
@Data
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
