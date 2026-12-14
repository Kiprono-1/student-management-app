package com.example.stdmanagement;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("api/students")
    Call<List<Student>> getAllStudents();

    @GET("api/students/search")
    Call<List<Student>> searchStudents(@Query("keyword") String keyword);

    @POST("api/students")
    Call<StudentResponse> addStudent(@Body StudentRequest student);

    @PUT("api/students/{id}")
    Call<StudentResponse> updateStudent(@Path("id") int id, @Body StudentRequest student);

    @DELETE("api/students/{id}")
    Call<StudentResponse> deleteStudent(@Path("id") int id);
}
