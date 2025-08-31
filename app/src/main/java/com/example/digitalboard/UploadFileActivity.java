package com.example.digitalboard;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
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
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import java.util.HashMap;
import java.util.Map;

public class UploadFileActivity extends AppCompatActivity {

    private static final int PICK_FILE_REQUEST = 1;
    private EditText etTitle, etDescription;
    private Spinner spinnerDepartment;
    private Button btnSelectFile, btnUpload;
    private Uri fileUri;
    private FirebaseFirestore db;
    private StorageReference storageReference;
    private ImageView imgBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_file);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        btnSelectFile = findViewById(R.id.btnSelectFile);
        btnUpload = findViewById(R.id.btnUpload);
        imgBack = findViewById(R.id.imgBack);

        db = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference("Files");

        String[] departments = {"Select Department", "Computer", "IT", "Civil"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, departments);
        adapter.setDropDownViewResource(R.layout.spinner_item);
        spinnerDepartment.setAdapter(adapter);

        btnSelectFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFilePicker();
            }
        });

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UploadFileActivity.this, AdminDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });

        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                uploadFile();
            }
        });
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            fileUri = data.getData();
            Toast.makeText(this, "File Selected", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadFile() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String department = spinnerDepartment.getSelectedItem().toString();

        if (title.isEmpty() || description.isEmpty() || department.equals("Select Department") || fileUri == null) {
            Toast.makeText(this, "All fields and file selection are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        StorageReference fileRef = storageReference.child(System.currentTimeMillis() + "_" + title);
        fileRef.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    Map<String, Object> fileData = new HashMap<>();
                    fileData.put("title", title);
                    fileData.put("description", description);
                    fileData.put("department", department);
                    fileData.put("fileUrl", uri.toString());
                    fileData.put("timestamp", System.currentTimeMillis());

                    db.collection("Files").add(fileData)
                            .addOnSuccessListener(documentReference -> {
                                Toast.makeText(UploadFileActivity.this, "File Uploaded", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> Toast.makeText(UploadFileActivity.this, "Upload Failed", Toast.LENGTH_SHORT).show());
                }));
    }
}
