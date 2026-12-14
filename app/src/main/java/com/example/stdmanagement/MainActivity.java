package com.example.stdmanagement;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText name, regNumber, email, phone, year, searchInput;
    Spinner genderSpinner, courseSpinner;
    Button submitButton, updateButton, cancelEditButton;
    ListView studentList;
    TextView studentCount;
    DatabaseHelper databaseHelper;
    ArrayList<Student> students = new ArrayList<>();
    StudentAdapter adapter;
    int editingStudentId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        // Connect form components
        name = findViewById(R.id.studentName);
        regNumber = findViewById(R.id.regNumber);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.phone);
        year = findViewById(R.id.year);

        searchInput = findViewById(R.id.searchInput);

        genderSpinner = findViewById(R.id.genderSpinner);
        courseSpinner = findViewById(R.id.courseSpinner);

        submitButton = findViewById(R.id.submitButton);
        updateButton = findViewById(R.id.updateButton);
        cancelEditButton = findViewById(R.id.cancelEditButton);

        studentList = findViewById(R.id.studentList);
        studentCount = findViewById(R.id.studentCount);

        setupSpinners();

        loadStudents();

        // Save student
        submitButton.setOnClickListener(v -> saveStudent());

        // Update student
        updateButton.setOnClickListener(v -> updateStudent());

        // Cancel editing
        cancelEditButton.setOnClickListener(v -> cancelEditing());

        // Search students
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchStudents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Select student to view, edit or delete
        studentList.setOnItemClickListener((parent, view, position, id) -> {
            if (position < students.size()) {
                Student student = students.get(position);
                showStudentOptions(student);
            }
        });
    }

    // Configure dropdowns
    private void setupSpinners() {
        String[] genders = { "Select Gender", "Male", "Female", "Other" };

        String[] courses = {
                "Select Course",
                "Bachelor of Information Technology",
                "Computer Science",
                "Cybersecurity",
                "Software Engineering",
                "Computer Engineering",
                "Business Information Technology"
        };

        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, genders
        );
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(genderAdapter);

        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, courses
        );
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        courseSpinner.setAdapter(courseAdapter);
    }

    // Save student to Remote Server
    private void saveStudent() {
        if (!validateForm()) return;

        String studentName = name.getText().toString().trim();
        String registration = regNumber.getText().toString().trim();
        String studentEmail = email.getText().toString().trim();
        String studentPhone = phone.getText().toString().trim();
        String studentGender = genderSpinner.getSelectedItem().toString();
        String studentCourse = courseSpinner.getSelectedItem().toString();
        String studentYear = year.getText().toString().trim();

        StudentRequest request = new StudentRequest(
                studentName, registration, studentEmail, studentPhone, studentGender, studentCourse, studentYear
        );

        ApiClient.getApiService().addStudent(request).enqueue(new Callback<StudentResponse>() {
            @Override
            public void onResponse(@NonNull Call<StudentResponse> call, @NonNull Response<StudentResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(MainActivity.this, "Student saved online successfully!", Toast.LENGTH_LONG).show();
                    clearForm();
                    loadStudents();
                } else if (response.code() == 409) {
                    Toast.makeText(MainActivity.this, "Registration number already exists online!", Toast.LENGTH_LONG).show();
                } else {
                    saveToLocalDb(studentName, registration, studentEmail, studentPhone, studentGender, studentCourse, studentYear);
                }
            }

            @Override
            public void onFailure(@NonNull Call<StudentResponse> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, "Remote error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                saveToLocalDb(studentName, registration, studentEmail, studentPhone, studentGender, studentCourse, studentYear);
            }
        });
    }

    private void saveToLocalDb(String name, String reg, String email, String phone, String gender, String course, String year) {
        boolean result = databaseHelper.addStudent(name, reg, email, phone, gender, course, year);
        if (result) {
            Toast.makeText(this, "Student saved locally (Offline mode)", Toast.LENGTH_LONG).show();
            clearForm();
            loadStudentsLocal();
        } else {
            Toast.makeText(this, "Registration number already exists!", Toast.LENGTH_LONG).show();
        }
    }

    // Validate fields
    private boolean validateForm() {
        String studentName = name.getText().toString().trim();
        String registration = regNumber.getText().toString().trim();
        String studentEmail = email.getText().toString().trim();
        String studentPhone = phone.getText().toString().trim();
        String studentYear = year.getText().toString().trim();

        if (studentName.isEmpty()) {
            name.setError("Enter full name");
            name.requestFocus();
            return false;
        }

        if (registration.isEmpty()) {
            regNumber.setError("Enter registration number");
            regNumber.requestFocus();
            return false;
        }

        if (studentEmail.isEmpty()) {
            email.setError("Enter email");
            email.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(studentEmail).matches()) {
            email.setError("Enter a valid email");
            email.requestFocus();
            return false;
        }

        if (studentPhone.isEmpty()) {
            phone.setError("Enter phone number");
            phone.requestFocus();
            return false;
        }

        if (genderSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Select gender", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (courseSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Select course", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (studentYear.isEmpty()) {
            year.setError("Enter year of study");
            year.requestFocus();
            return false;
        }

        try {
            int studyYear = Integer.parseInt(studentYear);
            if (studyYear < 1 || studyYear > 8) {
                year.setError("Enter a valid study year (1-8)");
                year.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            year.setError("Enter a valid study year");
            year.requestFocus();
            return false;
        }

        return true;
    }

    // Display all students from Remote API
    private void loadStudents() {
        ApiClient.getApiService().getAllStudents().enqueue(new Callback<List<Student>>() {
            @Override
            public void onResponse(@NonNull Call<List<Student>> call, @NonNull Response<List<Student>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    students = new ArrayList<>(response.body());
                    adapter = new StudentAdapter(MainActivity.this, students);
                    studentList.setAdapter(adapter);
                    studentCount.setText("Total Students (Online): " + students.size());
                } else {
                    loadStudentsLocal();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Student>> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, "Remote connection failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                loadStudentsLocal();
            }
        });
    }

    private void loadStudentsLocal() {
        students = databaseHelper.getAllStudents();
        adapter = new StudentAdapter(this, students);
        studentList.setAdapter(adapter);
        studentCount.setText("Total Students (Offline): " + students.size());
    }

    // Search students via Remote API
    private void searchStudents(String keyword) {
        if (keyword.trim().isEmpty()) {
            loadStudents();
            return;
        }

        ApiClient.getApiService().searchStudents(keyword.trim()).enqueue(new Callback<List<Student>>() {
            @Override
            public void onResponse(@NonNull Call<List<Student>> call, @NonNull Response<List<Student>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    students = new ArrayList<>(response.body());
                    adapter = new StudentAdapter(MainActivity.this, students);
                    studentList.setAdapter(adapter);
                } else {
                    students = databaseHelper.searchStudents(keyword);
                    adapter = new StudentAdapter(MainActivity.this, students);
                    studentList.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Student>> call, @NonNull Throwable t) {
                students = databaseHelper.searchStudents(keyword);
                adapter = new StudentAdapter(MainActivity.this, students);
                studentList.setAdapter(adapter);
            }
        });
    }

    // Display student options
    private void showStudentOptions(Student student) {
        String details =
                "Name: " + student.getName() + "\n\n" +
                "Registration: " + student.getRegNumber() + "\n\n" +
                "Email: " + student.getEmail() + "\n\n" +
                "Phone: " + student.getPhone() + "\n\n" +
                "Gender: " + student.getGender() + "\n\n" +
                "Course: " + student.getCourse() + "\n\n" +
                "Year: " + student.getYear();

        new AlertDialog.Builder(this)
                .setTitle("Student Details")
                .setMessage(details)
                .setPositiveButton("EDIT", (dialog, which) -> editStudent(student))
                .setNegativeButton("DELETE", (dialog, which) -> confirmDelete(student))
                .setNeutralButton("CLOSE", null)
                .show();
    }

    // Load selected student into form
    private void editStudent(Student student) {
        editingStudentId = student.getId();

        name.setText(student.getName());
        regNumber.setText(student.getRegNumber());
        email.setText(student.getEmail());
        phone.setText(student.getPhone());
        year.setText(student.getYear());

        setSpinnerValue(genderSpinner, student.getGender());
        setSpinnerValue(courseSpinner, student.getCourse());

        submitButton.setVisibility(View.GONE);
        updateButton.setVisibility(View.VISIBLE);
        cancelEditButton.setVisibility(View.VISIBLE);

        Toast.makeText(this, "Editing " + student.getName(), Toast.LENGTH_SHORT).show();
    }

    // Select spinner value
    private void setSpinnerValue(Spinner spinner, String value) {
        @SuppressWarnings("unchecked")
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinner.getAdapter();
        int position = adapter.getPosition(value);
        if (position >= 0) {
            spinner.setSelection(position);
        }
    }

    // Update student on Remote API
    private void updateStudent() {
        if (!validateForm()) return;

        String studentName = name.getText().toString().trim();
        String registration = regNumber.getText().toString().trim();
        String studentEmail = email.getText().toString().trim();
        String studentPhone = phone.getText().toString().trim();
        String studentGender = genderSpinner.getSelectedItem().toString();
        String studentCourse = courseSpinner.getSelectedItem().toString();
        String studentYear = year.getText().toString().trim();

        StudentRequest request = new StudentRequest(
                studentName, registration, studentEmail, studentPhone, studentGender, studentCourse, studentYear
        );

        ApiClient.getApiService().updateStudent(editingStudentId, request).enqueue(new Callback<StudentResponse>() {
            @Override
            public void onResponse(@NonNull Call<StudentResponse> call, @NonNull Response<StudentResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(MainActivity.this, "Student updated online!", Toast.LENGTH_SHORT).show();
                    cancelEditing();
                    loadStudents();
                    searchInput.setText("");
                } else {
                    boolean result = databaseHelper.updateStudent(
                            editingStudentId, studentName, registration, studentEmail, studentPhone, studentGender, studentCourse, studentYear
                    );
                    if (result) {
                        Toast.makeText(MainActivity.this, "Student updated locally!", Toast.LENGTH_SHORT).show();
                        cancelEditing();
                        loadStudentsLocal();
                        searchInput.setText("");
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<StudentResponse> call, @NonNull Throwable t) {
                boolean result = databaseHelper.updateStudent(
                        editingStudentId, studentName, registration, studentEmail, studentPhone, studentGender, studentCourse, studentYear
                );
                if (result) {
                    Toast.makeText(MainActivity.this, "Student updated locally (Offline)", Toast.LENGTH_SHORT).show();
                    cancelEditing();
                    loadStudentsLocal();
                    searchInput.setText("");
                }
            }
        });
    }

    // Cancel edit mode
    private void cancelEditing() {
        editingStudentId = -1;
        clearForm();
        submitButton.setVisibility(View.VISIBLE);
        updateButton.setVisibility(View.GONE);
        cancelEditButton.setVisibility(View.GONE);
    }

    // Confirm deletion on Remote API
    private void confirmDelete(Student student) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + student.getName() + "?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    ApiClient.getApiService().deleteStudent(student.getId()).enqueue(new Callback<StudentResponse>() {
                        @Override
                        public void onResponse(@NonNull Call<StudentResponse> call, @NonNull Response<StudentResponse> response) {
                            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                                Toast.makeText(MainActivity.this, "Student deleted online!", Toast.LENGTH_SHORT).show();
                                loadStudents();
                                searchInput.setText("");
                            } else {
                                deleteLocal(student);
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<StudentResponse> call, @NonNull Throwable t) {
                            deleteLocal(student);
                        }
                    });
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void deleteLocal(Student student) {
        boolean deleted = databaseHelper.deleteStudent(student.getId());
        if (deleted) {
            Toast.makeText(this, "Student deleted locally!", Toast.LENGTH_SHORT).show();
            loadStudentsLocal();
            searchInput.setText("");
        }
    }

    // Clear registration form
    private void clearForm() {
        name.setText("");
        regNumber.setText("");
        email.setText("");
        phone.setText("");
        year.setText("");
        genderSpinner.setSelection(0);
        courseSpinner.setSelection(0);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
