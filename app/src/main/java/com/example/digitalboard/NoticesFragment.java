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

public class NoticesFragment extends Fragment {

    private RecyclerView recyclerView;
    private NoticeAdapter noticeAdapter;
    private List<DocumentSnapshot> noticeList;
    private FirebaseFirestore db;
    private ImageView imgLogout;
    private TextView txtNoNotices;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notices, container, false);

        recyclerView = view.findViewById(R.id.recyclerNotices);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));

        imgLogout = view.findViewById(R.id.imgLogout);
        txtNoNotices = view.findViewById(R.id.txtNoNotices);

        imgLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutDialog();
            }
        });

        db = FirebaseFirestore.getInstance();
        noticeList = new ArrayList<>();
        noticeAdapter = new NoticeAdapter(getActivity(), noticeList);
        recyclerView.setAdapter(noticeAdapter);

        fetchNotices();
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

    private void fetchNotices() {
        String userDepartment = SessionManager.getUserDepartment(getActivity());
        Log.d("mytag", "User Department: " + userDepartment);

        if (userDepartment == null || userDepartment.isEmpty()) {
            Toast.makeText(getActivity(), "Error fetching department", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("Notices")
                .whereIn("department", List.of("All", userDepartment))
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        noticeList.clear();

                        for (DocumentSnapshot document : task.getResult()) {
                            Log.d("mytag", "Fetched Notice: " + document.getData());
                            noticeList.add(document);
                        }

                        noticeAdapter.notifyDataSetChanged();
                        Log.d("mytag", "Total Notices Retrieved: " + noticeList.size());

                        if (noticeList.isEmpty()) {
                            txtNoNotices.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            txtNoNotices.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                    } else {
                        Log.e("mytag", "Failed to fetch notices", task.getException());
                        txtNoNotices.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    }
                });
    }
}
