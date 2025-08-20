package com.example.demoTodo_List.exceptions;

public class TaskNotFoundException extends RuntimeException {


    public TaskNotFoundException(String message) {
        super(message);
    }
}
