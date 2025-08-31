package com.example.digitalboard;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import androidx.annotation.NonNull;
import com.example.digitalboard.AdminDashboardActivity;
import com.example.digitalboard.LoginActivity;
import com.example.digitalboard.MainActivity;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthHelper {
    private final FirebaseAuth mAuth;
    private final FirebaseFirestore db;
    private final Context context;
    private ProgressDialog progressDialog;

    public AuthHelper(Context context) {
        this.context = context;
        this.mAuth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
        this.progressDialog = new ProgressDialog(context);
    }

    public void registerUser(String name, String email, String password, String department, String role) {
        if (progressDialog != null) {
            progressDialog.setMessage("Registering...");
            progressDialog.show();
        }

        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener((Activity) context, new com.google.android.gms.tasks.OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull com.google.android.gms.tasks.Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    String userId = mAuth.getCurrentUser().getUid();
                    saveUserData(userId, name, email, department, role);
                } else {
                    if (progressDialog != null) progressDialog.dismiss();
                    Toast.makeText(context, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void saveUserData(String userId, String name, String email, String department, String role) {
        db.collection("Users").document(userId)
                .set(new User(name, email, department, role))
                .addOnSuccessListener(aVoid -> {
                    if (progressDialog != null) progressDialog.dismiss();
                    SessionManager.saveUserSession(context, userId, role, department);
                    navigateToDashboard(role);
                })
                .addOnFailureListener(e -> {
                    if (progressDialog != null) progressDialog.dismiss();
                    Toast.makeText(context, "Error saving user data", Toast.LENGTH_SHORT).show();
                });
    }

    public void loginUser(String email, String password) {
        if (progressDialog != null) {
            progressDialog.setMessage("Logging in...");
            progressDialog.show();
        }

        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener((Activity) context, new com.google.android.gms.tasks.OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull com.google.android.gms.tasks.Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    String userId = mAuth.getCurrentUser().getUid();
                    fetchUserDetails(userId);
                } else {
                    if (progressDialog != null) progressDialog.dismiss();
                    Toast.makeText(context, "Incorrect email or password", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void fetchUserDetails(String userId) {
        db.collection("Users").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot document = task.getResult();
                String role = document.getString("role");
                String department = document.getString("department");

                SessionManager.saveUserSession(context, userId, role, department);
                if (progressDialog != null) progressDialog.dismiss();
                navigateToDashboard(role);
            } else {
                if (progressDialog != null) progressDialog.dismiss();
                Toast.makeText(context, "Account not found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void logoutUser() {
        mAuth.signOut();
        SessionManager.logout(context);
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if ("admin".equals(role)) {
            intent = new Intent(context, AdminDashboardActivity.class);
        } else {
            intent = new Intent(context, MainActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}
