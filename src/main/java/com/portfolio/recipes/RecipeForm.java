package com.portfolio.recipes;

import jakarta.validation.constraints.*;

public class RecipeForm {
    @NotBlank @Size(max = 120)
    private String title;
    @NotBlank @Size(max = 4000)
    private String ingredients;
    @NotBlank @Size(max = 8000)
    private String instructions;
    @Min(1) @Max(1440)
    private int minutes = 1;
    private Long version;

    public static RecipeForm from(Recipe recipe) {
        RecipeForm form = new RecipeForm();
        form.title = recipe.getTitle();
        form.ingredients = recipe.getIngredients();
        form.instructions = recipe.getInstructions();
        form.minutes = recipe.getMinutes();
        form.version = recipe.getVersion();
        return form;
    }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public int getMinutes() { return minutes; }
    public void setMinutes(int minutes) { this.minutes = minutes; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
