package com.example.group_project_2024_g9.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.group_project_2024_g9.Activity.RecipeDetailActivity;
import com.example.group_project_2024_g9.Model.RecipeSuggestion;
import com.example.group_project_2024_g9.R;

import java.util.List;

public class RecipeSuggestionAdapter extends ArrayAdapter<RecipeSuggestion> {

    private Context context;
    private List<RecipeSuggestion> suggestions;

    public RecipeSuggestionAdapter(Context context, List<RecipeSuggestion> suggestions) {
        super(context, R.layout.item_recipe, suggestions);
        this.context = context;
        this.suggestions = suggestions;
    }

    // ViewHolder class to optimize performance
    static class ViewHolder {
        ImageView imgRecipe;
        TextView tvRecipeTitle;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        // Initialize convertView and ViewHolder
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
            holder = new ViewHolder();
            holder.imgRecipe = convertView.findViewById(R.id.img_recipe);
            holder.tvRecipeTitle = convertView.findViewById(R.id.tv_recipe_title);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        RecipeSuggestion suggestion = getItem(position);

        // Bind data to views
        if (suggestion != null) {
            holder.tvRecipeTitle.setText(suggestion.getTitle());
            Glide.with(context)
                    .load("https://spoonacular.com/recipeImages/" + suggestion.getId() + "-90x90." + suggestion.getImageType())
                    .into(holder.imgRecipe);

            // Set click listener to navigate to RecipeDetailActivity
            convertView.setOnClickListener(v -> {
                Intent intent = new Intent(context, RecipeDetailActivity.class);
                intent.putExtra("RECIPE_ID", suggestion.getId());
                context.startActivity(intent);
            });
        }

        return convertView;
    }
}
