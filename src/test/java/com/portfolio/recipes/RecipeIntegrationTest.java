package com.portfolio.recipes;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RecipeIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired RecipeRepository repository;
    @BeforeEach void clean() { repository.deleteAll(); }

    private Recipe seed() {
        var f = new RecipeForm();
        f.setTitle("Tomato pasta"); f.setIngredients("Tomato, pasta");
        f.setInstructions("Cook and mix"); f.setMinutes(15);
        return repository.saveAndFlush(new Recipe(f));
    }

    @Test void anonymousRedirected() throws Exception {
        mvc.perform(get("/recipes")).andExpect(status().is3xxRedirection());
    }

    @Test @WithMockUser(roles="VIEWER")
    void viewerCanSearchButCannotCreate() throws Exception {
        seed();
        mvc.perform(get("/recipes").param("q","TOMATO")).andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Tomato pasta")));
        mvc.perform(post("/recipes/new").with(csrf()).param("title","New"))
            .andExpect(status().isForbidden());
    }

    @Test @WithMockUser(roles="EDITOR")
    void createValidateUpdateDelete() throws Exception {
        mvc.perform(get("/recipes/new")).andExpect(status().isOk());
        mvc.perform(post("/recipes/new").with(csrf()).param("title","").param("minutes","0"))
            .andExpect(status().isOk()).andExpect(view().name("form"))
            .andExpect(model().attributeHasFieldErrors("form","title","minutes"));
        assertThat(repository.count()).isZero();

        mvc.perform(post("/recipes/new").with(csrf()).param("title","Soup")
            .param("ingredients","Carrots").param("instructions","Boil").param("minutes","20"))
            .andExpect(status().is3xxRedirection());
        var recipe=repository.findAll().getFirst();
        mvc.perform(get("/recipes/"+recipe.getId()+"/edit")).andExpect(status().isOk());
        mvc.perform(post("/recipes/"+recipe.getId()+"/edit").with(csrf())
            .param("title","Carrot soup").param("ingredients","Carrots").param("instructions","Simmer")
            .param("minutes","25").param("version",recipe.getVersion().toString()))
            .andExpect(status().is3xxRedirection());
        assertThat(repository.findById(recipe.getId()).orElseThrow().getTitle()).isEqualTo("Carrot soup");
        mvc.perform(post("/recipes/"+recipe.getId()+"/edit").with(csrf())
            .param("title","Stale").param("ingredients","Carrots").param("instructions","Boil")
            .param("minutes","25").param("version",recipe.getVersion().toString()))
            .andExpect(status().isConflict());
        mvc.perform(post("/recipes/"+recipe.getId()+"/delete").with(csrf()))
            .andExpect(status().is3xxRedirection());
        assertThat(repository.count()).isZero();
    }

    @Test @WithMockUser(roles="EDITOR")
    void missingCsrfAndNotFound() throws Exception {
        mvc.perform(post("/recipes/new")).andExpect(status().isForbidden());
        mvc.perform(get("/recipes/999999")).andExpect(status().isNotFound());
    }
}
