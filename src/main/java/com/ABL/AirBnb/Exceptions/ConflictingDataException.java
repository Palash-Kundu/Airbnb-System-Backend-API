package com.ABL.AirBnb.Exceptions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;
@Data
@Builder
@AllArgsConstructor
public class ConflictingDataException extends RuntimeException{
    private HttpStatus status;
    private String message;
    public ConflictingDataException(){
        this.status = HttpStatus.CONFLICT;
    }
    public ConflictingDataException(String message){
        this();
        this.message = message;
    }

}
