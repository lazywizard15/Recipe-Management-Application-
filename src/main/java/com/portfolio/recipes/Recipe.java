package com.portfolio.recipes;

import jakarta.persistence.*;

@Entity
@Table(name = "recipes")
public class Recipe {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String title;
    @Column(nullable = false, length = 4000)
    private String ingredients;
    @Column(nullable = false, length = 8000)
    private String instructions;
    @Column(nullable = false)
    private int minutes;
    @Version
    private Long version;

    protected Recipe() {}
    public Recipe(RecipeForm form) { change(form); }

    void change(RecipeForm form) {
        title = form.getTitle().strip();
        ingredients = form.getIngredients().strip();
        instructions = form.getInstructions().strip();
        minutes = form.getMinutes();
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getIngredients() { return ingredients; }
    public String getInstructions() { return instructions; }
    public int getMinutes() { return minutes; }
    public Long getVersion() { return version; }
}
