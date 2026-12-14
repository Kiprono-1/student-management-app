package com.example.stdmanagement;

public class StudentResponse {
    private boolean success;
    private String message;
    private Student student;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Student getStudent() { return student; }
}
