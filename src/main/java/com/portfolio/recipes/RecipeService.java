package com.portfolio.recipes;

import java.util.Objects;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class RecipeService {
    private final RecipeRepository repository;
    public RecipeService(RecipeRepository repository) { this.repository = repository; }

    public Page<Recipe> search(String query, int page) {
        if (page < 0 || page > 10000 || query.length() > 120)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid search");
        return repository.findByTitleContainingIgnoreCase(query.strip(),
            PageRequest.of(page, 12, Sort.by("title").ascending().and(Sort.by("id"))));
    }

    public Recipe find(long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
    }

    @Transactional
    public Recipe create(RecipeForm form) {
        return repository.save(new Recipe(form));
    }

    @Transactional
    public void update(long id, RecipeForm form) {
        Recipe recipe = find(id);
        if (!Objects.equals(recipe.getVersion(), form.getVersion()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Recipe was changed; reload before editing");
        recipe.change(form);
        repository.flush();
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }
}
