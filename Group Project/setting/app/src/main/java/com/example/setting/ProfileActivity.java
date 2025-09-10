package com.example.setting;  // Đảm bảo thay đúng tên package của bạn

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.LinearLayout;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);  // Liên kết với layout của màn hình profile

        // Tìm nút Personal Info (LinearLayout theo như trong XML)
        LinearLayout personalInfoButton = findViewById(R.id.personalInfoButton);

        // Thiết lập sự kiện khi người dùng nhấn vào nút Personal Info
        personalInfoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Tạo Intent để chuyển từ ProfileActivity sang PersonalInfoActivity
                Intent intent = new Intent(ProfileActivity.this, PersonalInfoActivity.class);
                startActivity(intent);  // Bắt đầu Activity mới
            }
        });
    }
}
