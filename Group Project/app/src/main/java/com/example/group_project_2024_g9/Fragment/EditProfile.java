package com.example.group_project_2024_g9.Fragment;


import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.group_project_2024_g9.Helper.DatabaseHelper;
import com.example.group_project_2024_g9.R;

public class EditProfile extends Fragment {
    private EditText fullNameEditText, emailEditText, phoneEditText, bioEditText, birthdayEditText;
    private TextView tvUpdate;
    private int userId;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_edit_profile, container, false);

        // Ở đây, bạn có thể tiếp tục thêm các sự kiện như lưu thông tin cập nhật, v.v.
        ImageButton backButton = view.findViewById(R.id.backButton);

        // Gắn sự kiện cho nút Back
        backButton.setOnClickListener(v -> requireActivity().onBackPressed()); // Quay lại màn hình trước đó

        databaseHelper = new DatabaseHelper(getContext());

        tvUpdate = view.findViewById(R.id.tvUpdate);
        fullNameEditText = view.findViewById(R.id.fullNameEditText);
        emailEditText = view.findViewById(R.id.emailEditText);
        phoneEditText = view.findViewById(R.id.phoneEditText);
        birthdayEditText = view.findViewById(R.id.birthdayEditText);

        tvUpdate.setTextColor(Color.GRAY);

        if (getArguments() != null) {
            userId = getArguments().getInt("user_id");
            Cursor cursor = databaseHelper.get_user_infor_by_id(userId);
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    fullNameEditText.setHint(cursor.getString(6) != null ? cursor.getString(6) : "N/A");
                    emailEditText.setHint(cursor.getString(1) != null ? cursor.getString(1) : "N/A");
                    phoneEditText.setHint(cursor.getString(9) != null ? cursor.getString(9) : "N/A");
                    birthdayEditText.setHint(cursor.getString(7) != null ? cursor.getString(7) : "N/A");
                } else {
                    fullNameEditText.setHint("CursorIsNull!");
                }
                cursor.close(); // Đóng cursor sau khi xử lý xong
            }
        } else {
            fullNameEditText.setHint("NotGetArgument!");
        }

        addTextWatcher(fullNameEditText);
        addTextWatcher(emailEditText);
        addTextWatcher(phoneEditText);
        addTextWatcher(birthdayEditText);

        tvUpdate.setOnClickListener(v -> {
            if (tvUpdate.getTextColors().getDefaultColor() == Color.parseColor("#4287f5")) {
                String fullName = fullNameEditText.getText().toString().trim();
                String email = emailEditText.getText().toString().trim();
                String phone = phoneEditText.getText().toString().trim();
                String birthday = birthdayEditText.getText().toString().trim();
                databaseHelper.update_user_data(getContext(), userId, fullName, email, phone, birthday);
                requireActivity().onBackPressed();
            }
        });

        return view;
    }

    // Hàm kiểm tra nếu ít nhất một ô không trống
    private void checkFields() {
        String fullName = fullNameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String birthday = birthdayEditText.getText().toString().trim();

        if (!fullName.isEmpty() || !email.isEmpty() || !phone.isEmpty() || !birthday.isEmpty()) {
            tvUpdate.setTextColor(Color.parseColor("#4287f5")); // Chuyển màu xanh
        } else {
            tvUpdate.setTextColor(Color.GRAY); // Quay về màu xám nếu tất cả rỗng
        }
    }

    // Thêm TextWatcher vào từng EditText
    private void addTextWatcher(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkFields();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }
}
