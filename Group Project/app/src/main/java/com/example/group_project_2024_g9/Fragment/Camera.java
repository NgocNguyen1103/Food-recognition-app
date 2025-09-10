package com.example.group_project_2024_g9.Fragment;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.group_project_2024_g9.Api.FlaskApiService;
import com.example.group_project_2024_g9.R;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

public class Camera extends Fragment {

    private static final int REQUEST_CODE_PERMISSION = 100;
    private FlaskApiService flaskApiService;
    private ImageView imageView;
    private TextView resultTextView;
    private Uri selectedImage;

    private ActivityResultLauncher<Intent> galleryLauncher;

    public Camera() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_camera, container, false);

        imageView = view.findViewById(R.id.imageView);
        resultTextView = view.findViewById(R.id.resultTextView);
        Button chooseButton = view.findViewById(R.id.chooseButton);
        Button predictButton = view.findViewById(R.id.predictButton);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.5.239:5000/") // Ensure Flask server runs on the correct address
                .build();
        flaskApiService = retrofit.create(FlaskApiService.class);

        // Request storage permissions if not granted
        checkStoragePermission();

        // Initialize gallery launcher for selecting images
        initGalleryLauncher();

        chooseButton.setOnClickListener(v -> openGallery());
        predictButton.setOnClickListener(v -> predictImage());

        return view;
    }

    private void checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_CODE_PERMISSION);
        }
    }

    private void initGalleryLauncher() {
        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == requireActivity().RESULT_OK && result.getData() != null) {
                selectedImage = result.getData().getData();
                if (selectedImage != null) {
                    Picasso.get().load(selectedImage).into(imageView); // Display the selected image
                }
            }
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void predictImage() {
        if (selectedImage == null) {
            Toast.makeText(requireContext(), "No image selected!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File file = createTempFileFromUri(selectedImage);
            if (file == null) {
                Toast.makeText(requireContext(), "Unable to prepare image!", Toast.LENGTH_SHORT).show();
                return;
            }

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

            Call<ResponseBody> call = flaskApiService.predict(body);
            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, retrofit2.Response<ResponseBody> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            String result = response.body().string();
                            resultTextView.setText(result);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(requireContext(), "Error reading server response!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(requireContext(), "Prediction failed!", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Log.d("Request", "onFailure: " + t.getMessage());
                    Toast.makeText(requireContext(), "Request failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Error preparing image!", Toast.LENGTH_SHORT).show();
        }
    }

    private File createTempFileFromUri(Uri uri) throws IOException {
        ContentResolver resolver = requireContext().getContentResolver();
        InputStream inputStream = resolver.openInputStream(uri);
        if (inputStream == null) {
            return null;
        }

        File tempFile = File.createTempFile("temp_image", ".jpg", requireContext().getCacheDir());
        FileOutputStream outputStream = new FileOutputStream(tempFile);

        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) > 0) {
            outputStream.write(buffer, 0, length);
        }

        outputStream.close();
        inputStream.close();
        return tempFile;
    }
}