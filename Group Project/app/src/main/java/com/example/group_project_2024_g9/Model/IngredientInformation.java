package com.example.group_project_2024_g9.Model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class IngredientInformation {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("image")
    private String image;

    @SerializedName("nutrition")
    private Nutrition nutrition;

    public static class Nutrition {
        @SerializedName("nutrients")
        private List<Nutrient> nutrients;

        public List<Nutrient> getNutrients() {
            return nutrients;
        }

        public static class Nutrient {
            @SerializedName("name")
            private String name;

            @SerializedName("amount")
            private double amount;

            @SerializedName("unit")
            private String unit;

            public String getName() {
                return name;
            }

            public double getAmount() {
                return amount;
            }

            public String getUnit() {
                return unit;
            }
        }
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getImage() {
        return image;
    }

    public Nutrition getNutrition() {
        return nutrition;
    }
}

