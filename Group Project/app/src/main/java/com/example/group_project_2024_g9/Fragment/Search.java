package com.example.group_project_2024_g9.Fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AutoCompleteTextView;
import android.widget.HorizontalScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group_project_2024_g9.Adapter.MealAdapter;
import com.example.group_project_2024_g9.Adapter.RecipeSuggestionAdapter;
import com.example.group_project_2024_g9.Api.MealAPI;
import com.example.group_project_2024_g9.Api.RetrofitClient;
import com.example.group_project_2024_g9.Api.SearchRetrofitClient;
import com.example.group_project_2024_g9.Api.SpoonacularAPI;
import com.example.group_project_2024_g9.Model.Meal;
import com.example.group_project_2024_g9.Model.MealResponse;
import com.example.group_project_2024_g9.Model.RecipeSuggestion;
import com.example.group_project_2024_g9.R;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Search extends Fragment {
    private AutoCompleteTextView searchAutocomplete;
    private SpoonacularAPI spoonacularAPI;
    private RecyclerView recyclerSearch;
    private MealAdapter searchAdapter;
    private List<Meal> searchList = new ArrayList<>();
    private MealAPI mealAPI;
    private HorizontalScrollView horizontalScrollView; // HorizontalScrollView

    private TextView tvCarrot, tvEgg, tvMilk, tvRice;
    private Animation fadeIn, zoomIn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        // Load animations
        fadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        zoomIn = AnimationUtils.loadAnimation(getContext(), R.anim.zoom_in);

        // Initialize RecyclerView
        recyclerSearch = view.findViewById(R.id.recycler_breakfast);
        recyclerSearch.setLayoutManager(new GridLayoutManager(getContext(), 2));
        searchAdapter = new MealAdapter(searchList, getContext());
        recyclerSearch.setAdapter(searchAdapter);

        // Initialize API Client for MealDB
        mealAPI = RetrofitClient.getClient("https://www.themealdb.com/api/json/v1/1/").create(MealAPI.class);

        // Bind TextViews to IDs
        tvCarrot = view.findViewById(R.id.Carrot);
        tvEgg = view.findViewById(R.id.Egg);
        tvMilk = view.findViewById(R.id.Milk);
        tvRice = view.findViewById(R.id.Rice);
        // Link HorizontalScrollView
        horizontalScrollView = view.findViewById(R.id.horizontal_scroll_view);

        // Link AutoCompleteTextView
        searchAutocomplete = view.findViewById(R.id.search_autocomplete);
        // Bind AutoCompleteTextView
        searchAutocomplete = view.findViewById(R.id.search_autocomplete);

        // Initialize Spoonacular API using SearchRetrofitClient
        spoonacularAPI = SearchRetrofitClient.getClient().create(SpoonacularAPI.class);

        // Handle text input events
        searchAutocomplete.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() >= 3) { // Suggest after entering 3+ characters
                    fetchAutocompleteSuggestions(s.toString());
                    horizontalScrollView.setVisibility(View.GONE); // Ẩn HorizontalScrollView
                    recyclerSearch.setVisibility(View.GONE); // Ẩn RecyclerView
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Handle click events for ingredient search
        tvCarrot.setOnClickListener(v -> {
            fetchMealsByIngredient("carrot");
            applyAnimations(tvCarrot);
        });
        tvEgg.setOnClickListener(v -> {
            fetchMealsByIngredient("egg");
            applyAnimations(tvEgg);
        });
        tvMilk.setOnClickListener(v -> {
            fetchMealsByIngredient("milk");
            applyAnimations(tvMilk);
        });
        tvRice.setOnClickListener(v -> {
            fetchMealsByIngredient("rice");
            applyAnimations(tvRice);
        });

        // Default API call with "carrot"
        fetchMealsByIngredient("carrot");
        applyAnimations(tvCarrot);

        return view;
    }

    private void fetchAutocompleteSuggestions(String query) {
        String apiKey = "6bf791f538934e1b86e9f3d4e11c3517"; // Your API Key
        int number = 6; // Number of suggestions

        Call<List<RecipeSuggestion>> call = spoonacularAPI.getAutocompleteSuggestions(query, number, apiKey);

        call.enqueue(new Callback<List<RecipeSuggestion>>() {
            @Override
            public void onResponse(Call<List<RecipeSuggestion>> call, Response<List<RecipeSuggestion>> response) {
                Log.d("zzz", "Request URL: " + call.request().url().toString());

                if (response.isSuccessful() && response.body() != null) {
                    List<RecipeSuggestion> suggestions = response.body();

                    // Use RecipeSuggestionAdapter
                    RecipeSuggestionAdapter adapter = new RecipeSuggestionAdapter(getContext(), suggestions);
                    searchAutocomplete.setAdapter(adapter);

                    // Show dropdown suggestions
                    searchAutocomplete.showDropDown();

                } else {
                    Log.e("Autocomplete", "No suggestions found. Response code: " + response.code());
                    Toast.makeText(getContext(), "No suggestions found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<RecipeSuggestion>> call, Throwable t) {
                if (t instanceof IOException) {
                    Toast.makeText(getContext(), "Network error. Please check your connection.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "API call failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void fetchMealsByIngredient(String ingredient) {
        Call<MealResponse> call = mealAPI.getMealsByIngredient(ingredient);
        call.enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getMeals() != null) {
                    searchList.clear();
                    searchList.addAll(response.body().getMeals());
                    searchAdapter.notifyDataSetChanged();
                    recyclerSearch.startAnimation(zoomIn);
                } else {
                    Toast.makeText(getContext(), "No meals found for ingredient: " + ingredient, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                if (t instanceof IOException) {
                    Toast.makeText(getContext(), "Network error. Please check your connection.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Failed to fetch meals: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void applyAnimations(TextView selectedTextView) {
        tvCarrot.setTextColor(getResources().getColor(R.color.default_text_color));
        tvEgg.setTextColor(getResources().getColor(R.color.default_text_color));
        tvMilk.setTextColor(getResources().getColor(R.color.default_text_color));
        tvRice.setTextColor(getResources().getColor(R.color.default_text_color));

        selectedTextView.setTextColor(getResources().getColor(R.color.green));
        selectedTextView.startAnimation(fadeIn);
    }
}
