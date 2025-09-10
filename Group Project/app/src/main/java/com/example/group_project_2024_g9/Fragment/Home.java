package com.example.group_project_2024_g9.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group_project_2024_g9.Adapter.MealAdapter;
import com.example.group_project_2024_g9.Api.MealAPI;
import com.example.group_project_2024_g9.Api.RetrofitClient;
import com.example.group_project_2024_g9.Model.Meal;
import com.example.group_project_2024_g9.Model.MealResponse;
import com.example.group_project_2024_g9.R;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Home extends Fragment {

    private RecyclerView recyclerViewSeafood, recyclerViewVegetarian, recyclerViewDessert;
    private MealAdapter mealAdapterSeafood, mealAdapterVegetarian, mealAdapterDessert;
    private List<Meal> mealListSeafood = new ArrayList<>();
    private List<Meal> mealListVegetarian = new ArrayList<>();
    private List<Meal> mealListDessert = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Load animations
        Animation fadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        Animation zoomIn = AnimationUtils.loadAnimation(getContext(), R.anim.zoom_in);

        // Áp dụng animation cho avatar và các TextView
        ImageView avatar = view.findViewById(R.id.user_avatar);
        avatar.startAnimation(zoomIn);  // Dùng hiệu ứng zoom_in cho avatar

        TextView greeting = view.findViewById(R.id.tv_greeting);
        greeting.startAnimation(zoomIn);  // Fade-in cho lời chào

        TextView name = view.findViewById(R.id.tv_name);
        name.startAnimation(zoomIn);  // Fade-in cho tên người dùng

        TextView question = view.findViewById(R.id.tv_question);  // Thêm ID này trong layout nếu chưa có
        question.startAnimation(zoomIn);  // Fade-in cho câu hỏi "What do you want to eat today?"

        // Danh mục món ăn (Seafood, Vegetarian, Dessert)
        TextView seafoodCategory = view.findViewById(R.id.tv_seafood);
        seafoodCategory.startAnimation(zoomIn);  // Fade-in cho SEAFOOD

        TextView vegetarianCategory = view.findViewById(R.id.tv_vegetarian);
        vegetarianCategory.startAnimation(zoomIn);  // Fade-in cho VEGETARIAN

        TextView dessertCategory = view.findViewById(R.id.tv_dessert);
        dessertCategory.startAnimation(zoomIn);  // Fade-in cho DESSERT

        // Initialize RecyclerViews
        recyclerViewSeafood = view.findViewById(R.id.recycler_seafood);
        recyclerViewSeafood.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerViewSeafood.startAnimation(fadeIn);  // Fade-in cho RecyclerView của SEAFOOD

        recyclerViewVegetarian = view.findViewById(R.id.recycler_vegetarian);
        recyclerViewVegetarian.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerViewVegetarian.startAnimation(fadeIn);  // Fade-in cho RecyclerView của VEGETARIAN

        recyclerViewDessert = view.findViewById(R.id.recycler_dessert);
        recyclerViewDessert.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerViewDessert.startAnimation(fadeIn);  // Fade-in cho RecyclerView của DESSERT

        // Initialize Adapters
        mealAdapterSeafood = new MealAdapter(mealListSeafood, getContext());
        recyclerViewSeafood.setAdapter(mealAdapterSeafood);

        mealAdapterVegetarian = new MealAdapter(mealListVegetarian, getContext());
        recyclerViewVegetarian.setAdapter(mealAdapterVegetarian);

        mealAdapterDessert = new MealAdapter(mealListDessert, getContext());
        recyclerViewDessert.setAdapter(mealAdapterDessert);

        // Load data from APIs
        loadMealsByCategory("Seafood", mealListSeafood, mealAdapterSeafood);
        loadMealsByCategory("Vegetarian", mealListVegetarian, mealAdapterVegetarian);
        loadMealsByCategory("Dessert", mealListDessert, mealAdapterDessert);

        return view;
    }

    // Function to load meals by category
    private void loadMealsByCategory(String category, List<Meal> mealList, MealAdapter mealAdapter) {
        MealAPI mealAPI = RetrofitClient.getClient("https://www.themealdb.com/api/json/v1/1/").create(MealAPI.class);
        Call<MealResponse> call = mealAPI.getMealsByCategory(category);

        call.enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mealList.addAll(response.body().getMeals());
                    mealAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(getContext(), "Server returned an error: " + response.message(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                if (t instanceof IOException) {
                    Toast.makeText(getContext(), "Network error. Please check your connection.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(getContext(), "Conversion error or other: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
