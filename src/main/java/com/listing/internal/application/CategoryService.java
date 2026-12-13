package com.listing.internal.application;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.listing.internal.domain.Category;
import com.listing.internal.exception.*;
import com.listing.internal.persistence.CategoryRepository;
import com.listing.internal.web.categoriesDto.CategoryRequestDTO;
import com.listing.internal.web.categoriesDto.CategoryResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final Cloudinary cloudinary;

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO request) {

        if (request.getName() == null || request.getName().isBlank()) {
            throw new CategoryNameRequiredException();
        }

        String categoryName = request.getName().trim();

        if (categoryRepository.existsByName(categoryName)) {
            throw new CategoryAlreadyExistsException(categoryName);
        }

        MultipartFile image = request.getImage();

        if (image == null || image.isEmpty()) {
            throw new CategoryImageRequiredException();
        }

        if (image.getContentType() == null ||
                !image.getContentType().toLowerCase().startsWith("image/")) {
            throw new InvalidCategoryImageException();
        }

        try {

            // 4. Upload image to Cloudinary
            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    image.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "stay-hub/categories",
                            "resource_type", "image"
                    )
            );

            // 5. Extract secure image URL
            String imageUrl = (String) uploadResult.get("secure_url");

            if (imageUrl == null || imageUrl.isBlank()) {
                throw new CategoryImageUrlMissingException();
            }

            // 6. Create category entity
            Category category = Category.builder()
                    .name(categoryName)
                    .imageUrl(imageUrl)
                    .build();

            // 7. Save category in database
            Category savedCategory = categoryRepository.save(category);

            // 8. Convert entity to response DTO
            return CategoryResponseDTO.builder()
                    .id(savedCategory.getId())
                    .name(savedCategory.getName())
                    .imageUrl(savedCategory.getImageUrl())
                    .build();

        } catch (IOException e) {

            // 9. Handle Cloudinary upload failure
            throw new CategoryImageUploadFailedException(e);
        }
    }

    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(category -> new CategoryResponseDTO(
                        category.getId(),
                        category.getName(),
                        category.getImageUrl()
                ))
                .toList();

    }

    public CategoryResponseDTO getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .map(category -> new CategoryResponseDTO(
                        category.getId(),
                        category.getName(),
                        category.getImageUrl()
                ))
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
    }


    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
}
