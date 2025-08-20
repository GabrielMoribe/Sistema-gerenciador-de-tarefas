package com.example.demoTodo_List.exceptions;

public class InvalidTaskException extends RuntimeException {

    public InvalidTaskException(String message){
        super(message);
    }
}
