package com.example.setting;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.LinearLayout;

public class PersonalInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_infor); // Liên kết với layout của màn hình personal info

        // Tìm nút Edit (LinearLayout theo như trong XML)
        LinearLayout editButton = findViewById(R.id.editButton);

        // Thiết lập sự kiện khi người dùng nhấn vào nút Edit
        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Tạo Intent để chuyển từ PersonalInfoActivity sang EditProfileActivity
                Intent intent = new Intent(PersonalInfoActivity.this, EditProfileActivity.class);
                startActivity(intent); // Bắt đầu Activity mới
            }
        });
    }
}

