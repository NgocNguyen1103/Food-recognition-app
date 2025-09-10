
package com.example.group_project_2024_g9.Fragment;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.group_project_2024_g9.Activity.LoginActivity;
import com.example.group_project_2024_g9.Helper.DatabaseHelper;
import com.example.group_project_2024_g9.R;
import com.example.group_project_2024_g9.unused.Favorite;
import com.example.group_project_2024_g9.unused.History;

public class Profile extends Fragment {
    private TextView tvUserName;
    private DatabaseHelper databaseHelper;
    private int userId;
    AlertDialog.Builder builder;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        databaseHelper = new DatabaseHelper(requireContext());

        tvUserName = view.findViewById(R.id.userName);

        if (getArguments() != null && getArguments().containsKey("user_id")) {
            userId = getArguments().getInt("user_id", -1);
            Cursor cursor = databaseHelper.get_user_infor_by_id(userId);
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    tvUserName.setText(cursor.getString(2));
                } else {
                    tvUserName.setText("");
                }
                cursor.close(); // Đóng cursor sau khi xử lý xong
            }
        }

        // Tìm các nút layout trong XML
        LinearLayout personalInfoButton = view.findViewById(R.id.personalInfoButton); // Tìm nút PersonalInfo
        LinearLayout historyButton = view.findViewById(R.id.history);
        LinearLayout favoriteButton = view.findViewById(R.id.favourite);
        LinearLayout notificationButton = view.findViewById(R.id.notification);
        LinearLayout logoutButton = view.findViewById(R.id.logout);
        // Use requireContext() here may not compatible with API < 23
        builder = new AlertDialog.Builder(getContext());

        // Chuyển sang PersonalInfoFragment khi nhấn vào personalInfoButton
        personalInfoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Tạo instance của fragment mới
                Fragment personalInfoFragment = new PersonalInfo();
                Bundle bundle = new Bundle();
                if (getArguments() != null && getArguments().containsKey("user_id")) {
                    bundle.putInt("user_id", getArguments().getInt("user_id"));
                }
                personalInfoFragment.setArguments(bundle);
                // Sử dụng FragmentManager để thay thế fragment hiện tại
                replaceFragment(personalInfoFragment);
            }
        });

        // Chuyển sang HistoryFragment khi nhấn vào historyButton
        historyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Tạo instance của fragment mới
                Fragment historyFragment = new History();
                // Sử dụng FragmentManager để thay thế fragment hiện tại
                replaceFragment(historyFragment);
            }
        });

        // Chuyển sang FavoriteFragment khi nhấn vào favoriteButton
        favoriteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Tạo instance của fragment mới
                Fragment favoriteFragment = new Favorite();
                // Sử dụng FragmentManager để thay thế fragment hiện tại
                replaceFragment(favoriteFragment);
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                builder.setTitle("")
                        .setMessage("Do you want to log out?")
                        .setCancelable(true)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
//                                requireActivity().finish();
                                Intent intent = new Intent(requireContext(), LoginActivity.class);
                                startActivity(intent);
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.cancel();
                            }
                        })
                        .show();
            }
        });

        return view;
    }

    // Hàm chung để thay thế fragment hiện tại bằng fragment mới
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment); // R.id.frame_layout là ID của vùng chứa fragment
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
    }
}
