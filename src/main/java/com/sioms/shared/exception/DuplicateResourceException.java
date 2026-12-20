package com.sioms.shared.exception;

public class DuplicateResourceException extends  RuntimeException{

    public DuplicateResourceException (String message){
        super(message);
    }
}
