package com.example.stdmanagement;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class StudentAdapter extends ArrayAdapter<Student> {

    private final Context context;

    public StudentAdapter(Context context, List<Student> students) {
        super(context, 0, students);
        this.context = context;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        }

        Student student = getItem(position);

        if (student != null) {
            TextView avatar = convertView.findViewById(R.id.itemAvatar);
            TextView name = convertView.findViewById(R.id.itemName);
            TextView reg = convertView.findViewById(R.id.itemReg);
            TextView course = convertView.findViewById(R.id.itemCourse);

            String initial = "S";
            if (student.getName() != null && !student.getName().trim().isEmpty()) {
                initial = String.valueOf(student.getName().trim().charAt(0)).toUpperCase();
            }
            if (avatar != null) {
                avatar.setText(initial);
            }

            if (name != null) {
                name.setText(student.getName());
            }

            if (reg != null) {
                reg.setText("Reg: " + student.getRegNumber() + "  •  Year " + student.getYear());
            }

            if (course != null) {
                course.setText(student.getCourse() + " (" + student.getGender() + ")");
            }
        }

        return convertView;
    }
}
