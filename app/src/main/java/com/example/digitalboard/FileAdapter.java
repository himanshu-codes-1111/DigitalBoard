package com.example.digitalboard;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import com.google.firebase.firestore.DocumentSnapshot;

public class FileAdapter extends RecyclerView.Adapter<FileAdapter.FileViewHolder> {

    private Context context;
    private List<DocumentSnapshot> fileList;

    public FileAdapter(Context context, List<DocumentSnapshot> fileList) {
        this.context = context;
        this.fileList = fileList;
    }

    @NonNull
    @Override
    public FileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_file, parent, false);
        return new FileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FileViewHolder holder, int position) {
        DocumentSnapshot document = fileList.get(position);
        String title = document.getString("title");
        String description = document.getString("description");
        String department = document.getString("department");
        String fileUrl = document.getString("fileUrl");
        Long timestamp = document.getLong("timestamp");

        holder.txtTitle.setText(title);
        holder.txtDescription.setText(description);
        holder.txtDepartment.setText(department);

        if (timestamp != null) {
            String formattedTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date(timestamp));
            holder.txtTimestamp.setText(formattedTime);
        } else {
            holder.txtTimestamp.setText("Unknown Time");
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(fileUrl));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return fileList.size();
    }

    public static class FileViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDescription, txtDepartment, txtTimestamp;

        public FileViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtFileTitle);
            txtDescription = itemView.findViewById(R.id.txtFileDescription);
            txtDepartment = itemView.findViewById(R.id.txtFileDepartment);
            txtTimestamp = itemView.findViewById(R.id.txtFileTimestamp);
        }
    }
}
