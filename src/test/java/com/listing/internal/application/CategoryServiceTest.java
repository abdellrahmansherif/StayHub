package com.listing.internal.application;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.listing.internal.domain.Category;
import com.listing.internal.exception.*;
import com.listing.internal.persistence.CategoryRepository;
import com.listing.internal.web.categoriesDto.CategoryRequestDTO;
import com.listing.internal.web.categoriesDto.CategoryResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;
    @Mock private Cloudinary cloudinary;

    @InjectMocks
    private CategoryService categoryService;

    private static MockMultipartFile imageFile() {
        return new MockMultipartFile("image", "cat.png", "image/png", new byte[]{1, 2, 3});
    }

    @Nested
    @DisplayName("createCategory()")
    class CreateCategory {

        @Test
        @DisplayName("uploads image, saves trimmed category, and returns DTO")
        void createsCategory() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(categoryRepository.existsByName("Villas")).thenReturn(false);
            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.upload(any(byte[].class), anyMap()))
                    .thenReturn(Map.of("secure_url", "https://cdn/villas.png"));
            when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> {
                Category c = inv.getArgument(0);
                c.setId(7L);
                return c;
            });

            CategoryResponseDTO result = categoryService.createCategory(
                    new CategoryRequestDTO("  Villas  ", imageFile())
            );

            assertThat(result.getId()).isEqualTo(7L);
            assertThat(result.getName()).isEqualTo("Villas");
            assertThat(result.getImageUrl()).isEqualTo("https://cdn/villas.png");
        }

        @Test
        @DisplayName("throws CategoryNameRequiredException when name is blank")
        void throwsWhenNameBlank() {
            assertThatThrownBy(() -> categoryService.createCategory(
                    new CategoryRequestDTO("   ", imageFile())))
                    .isInstanceOf(CategoryNameRequiredException.class);
        }

        @Test
        @DisplayName("throws CategoryAlreadyExistsException when name already exists")
        void throwsWhenDuplicateName() {
            when(categoryRepository.existsByName("Villas")).thenReturn(true);

            assertThatThrownBy(() -> categoryService.createCategory(
                    new CategoryRequestDTO("Villas", imageFile())))
                    .isInstanceOf(CategoryAlreadyExistsException.class);
        }

        @Test
        @DisplayName("throws CategoryImageRequiredException when image is empty")
        void throwsWhenImageEmpty() {
            when(categoryRepository.existsByName("Villas")).thenReturn(false);
            MockMultipartFile empty = new MockMultipartFile("image", "cat.png", "image/png", new byte[0]);

            assertThatThrownBy(() -> categoryService.createCategory(
                    new CategoryRequestDTO("Villas", empty)))
                    .isInstanceOf(CategoryImageRequiredException.class);
        }

        @Test
        @DisplayName("throws InvalidCategoryImageException when content type is not an image")
        void throwsWhenNotImage() {
            when(categoryRepository.existsByName("Villas")).thenReturn(false);
            MockMultipartFile txt = new MockMultipartFile("image", "cat.txt", "text/plain", new byte[]{1, 2});

            assertThatThrownBy(() -> categoryService.createCategory(
                    new CategoryRequestDTO("Villas", txt)))
                    .isInstanceOf(InvalidCategoryImageException.class);
        }

        @Test
        @DisplayName("throws CategoryImageUrlMissingException when Cloudinary omits secure_url")
        void throwsWhenSecureUrlMissing() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(categoryRepository.existsByName("Villas")).thenReturn(false);
            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of());

            assertThatThrownBy(() -> categoryService.createCategory(
                    new CategoryRequestDTO("Villas", imageFile())))
                    .isInstanceOf(CategoryImageUrlMissingException.class);
        }

        @Test
        @DisplayName("throws CategoryImageUploadFailedException when Cloudinary throws IOException")
        void throwsWhenUploadFails() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(categoryRepository.existsByName("Villas")).thenReturn(false);
            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("network error"));

            assertThatThrownBy(() -> categoryService.createCategory(
                    new CategoryRequestDTO("Villas", imageFile())))
                    .isInstanceOf(CategoryImageUploadFailedException.class);
        }
    }

    @Nested
    @DisplayName("getAllCategories()")
    class GetAllCategories {

        @Test
        @DisplayName("returns mapped list of categories")
        void returnsAll() {
            when(categoryRepository.findAll()).thenReturn(List.of(
                    Category.builder().id(1L).name("Villas").imageUrl("u1").build(),
                    Category.builder().id(2L).name("Cabins").imageUrl("u2").build()
            ));

            List<CategoryResponseDTO> result = categoryService.getAllCategories();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getName()).isEqualTo("Villas");
            assertThat(result.get(1).getName()).isEqualTo("Cabins");
        }
    }

    @Nested
    @DisplayName("getCategoryById()")
    class GetCategoryById {

        @Test
        @DisplayName("returns category when found")
        void returnsCategory() {
            when(categoryRepository.findById(1L))
                    .thenReturn(Optional.of(Category.builder().id(1L).name("Villas").imageUrl("u1").build()));

            CategoryResponseDTO result = categoryService.getCategoryById(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Villas");
        }

        @Test
        @DisplayName("throws EntityNotFoundException when not found")
        void throwsWhenNotFound() {
            when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.getCategoryById(99L))
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }

    @Test
    @DisplayName("deleteCategory() delegates to repository")
    void deleteCategory() {
        categoryService.deleteCategory(3L);

        verify(categoryRepository).deleteById(3L);
    }
}
