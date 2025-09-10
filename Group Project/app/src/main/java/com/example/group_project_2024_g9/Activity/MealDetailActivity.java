package com.example.group_project_2024_g9.Activity;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import android.widget.ImageButton; // Import cho nút ImageButton

import com.example.group_project_2024_g9.Api.MealAPI;
import com.example.group_project_2024_g9.Api.RetrofitClient;
import com.example.group_project_2024_g9.Model.Meal;
import com.example.group_project_2024_g9.Model.MealResponse;
import com.example.group_project_2024_g9.R;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.widget.ImageView; // Import thêm ImageView
import com.bumptech.glide.Glide; // Import thư viện Glide để load ảnh từ URL

public class MealDetailActivity extends AppCompatActivity {

    private TextView mealInstructions;
    private ImageView mealImage; // Thêm biến cho ImageView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe);

        mealInstructions = findViewById(R.id.meal_instruction);
        mealImage = findViewById(R.id.meal_image); // Liên kết ImageView

        // Nhận ID món ăn từ Intent
        String mealId = getIntent().getStringExtra("MEAL_ID");
        loadMealDetails(mealId);

        // Tìm nút Back
        ImageButton backButton = findViewById(R.id.backButton);

        // Gắn sự kiện cho nút Back
        backButton.setOnClickListener(v -> finish()); // Quay lại màn hình trước đó
    }

    private void loadMealDetails(String mealId) {
        // Sử dụng Retrofit để lấy thông tin chi tiết món ăn
        MealAPI mealAPI = RetrofitClient.getClient("https://www.themealdb.com/api/json/v1/1/").create(MealAPI.class);
        Call<MealResponse> call = mealAPI.getMealById(mealId);

        call.enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Meal meal = response.body().getMeals().get(0);
                    String instructions = meal.getStrInstructions();
                    String imageUrl = meal.getStrMealThumb(); // URL hình ảnh món ăn

                    // Hiển thị instruction trong TextView
                    mealInstructions.setText(instructions);

                    // Hiển thị hình ảnh món ăn trong ImageView
                    Glide.with(MealDetailActivity.this)
                            .load(imageUrl)
                            .into(mealImage);
                }
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                Toast.makeText(MealDetailActivity.this, "Failed to load meal details", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
