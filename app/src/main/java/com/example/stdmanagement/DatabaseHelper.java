package com.example.stdmanagement;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "StudentManagement.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_NAME = "students";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "reg_number TEXT NOT NULL UNIQUE, " +
                "email TEXT NOT NULL, " +
                "phone TEXT NOT NULL, " +
                "gender TEXT NOT NULL, " +
                "course TEXT NOT NULL, " +
                "year TEXT NOT NULL)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS students");
        onCreate(db);
    }

    // Insert student
    public boolean addStudent(String name, String reg,
                              String email, String phone,
                              String gender, String course,
                              String year) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("reg_number", reg);
        values.put("email", email);
        values.put("phone", phone);
        values.put("gender", gender);
        values.put("course", course);
        values.put("year", year);

        long result = db.insert(TABLE_NAME, null, values);

        return result != -1;
    }

    // Retrieve all students
    public ArrayList<Student> getAllStudents() {

        ArrayList<Student> students = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM students ORDER BY id DESC",
                null
        );

        try {
            while (cursor.moveToNext()) {

                Student student = new Student(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getString(7)
                );

                students.add(student);
            }
        } finally {
            cursor.close();
        }

        return students;
    }

    // Search students
    public ArrayList<Student> searchStudents(String keyword) {

        ArrayList<Student> students = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM students WHERE name LIKE ? " +
                        "OR reg_number LIKE ? ORDER BY id DESC",
                new String[]{"%" + keyword + "%", "%" + keyword + "%"}
        );

        try {
            while (cursor.moveToNext()) {

                students.add(new Student(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getString(7)
                ));
            }
        } finally {
            cursor.close();
        }

        return students;
    }

    // Update student
    public boolean updateStudent(int id, String name, String reg,
                                 String email, String phone,
                                 String gender, String course,
                                 String year) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("reg_number", reg);
        values.put("email", email);
        values.put("phone", phone);
        values.put("gender", gender);
        values.put("course", course);
        values.put("year", year);

        int result = db.update(
                TABLE_NAME,
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Delete student
    public boolean deleteStudent(int id) {

        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                TABLE_NAME,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Count students
    public int getStudentCount() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM students",
                null
        );

        int count = 0;

        try {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }

        return count;
    }
}
