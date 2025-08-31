package com.example.digitalboard;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class FilesFragment extends Fragment {

    private RecyclerView recyclerView;
    private FileAdapter fileAdapter;
    private List<DocumentSnapshot> fileList;
    private FirebaseFirestore db;
    private ImageView imgLogout;
    private TextView txtNoFiles;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_files, container, false);

        recyclerView = view.findViewById(R.id.recyclerFiles);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));

        imgLogout = view.findViewById(R.id.imgLogout);
        txtNoFiles = view.findViewById(R.id.txtNoFiles);

        imgLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutDialog();
            }
        });

        db = FirebaseFirestore.getInstance();
        fileList = new ArrayList<>();
        fileAdapter = new FileAdapter(getActivity(), fileList);
        recyclerView.setAdapter(fileAdapter);

        fetchFiles();
        return view;
    }

    private void showLogoutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Logout");
        builder.setMessage("Are you sure you want to logout?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                AuthHelper authHelper = new AuthHelper(getActivity());
                authHelper.logoutUser();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.create().show();
    }

    private void fetchFiles() {
        String userDepartment = SessionManager.getUserDepartment(getActivity());

        db.collection("Files")
                .whereIn("department", List.of("All", userDepartment))
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        fileList.clear();

                        for (DocumentSnapshot document : task.getResult()) {
                            Log.d("mytag", "Fetched File: " + document.getData());
                            fileList.add(document);
                        }

                        fileAdapter.notifyDataSetChanged();
                        Log.d("mytag", "Total Files Retrieved: " + fileList.size());

                        if (fileList.isEmpty()) {
                            txtNoFiles.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            txtNoFiles.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                    } else {
                        Log.e("mytag", "Failed to fetch files", task.getException());
                        txtNoFiles.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    }
                });
    }
}
