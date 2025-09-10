package com.example.group_project_2024_g9.Fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.group_project_2024_g9.Activity.HomeActivity;
import com.example.group_project_2024_g9.Helper.DatabaseHelper;
import com.example.group_project_2024_g9.R;

public class
LoginFragment extends Fragment {

    private EditText etUsername, etPassword;
    private Button btnLogin;
//    private TextView tvSignUp; // Khai báo TextView cho "Sign Up"
    private DatabaseHelper dbHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        // Khởi tạo DatabaseHelper
        dbHelper = new DatabaseHelper(getActivity());

        // Ánh xạ các thành phần giao diện
        etUsername = view.findViewById(R.id.et_username);
        etPassword = view.findViewById(R.id.et_password);
        btnLogin = view.findViewById(R.id.btn_login);
//        tvSignUp = view.findViewById(R.id.tv_sign_up); // Ánh xạ TextView "Sign Up"


        btnLogin.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("Range")
            @Override
            public void onClick(View v) {
                try {
                    // Lấy thông tin đăng nhập
                    String username = etUsername.getText().toString();
                    String password = etPassword.getText().toString();

                    // Xác thực người dùng
                    boolean isValidUser = dbHelper.validateUser(username, password);

                    if (isValidUser) {
                        Log.d("LoginFragment", "Login successful.");
                        Toast.makeText(getActivity(), "Login Successful", Toast.LENGTH_SHORT).show();

                        Cursor cursor = dbHelper.get_user_infor_by_username(username);

                        int user_id = -1;
//                        int columnIndex = cursor.getColumnIndex("id"); // Lấy index của cột user_id
//                        if (columnIndex != -1) { // Kiểm tra nếu cột tồn tại
//                            user_id = cursor.getInt(columnIndex);
//                        }
//                        int user_id = cursor.getInt(0);

                        if (cursor != null && cursor.moveToFirst()) {
                            user_id = cursor.getInt(cursor.getColumnIndex("id"));  // Chỉnh lại cột đúng theo DB
                        }

                        // Chuyển đến HomeActivity sau khi đăng nhập thành công
                        Intent intent = new Intent(getActivity(), HomeActivity.class);
                        intent.putExtra("user_id", user_id);
                        startActivity(intent);
                        getActivity().finish(); // Kết thúc LoginActivity
                    } else {
                        Log.e("LoginFragment", "Invalid username or password.");
                        Toast.makeText(getActivity(), "Invalid username or password", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Log.e("LoginFragment", "Error during login: " + e.getMessage());
                    Toast.makeText(getActivity(), "An error occurred during login.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }
}
