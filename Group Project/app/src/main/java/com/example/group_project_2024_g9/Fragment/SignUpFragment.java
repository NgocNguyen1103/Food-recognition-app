package com.example.group_project_2024_g9.Fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.group_project_2024_g9.Activity.LoginActivity;
import com.example.group_project_2024_g9.Helper.DatabaseHelper;
import com.example.group_project_2024_g9.R;

public class SignUpFragment extends Fragment {

    private EditText etEmail, etFullname, etUsername, etPassword, etPhoneNumber;
    private Button btnSignup;
//    private TextView tvLogin;
    private DatabaseHelper dbHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_sign_up, container, false);

        // Khởi tạo DatabaseHelper
        dbHelper = new DatabaseHelper(getActivity());

        // Ánh xạ các thành phần giao diện
        etEmail = view.findViewById(R.id.et_emailaddress);
        etFullname = view.findViewById(R.id.et_fullname);
        etUsername = view.findViewById(R.id.et_username);
        etPassword = view.findViewById(R.id.et_password);
        etPhoneNumber = view.findViewById(R.id.et_phone_number);
        btnSignup = view.findViewById(R.id.btn_signup);
//        tvLogin = view.findViewById(R.id.tv_login);

        // Xử lý sự kiện bấm nút "Sign Up"
        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Lấy thông tin người dùng nhập vào
                String email = etEmail.getText().toString().trim();
                String fullname = etFullname.getText().toString().trim();
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                String phoneNumber = etPhoneNumber.getText().toString().trim();

                // Kiểm tra các trường dữ liệu có rỗng hay không
                if (email.isEmpty() || fullname.isEmpty() || username.isEmpty() || password.isEmpty() || phoneNumber.isEmpty()) {
                    Toast.makeText(getActivity(), "Please fill out all fields.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Thêm người dùng vào database
                boolean isInserted = dbHelper.insert_user(email, username, password, phoneNumber, "USER");

                if (isInserted) {
                    Log.d("SignUpFragment", "User registered successfully.");
                    Toast.makeText(getActivity(), "Registration Successful", Toast.LENGTH_SHORT).show();

                    // Hiển thị danh sách người dùng sau khi đăng ký thành công
                    showAllUsers();

                    // Chuyển về màn hình đăng nhập sau khi đăng ký thành công
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    startActivity(intent);
                    getActivity().finish();
                } else {
                    Log.e("SignUpFragment", "Failed to register user.");
                    Toast.makeText(getActivity(), "Registration Failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }

    // Phương thức để hiển thị tất cả người dùng sau khi đăng ký
    private void showAllUsers() {
        Cursor cursor = dbHelper.get_all_users();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                @SuppressLint("Range")
                String email = cursor.getString(cursor.getColumnIndex("email"));
                @SuppressLint("Range")
                String username = cursor.getString(cursor.getColumnIndex("user_name"));
                @SuppressLint("Range")
                String phoneNumber = cursor.getString(cursor.getColumnIndex("phone_number"));

                // In ra thông tin của từng người dùng qua Logcat
                Log.d("SignUpFragment", "User: " + username + ", Email: " + email + ", Phone: " + phoneNumber);
            } while (cursor.moveToNext());

            cursor.close();
        } else {
            Log.d("SignUpFragment", "No users found in the database.");
        }
    }
}
