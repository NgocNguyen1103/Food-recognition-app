package com.example.group_project_2024_g9.Activity;

import android.os.Bundle;
import android.util.Log;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.group_project_2024_g9.Api.SpoonacularAPI;
import com.example.group_project_2024_g9.Model.RecipeDetailResponse;
import com.example.group_project_2024_g9.R;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RecipeDetailActivity extends AppCompatActivity {

    private WebView webView;
    private SpoonacularAPI spoonacularAPI;
    private static final String API_KEY = "d873c1eefab94bc4be77337036ef3014"; // Thay bằng API Key của bạn

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        webView = findViewById(R.id.webView);

        // Cài đặt WebView để hỗ trợ responsive
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setLoadWithOverviewMode(true);  // To scale content to fit the viewport
        webView.getSettings().setUseWideViewPort(true);      // Enable wide viewport and zoom out
        webView.getSettings().setSupportZoom(true);          // Enable zoom controls
        webView.getSettings().setBuiltInZoomControls(true);  // Show zoom controls
        webView.getSettings().setDisplayZoomControls(false); // Hide zoom controls

        webView.setScrollBarStyle(WebView.SCROLLBARS_INSIDE_OVERLAY);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // Inject viewport meta tag
                webView.loadUrl("javascript:(function() { " +
                        "var meta = document.createElement('meta'); " +
                        "meta.name = 'viewport'; " +
                        "meta.content = 'width=device-width, initial-scale=1.0'; " +
                        "document.getElementsByTagName('head')[0].appendChild(meta); " +
                        "})()");
            }
        });

        // Lấy id của công thức từ Intent
        int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
        Log.d("RecipeDetailActivity", "Received Recipe ID: " + recipeId);

        // Kiểm tra Recipe ID
        if (recipeId == -1) {
            Log.e("RecipeDetailActivity", "Invalid Recipe ID!");
            Toast.makeText(this, "Invalid Recipe ID!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Khởi tạo Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.spoonacular.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        spoonacularAPI = retrofit.create(SpoonacularAPI.class);

        // Gọi API để lấy thông tin chi tiết
        fetchRecipeDetails(recipeId);
    }

    private void fetchRecipeDetails(int recipeId) {
        spoonacularAPI.getRecipeInformation(recipeId, false, API_KEY)
                .enqueue(new Callback<RecipeDetailResponse>() {
                    @Override
                    public void onResponse(Call<RecipeDetailResponse> call, Response<RecipeDetailResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String sourceUrl = response.body().getSourceUrl();

                            // Kiểm tra và log URL trả về
                            Log.d("RecipeDetailActivity", "Source URL: " + sourceUrl);

                            if (sourceUrl == null || sourceUrl.isEmpty()) {
                                Toast.makeText(RecipeDetailActivity.this, "No recipe details available!", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            // Load URL vào WebView
                            webView.loadUrl(sourceUrl);
                        } else {
                            Log.e("RecipeDetailActivity", "API Response Error. Code: " + response.code());
                            Toast.makeText(RecipeDetailActivity.this, "Failed to load recipe details!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RecipeDetailResponse> call, Throwable t) {
                        Log.e("RecipeDetailActivity", "API Call Failed: " + t.getMessage());
                        Toast.makeText(RecipeDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
