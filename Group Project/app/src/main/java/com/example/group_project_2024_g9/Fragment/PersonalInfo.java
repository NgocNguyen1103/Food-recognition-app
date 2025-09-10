package com.example.group_project_2024_g9.Fragment;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;  // Đổi từ LinearLayout sang TextView hoặc MaterialTextView

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.group_project_2024_g9.Helper.DatabaseHelper;
import com.example.group_project_2024_g9.R;

public class PersonalInfo extends Fragment {
    private TextView boldUserName, tvUsername, tvEmail, tvPhone, tvGender, tvDob;
    private int userId;
    private DatabaseHelper databaseHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Liên kết với layout của Fragment
        View view = inflater.inflate(R.layout.fragment_personal_info, container, false);

        // Tìm nút Edit (TextView theo như trong XML)
        TextView editButton = view.findViewById(R.id.editButton);  // Thay đổi kiểu thành TextView

        // Thiết lập sự kiện khi người dùng nhấn vào nút Edit
        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Chuyển sang Fragment EditProfile
                EditProfile editProfile = new EditProfile();
                FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

                // Send user_name to EditProfile by using Bundle
                Bundle bundle = new Bundle();
                if (getArguments() != null && getArguments().containsKey("user_id")) {
                    bundle.putInt("user_id", getArguments().getInt("user_id"));
                }
                editProfile.setArguments(bundle);

                // Thay thế Fragment hiện tại bằng EditProfile và thêm giao dịch vào backstack nếu muốn
                fragmentTransaction.replace(R.id.frame_layout, editProfile);
                fragmentTransaction.addToBackStack(null);
                fragmentTransaction.commit();
            }
        });

        ImageButton backButton = view.findViewById(R.id.backButton);

        // Gắn sự kiện cho nút Back
        backButton.setOnClickListener(v -> requireActivity().onBackPressed());

        databaseHelper = new DatabaseHelper(getContext());

        boldUserName = view.findViewById(R.id.boldUserName);
        tvUsername = view.findViewById(R.id.tvUsername);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPhone = view.findViewById(R.id.tvPhone);
        tvDob = view.findViewById(R.id.tvDob);

        if (getArguments() != null) {
            userId = getArguments().getInt("user_id");
            Cursor cursor = databaseHelper.get_user_infor_by_id(userId);
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    boldUserName.setText(cursor.getString(2));
                    tvUsername.setText(cursor.getString(2));
                    tvEmail.setText(cursor.getString(1));
                    tvPhone.setText(cursor.getString(9));
                    if (cursor.getString(7) != null) {
                        tvDob.setText(cursor.getString(7));
                    }
                    else {
                        tvDob.setText("N/A");
                    }
                } else {
                    boldUserName.setText("CursorIsNull!");
                }
                cursor.close(); // Đóng cursor sau khi xử lý xong
            }
        } else {
            boldUserName.setText("NotGetArgument!");
        }

        return view; // Trả về view của fragment
    }
}
