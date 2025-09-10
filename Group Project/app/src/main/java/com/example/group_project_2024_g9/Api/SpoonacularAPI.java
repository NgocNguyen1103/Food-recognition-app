package com.example.group_project_2024_g9.Api;

import com.example.group_project_2024_g9.Model.IngredientAutocomplete;
import com.example.group_project_2024_g9.Model.IngredientInformation;
import com.example.group_project_2024_g9.Model.NutrientRecipe;
import com.example.group_project_2024_g9.Model.RecipeDetailResponse;
import com.example.group_project_2024_g9.Model.RecipeSuggestion;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SpoonacularAPI {
    @GET("/food/ingredients/autocomplete")
    Call<List<IngredientAutocomplete>> getAutocomplete(
            @Query("query") String query,
            @Query("number") int number,
            @Query("apiKey") String apiKey
    );

    @GET("food/ingredients/{id}/information")
    Call<IngredientInformation> getIngredientInformation(
            @Path("id") int id,
            @Query("amount") double amount,
            @Query("apiKey") String apiKey
    );

    @GET("/food/ingredients/search")
    Call<ResponseBody> searchIngredients(
            @Query("query") String query,
            @Query("number") int number,
            @Query("apiKey") String apiKey
    );

    @GET("/recipes/findByNutrients")
    Call<List<NutrientRecipe>> findByNutrients(
            @Query("minProtein") double minProtein,
            @Query("maxProtein") double maxProtein,
            @Query("minCarbs") double minCarbs,
            @Query("maxCarbs") double maxCarbs,
            @Query("minFat") double minFat,
            @Query("maxFat") double maxFat,
            @Query("number") int number,
            @Query("apiKey") String apiKey
    );

    @GET("recipes/findByIngredients")
    Call<List<NutrientRecipe>> findByIngredients(
            @Query("ingredients") String ingredients,
            @Query("number") int number,
            @Query("apiKey") String apiKey
    );

    @GET("recipes/autocomplete")
    Call<List<RecipeSuggestion>> getAutocompleteSuggestions(
            @Query("query") String query,
            @Query("number") int number,
            @Query("apiKey") String apiKey
    );
    @GET("recipes/{id}/information")
    Call<RecipeDetailResponse> getRecipeInformation(
            @Path("id") int id,
            @Query("includeNutrition") boolean includeNutrition,
            @Query("apiKey") String apiKey
    );


}
