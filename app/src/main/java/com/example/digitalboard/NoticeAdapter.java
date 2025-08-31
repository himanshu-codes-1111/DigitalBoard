package com.example.digitalboard;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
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

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {

    private Context context;
    private List<DocumentSnapshot> noticeList;

    public NoticeAdapter(Context context, List<DocumentSnapshot> noticeList) {
        this.context = context;
        this.noticeList = noticeList;
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        DocumentSnapshot document = noticeList.get(position);
        String title = document.getString("title");
        String description = document.getString("description");
        String department = document.getString("department");
        Long timestamp = document.getLong("timestamp");

        Log.d("mytag", "Binding Notice: " + title);
        holder.txtTitle.setText(title);
        holder.txtDepartment.setText(department);

        String[] lines = description.split("\n");
        if (lines.length > 2) {
            String shortDescription = lines[0] + "\n" + lines[1] + "...";
            holder.txtDescription.setText(shortDescription);
        } else {
            holder.txtDescription.setText(description);
        }

        if (timestamp != null) {
            String formattedTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date(timestamp));
            holder.txtTimestamp.setText(formattedTime);
        } else {
            holder.txtTimestamp.setText("Unknown Time");
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, NoticeDetailActivity.class);
                intent.putExtra("title", title);
                intent.putExtra("description", description);
                intent.putExtra("department", department);
                intent.putExtra("timestamp", timestamp);

                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return noticeList.size();
    }

    public static class NoticeViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDescription, txtDepartment, txtTimestamp;

        public NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            Log.d("mytag","Hello");
            txtTitle = itemView.findViewById(R.id.txtNoticeTitle);
            txtDescription = itemView.findViewById(R.id.txtNoticeDescription);
            txtDepartment = itemView.findViewById(R.id.txtNoticeDepartment);
            txtTimestamp = itemView.findViewById(R.id.txtNoticeTimestamp);
        }
    }
}
