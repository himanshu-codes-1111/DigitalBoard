package com.example.digitalboard;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class UploadNoticeActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private Spinner spinnerDepartment;
    private Button btnSubmit;
    private FirebaseFirestore db;
    private ImageView imgBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_notice);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        btnSubmit = findViewById(R.id.btnUpload);
        imgBack = findViewById(R.id.imgBack);

        db = FirebaseFirestore.getInstance();

        String[] departments = {"Select Department", "Computer", "IT", "Civil", "All"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, departments);
        adapter.setDropDownViewResource(R.layout.spinner_item);
        spinnerDepartment.setAdapter(adapter);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                uploadNotice();
            }
        });

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UploadNoticeActivity.this, AdminDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void uploadNotice() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String department = spinnerDepartment.getSelectedItem().toString();

        if (title.isEmpty() || description.isEmpty() || department.equals("Select Department")) {
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> notice = new HashMap<>();
        notice.put("title", title);
        notice.put("description", description);
        notice.put("department", department);
        notice.put("timestamp", System.currentTimeMillis());

        db.collection("Notices").add(notice)
                .addOnSuccessListener(documentReference -> {
                    showSuccessDialog();
                })
                .addOnFailureListener(e -> Toast.makeText(UploadNoticeActivity.this, "Upload Failed", Toast.LENGTH_SHORT).show());
    }

    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Success");
        builder.setMessage("Notice has been uploaded successfully.");
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                finish();
            }
        });
        builder.setCancelable(false);
        builder.create().show();
    }
}
