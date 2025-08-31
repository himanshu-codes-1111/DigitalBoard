package com.example.digitalboard;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etAdminCode;
    private TextInputLayout nameLayout, emailLayout, passwordLayout, adminCodeLayout;
    private Spinner spinnerDepartment;
    private Button btnSignUp;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ProgressDialog progressDialog;
    private TextView redirectToLogin, redirect;

    private static final List<String> ADMIN_CODES = Arrays.asList("ADMIN123", "ADMIN789");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (SessionManager.isLoggedIn(this)) {
            String role = SessionManager.getUserRole(this);
            Intent intent = role.equals("admin") ?
                    new Intent(RegisterActivity.this, AdminDashboardActivity.class) :
                    new Intent(RegisterActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_register);

        nameLayout = findViewById(R.id.nameLayout);
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        adminCodeLayout = findViewById(R.id.adminCodeLayout);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etAdminCode = findViewById(R.id.etAdminCode);
        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        redirectToLogin = findViewById(R.id.redirectToLogin);
        redirect = findViewById(R.id.redirect);
        btnSignUp = findViewById(R.id.signUpButton);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        progressDialog = new ProgressDialog(this);

        String[] departments = {"Select Department", "Computer", "IT", "Civil"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, departments);
        adapter.setDropDownViewResource(R.layout.spinner_item);
        spinnerDepartment.setAdapter(adapter);

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registerUser();
            }
        });

        redirectToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String adminCode = etAdminCode.getText().toString().trim();
        String department = spinnerDepartment.getSelectedItem().toString();
        boolean isAdmin = ADMIN_CODES.contains(adminCode);
        String role = isAdmin ? "admin" : "user";

        boolean isValid = true;

        if (name.isEmpty()) {
            nameLayout.setError("Name is required");
            isValid = false;
        } else if (!ValidationHelper.isValidName(name)) {
            nameLayout.setError("Enter a valid name (Only letters allowed)");
            isValid = false;
        } else {
            nameLayout.setError(null);
        }

        if (email.isEmpty()) {
            emailLayout.setError("Email is required");
            isValid = false;
        } else if (!ValidationHelper.isValidEmail(email)) {
            emailLayout.setError("Enter a valid email address");
            isValid = false;
        } else {
            emailLayout.setError(null);
        }

        if (password.isEmpty()) {
            passwordLayout.setError("Password is required");
            isValid = false;
        } else if (!ValidationHelper.isValidPassword(password)) {
            passwordLayout.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            passwordLayout.setError(null);
        }

        if (!ValidationHelper.isValidDepartment(department)) {
            Toast.makeText(this, "Please select a valid department", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        progressDialog.setMessage("Registering...");
        progressDialog.show();

        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, new com.google.android.gms.tasks.OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull com.google.android.gms.tasks.Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    String userId = mAuth.getCurrentUser().getUid();
                    DocumentReference userRef = db.collection("Users").document(userId);

                    Map<String, Object> user = new HashMap<>();
                    user.put("name", name);
                    user.put("email", email);
                    user.put("department", department);
                    user.put("role", role);

                    userRef.set(user).addOnSuccessListener(aVoid -> {
                        progressDialog.dismiss();
                        SessionManager.saveUserSession(RegisterActivity.this, userId, role, department);
                        Intent intent = role.equals("admin") ?
                                new Intent(RegisterActivity.this, AdminDashboardActivity.class) :
                                new Intent(RegisterActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }).addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(RegisterActivity.this, "Error saving user data", Toast.LENGTH_SHORT).show();
                    });

                } else {
                    progressDialog.dismiss();
                    Toast.makeText(RegisterActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
