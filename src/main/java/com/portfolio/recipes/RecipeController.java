package com.portfolio.recipes;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class RecipeController {
    private final RecipeService service;
    public RecipeController(RecipeService service) { this.service = service; }

    @GetMapping("/")
    public String home() { return "redirect:/recipes"; }

    @GetMapping("/recipes")
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("recipes", service.search(q, page));
        model.addAttribute("q", q);
        return "list";
    }

    @GetMapping("/recipes/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("recipe", service.find(id));
        return "detail";
    }

    @PreAuthorize("hasRole('EDITOR')")
    @GetMapping("/recipes/new")
    public String createForm(Model model) {
        model.addAttribute("form", new RecipeForm());
        return "form";
    }

    @PreAuthorize("hasRole('EDITOR')")
    @PostMapping("/recipes/new")
    public String create(@Valid @ModelAttribute("form") RecipeForm form, BindingResult errors) {
        if (errors.hasErrors()) return "form";
        return "redirect:/recipes/" + service.create(form).getId();
    }

    @PreAuthorize("hasRole('EDITOR')")
    @GetMapping("/recipes/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        model.addAttribute("form", RecipeForm.from(service.find(id)));
        model.addAttribute("recipeId", id);
        return "form";
    }

    @PreAuthorize("hasRole('EDITOR')")
    @PostMapping("/recipes/{id}/edit")
    public String update(@PathVariable long id, @Valid @ModelAttribute("form") RecipeForm form,
                         BindingResult errors, Model model) {
        model.addAttribute("recipeId", id);
        if (errors.hasErrors()) return "form";
        service.update(id, form);
        return "redirect:/recipes/" + id;
    }

    @PreAuthorize("hasRole('EDITOR')")
    @PostMapping("/recipes/{id}/delete")
    public String delete(@PathVariable long id) {
        service.delete(id);
        return "redirect:/recipes";
    }
}
