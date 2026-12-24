package com.project.dokc_backend.exception;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(){
        super("Resources you are looking for not found !");
    }

    public ResourceNotFoundException(String message){
        super(message);
    }

    public ResourceNotFoundException(String s, Throwable ex){
        super(s, ex);
    }
}
