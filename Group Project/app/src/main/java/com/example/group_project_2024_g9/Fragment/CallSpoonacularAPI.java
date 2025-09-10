package com.example.group_project_2024_g9.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide; // Import Glide
import com.example.group_project_2024_g9.Adapter.RecipeAdapter;
import com.example.group_project_2024_g9.Api.SpoonacularAPI;
import com.example.group_project_2024_g9.Model.IngredientInformation;
import com.example.group_project_2024_g9.Model.NutrientRecipe;
import com.example.group_project_2024_g9.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CallSpoonacularAPI extends Fragment {

    private static final String API_KEY = "d873c1eefab94bc4be77337036ef3014"; // Thay YOUR_API_KEY bằng API Key hợp lệ
    private ImageView imagePredictView;
    private TextView nameTextView, nutritionTextView;

    private SpoonacularAPI spoonacularAPI;

    public CallSpoonacularAPI() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_call_spoonacular, container, false);

        imagePredictView = view.findViewById(R.id.imagePredictView);
        nameTextView = view.findViewById(R.id.nameTextView);
        nutritionTextView = view.findViewById(R.id.nutritionTextView);

        // Khởi tạo Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.spoonacular.com/")
                .addConverterFactory(GsonConverterFactory.create()) // Thêm GsonConverterFactory
                .build();
        spoonacularAPI = retrofit.create(SpoonacularAPI.class);

        // Nhận dữ liệu từ Bundle
        if (getArguments() != null) {
            String result = getArguments().getString("RESULT");
//            nameTextView.setText(result);
//            fetchAutocomplete(result);
//            fetchSearchIngredient(result);
//            fetchRecipesByNutrients(10, 30, 20, 50, 5, 15); // Example nutrient ranges
            fetchRecipesByIngredients(result);

        }

        return view;
    }

    private void fetchSearchIngredient(String query) {
        int number = 1; // Get 1 result
        spoonacularAPI.searchIngredients(query, number, API_KEY)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                String jsonResponse = response.body().string();
                                JSONObject rootObject = new JSONObject(jsonResponse);
                                JSONArray results = rootObject.getJSONArray("results");

                                if (results.length() > 0) {
                                    JSONObject firstResult = results.getJSONObject(0);
                                    String name = firstResult.getString("name");
                                    String imageUrl = "https://spoonacular.com/cdn/ingredients_100x100/" + firstResult.getString("image");
                                    int id = firstResult.getInt("id");

                                    // Fetch detailed information
                                    fetchIngredientInformation(id);

                                    // Update UI with basic details
                                    updateUI(name, imageUrl);
                                } else {
                                    Toast.makeText(requireContext(), "No ingredient found!", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                Log.e("JSON Parsing Error", e.getMessage());
                            }
                        } else {
                            Log.e("API Error", "Failed with code: " + response.code());
                            Toast.makeText(requireContext(), "Failed to get ingredient details!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.e("Autocomplete", "Error: " + t.getMessage());
                        Toast.makeText(requireContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchIngredientInformation(int id) {
        spoonacularAPI.getIngredientInformation(id, 1, API_KEY)
                .enqueue(new Callback<IngredientInformation>() {
                    @Override
                    public void onResponse(Call<IngredientInformation> call, Response<IngredientInformation> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            IngredientInformation ingredient = response.body();

                            // Lấy thông tin từ model
                            String name = ingredient.getName();
                            String imageUrl = "https://spoonacular.com/cdn/ingredients_100x100/" + ingredient.getImage();
                            List<IngredientInformation.Nutrition.Nutrient> nutrients = ingredient.getNutrition().getNutrients();

                            // Hiển thị nutrition
                            StringBuilder nutritionInfo = new StringBuilder();
                            for (IngredientInformation.Nutrition.Nutrient nutrient : nutrients) {
                                nutritionInfo.append(nutrient.getName())
                                        .append(": ")
                                        .append(nutrient.getAmount())
                                        .append(" ")
                                        .append(nutrient.getUnit())
                                        .append("\n");
                            }
                            updateUI(name, imageUrl);

                            // Cập nhật giao diện
                            nutritionTextView.setText(nutritionInfo.toString());
                        } else {
                            Toast.makeText(requireContext(), "Failed to get nutrition info", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<IngredientInformation> call, Throwable t) {
                        Log.e("Nutrition", "Error: " + t.getMessage());
                        Toast.makeText(requireContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchRecipesByNutrients(double minProtein, double maxProtein, double minCarbs, double maxCarbs, double minFat, double maxFat) {
        int number = 5; // Limit to 5 recipes
        spoonacularAPI.findByNutrients(minProtein, maxProtein, minCarbs, maxCarbs, minFat, maxFat, number, API_KEY)
                .enqueue(new Callback<List<NutrientRecipe>>() {
                    @Override
                    public void onResponse(Call<List<NutrientRecipe>> call, Response<List<NutrientRecipe>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<NutrientRecipe> recipes = response.body();

                            // Hide other views
                            nutritionTextView.setVisibility(View.GONE);
                            nameTextView.setVisibility(View.GONE);
                            imagePredictView.setVisibility(View.GONE);

                            // Display recipes in RecyclerView
                            RecyclerView recyclerView = requireView().findViewById(R.id.rcv_recipes);
                            recyclerView.setVisibility(View.VISIBLE);
                            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
                            recyclerView.setAdapter(new RecipeAdapter(recipes));
                        } else {
                            Toast.makeText(requireContext(), "Failed to fetch recipes", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<NutrientRecipe>> call, Throwable t) {
                        Log.e("Nutrient API Error", t.getMessage());
                        Toast.makeText(requireContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchRecipesByIngredients(String ingredients) {
        int number = 5; // Limit to 5 recipes
        spoonacularAPI.findByIngredients(ingredients, number, API_KEY)
                .enqueue(new Callback<List<NutrientRecipe>>() {
                    @Override
                    public void onResponse(Call<List<NutrientRecipe>> call, Response<List<NutrientRecipe>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<NutrientRecipe> recipes = response.body();

                            // Hide other views
                            nutritionTextView.setVisibility(View.GONE);
                            nameTextView.setVisibility(View.GONE);
                            imagePredictView.setVisibility(View.GONE);

                            // Display recipes in RecyclerView
                            RecyclerView recyclerView = requireView().findViewById(R.id.rcv_recipes);
                            recyclerView.setVisibility(View.VISIBLE);
                            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
                            recyclerView.setAdapter(new RecipeAdapter(recipes));
                        } else {
                            Toast.makeText(requireContext(), "Failed to fetch recipes", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<NutrientRecipe>> call, Throwable t) {
                        Log.e("Ingredient API Error", t.getMessage());
                        Toast.makeText(requireContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void updateUI(String name, String imageUrl) {
        // Hiển thị tên
        nameTextView.setText(name);

        // Hiển thị hình ảnh với Glide
        if (getActivity() != null) {
            Glide.with(getActivity())
                    .load(imageUrl)
                    .override(200, 200)
                    .into(imagePredictView);
        }
    }
}
