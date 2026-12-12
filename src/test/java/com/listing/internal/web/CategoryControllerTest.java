package com.listing.internal.web;

import com.common.GlobalExceptionHandler;
import com.listing.internal.application.CategoryService;
import com.listing.internal.web.categoriesDto.CategoryRequestDTO;
import com.listing.internal.web.categoriesDto.CategoryResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(categoryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /categories returns 201 and created category")
    void createCategory() throws Exception {
        MockMultipartFile image = new MockMultipartFile("image", "cat.png", "image/png", new byte[]{1, 2});
        when(categoryService.createCategory(any(CategoryRequestDTO.class)))
                .thenReturn(new CategoryResponseDTO(1L, "Villas", "https://cdn/villas.png"));

        mockMvc.perform(multipart("/categories").file(image).param("name", "Villas"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Villas"));
    }

    @Test
    @DisplayName("GET /categories returns 200 and list of categories")
    void getAllCategories() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of(
                new CategoryResponseDTO(1L, "Villas", "u1"),
                new CategoryResponseDTO(2L, "Cabins", "u2")
        ));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Villas"))
                .andExpect(jsonPath("$[1].name").value("Cabins"));
    }

    @Test
    @DisplayName("GET /categories/{id} returns 200")
    void getCategoryById() throws Exception {
        when(categoryService.getCategoryById(1L))
                .thenReturn(new CategoryResponseDTO(1L, "Villas", "u1"));

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /categories/{id} returns 204")
    void deleteCategory() throws Exception {
        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isNoContent());

        verify(categoryService).deleteCategory(1L);
    }
}
