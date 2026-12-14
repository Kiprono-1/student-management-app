package com.example.stdmanagement;

public class Student {

    private int id;
    private String name;
    private String regNumber;
    private String email;
    private String phone;
    private String gender;
    private String course;
    private String year;

    public Student(int id, String name, String regNumber,
                   String email, String phone, String gender,
                   String course, String year) {
        this.id = id;
        this.name = name;
        this.regNumber = regNumber;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.course = course;
        this.year = year;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRegNumber() {
        return regNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getGender() {
        return gender;
    }

    public String getCourse() {
        return course;
    }

    public String getYear() {
        return year;
    }
}
