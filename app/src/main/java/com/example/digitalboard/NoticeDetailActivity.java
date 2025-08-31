package com.example.digitalboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoticeDetailActivity extends AppCompatActivity {

    private TextView txtTitle, txtDescription, txtDepartment, txtTimestamp;
    private ImageView imgBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice_detail);

        txtTitle = findViewById(R.id.txtNoticeTitle);
        txtDescription = findViewById(R.id.txtNoticeDescription);
        txtDepartment = findViewById(R.id.txtNoticeDepartment);
        txtTimestamp = findViewById(R.id.txtNoticeTimestamp);
        imgBack = findViewById(R.id.imgBack);

        Intent intent = getIntent();
        if (intent != null) {
            txtTitle.setText(intent.getStringExtra("title"));
            txtDescription.setText(intent.getStringExtra("description"));

            String department = intent.getStringExtra("department");
            txtDepartment.setText("For " + department + " Department");

            long timestamp = intent.getLongExtra("timestamp", 0);
            if (timestamp != 0) {
                String formattedTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date(timestamp));
                txtTimestamp.setText("Uploaded on " + formattedTime);
            } else {
                txtTimestamp.setText("Uploaded on Unknown Time");
            }
        }

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
