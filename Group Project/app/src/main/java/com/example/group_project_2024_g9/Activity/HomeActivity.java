package com.example.group_project_2024_g9.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import com.example.group_project_2024_g9.Fragment.Camera;
import com.example.group_project_2024_g9.unused.Cart;
import com.example.group_project_2024_g9.Fragment.Home;
import com.example.group_project_2024_g9.Fragment.Profile;
import com.example.group_project_2024_g9.Fragment.Search;
import com.example.group_project_2024_g9.R;
import com.example.group_project_2024_g9.databinding.ActivityHomeBinding;

public class HomeActivity extends AppCompatActivity {
    ActivityHomeBinding binding;
    private static final int CAMERA_REQUEST_CODE = 100;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Mặc định thay thế fragment bằng Home fragment
        replaceFragment(new Home());

        FragmentManager fragmentManager = getSupportFragmentManager();
        for (Fragment fragment : fragmentManager.getFragments()) {
            Log.d("Activity", "Fragment đang hoạt động: " + fragment.getClass().getSimpleName());
        }


        // Khởi tạo ActivityResultLauncher để nhận kết quả từ camera
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getExtras() != null) {
                            Bitmap photo = (Bitmap) data.getExtras().get("data");
                            // Xử lý hình ảnh nhận được từ camera (hiển thị hoặc lưu lại)
                        }
                    }
                }
        );


        // Lắng nghe sự kiện khi chọn item trong BottomNavigationView
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.home) {
                replaceFragment(new Home());
            } else if (itemId == R.id.search) {
                replaceFragment(new Search());
            } else if (itemId == R.id.cart) {
                replaceFragment(new Cart());
            } else if (itemId == R.id.profile) {
                Profile profileFragment = new Profile();
                Bundle bundle = new Bundle();
                bundle.putInt("user_id", getIntent().getIntExtra("user_id", -1));
                profileFragment.setArguments(bundle);
                replaceFragment(profileFragment);
            } else if (itemId == R.id.camera) {
                // Kiểm tra quyền truy cập camera trước khi mở camera
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST_CODE);
                } else {
                    // Quyền đã được cấp, thay thế bằng Camera fragment và mở Camera
                    replaceFragment(new Camera());
                    openCamera();
                }
            }
            return true;
        });
    }

    // Phương thức để thay thế Fragment hiện tại bằng Fragment mới
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }

    // Phương thức mở camera
    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            cameraLauncher.launch(cameraIntent); // Khởi chạy camera với ActivityResultLauncher
        }
    }

    // Xử lý kết quả yêu cầu quyền camera
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Quyền đã được cấp, thay thế bằng Camera fragment và mở Camera
                replaceFragment(new Camera());
                openCamera();
            } else {
                // Quyền bị từ chối, thông báo cho người dùng
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }



    @Override
    protected void onResume() {
        super.onResume();
        // Không đặt lại trạng thái tab nếu tab hiện tại không phải Home
        if (binding.bottomNavigation.getSelectedItemId() != R.id.home) {
            binding.bottomNavigation.setSelectedItemId(binding.bottomNavigation.getSelectedItemId());
        }
    }
}
