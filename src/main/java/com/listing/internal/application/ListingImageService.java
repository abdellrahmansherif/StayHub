package com.listing.internal.application;

import com.identity.api.CurrentUserFacade;
import com.listing.internal.domain.Listing;
import com.listing.internal.domain.ListingImage;
import com.listing.internal.domain.ListingStatus;
import com.listing.internal.exception.*;
import com.listing.internal.persistence.ListingImageRepository;
import com.listing.internal.persistence.ListingRepository;
import com.listing.internal.web.ListingDto.CloudinaryImageResponse;
import com.listing.internal.web.ListingDto.ListingImageResponse;
import com.listing.internal.web.ListingDto.UpdateListingImageRequest;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListingImageService {

    private final ListingRepository listingRepository;
    private final ListingImageRepository listingImageRepository;
    private final CurrentUserFacade currentUserFacade;
    private final CloudinaryService cloudinaryService;

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    private static final int MAX_IMAGE_DIMENSION = 6000;


    // ================= UPLOAD IMAGE =================

    @Transactional
    public ListingImageResponse uploadImage(
            Long id,
            MultipartFile image
    ) {

        Listing listing = getEditableListing(id);

        validateImage(image);

        List<ListingImage> images = listingImageRepository
                .findAllByListingIdOrderBySortOrderAsc(id);

        int sortOrder = images.size() + 1;

        CloudinaryImageResponse uploadedImage =
                cloudinaryService.uploadImage(image, id);

        registerUploadRollback(uploadedImage.publicId());

        ListingImage listingImage = ListingImage.builder()
                .listing(listing)
                .url(uploadedImage.url())
                .publicId(uploadedImage.publicId())
                .sortOrder(sortOrder)
                .build();

        ListingImage savedImage =
                listingImageRepository.save(listingImage);

        listing.setUpdatedAt(
                LocalDateTime.now(ZoneOffset.UTC)
        );

        return toImageResponse(savedImage);
    }


    // ================= UPDATE IMAGE =================

    @Transactional
    public List<ListingImageResponse> updateImage(
            Long id,
            Long imageId,
            UpdateListingImageRequest request
    ) {

        Listing listing = getEditableListing(id);

        List<ListingImage> images = new ArrayList<>(
                listingImageRepository
                        .findAllByListingIdOrderBySortOrderAsc(id)
        );

        ListingImage image = findImage(images, imageId);

        validateUpdateImage(request, images.size());

        int newPosition = Boolean.TRUE.equals(request.isCover())
                ? 1
                : request.sortOrder();

        images.remove(image);

        images.add(newPosition - 1, image);

        reorderImages(images);

        listingImageRepository.saveAll(images);

        listing.setUpdatedAt(
                LocalDateTime.now(ZoneOffset.UTC)
        );

        return images.stream()
                .map(this::toImageResponse)
                .toList();
    }


    // ================= DELETE IMAGE =================

    @Transactional
    public void deleteImage(Long id, Long imageId) {

        Listing listing = getEditableListing(id);

        List<ListingImage> images = new ArrayList<>(
                listingImageRepository
                        .findAllByListingIdOrderBySortOrderAsc(id)
        );

        ListingImage image = findImage(images, imageId);

        String publicId = image.getPublicId();

        images.remove(image);

        listingImageRepository.delete(image);

        reorderImages(images);

        listingImageRepository.saveAll(images);

        listing.setUpdatedAt(
                LocalDateTime.now(ZoneOffset.UTC)
        );

        registerImageDeletion(publicId);
    }


    // ================= LISTING VALIDATION =================

    private Listing getEditableListing(Long id) {

        UUID hostId = currentUserFacade.getCurrentUserId();

        Listing listing = listingRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ListingNotFoundException(id)
                );

        if (!Objects.equals(listing.getHostId(), hostId)) {

            throw new ListingOwnershipException();
        }

        if (listing.getStatus() != ListingStatus.DRAFT &&
                listing.getStatus() != ListingStatus.NEEDS_CHANGES) {

            throw new InvalidListingStatusException();
        }

        return listing;
    }


    // ================= IMAGE VALIDATION =================

    private void validateImage(MultipartFile image) {

        if (image == null || image.isEmpty()) {

            throw new InvalidListingImageException(
                    "Image is required"
            );
        }

        if (image.getSize() > MAX_IMAGE_SIZE) {

            throw new InvalidListingImageException(
                    "Image size must not exceed 5 MB"
            );
        }

        try (var input = image.getInputStream();
             ImageInputStream stream =
                     ImageIO.createImageInputStream(input)) {

            if (stream == null) {

                throw new InvalidListingImageException(
                        "Invalid image file"
                );
            }

            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(stream);

            if (!readers.hasNext()) {

                throw new InvalidListingImageException(
                        "Invalid image file"
                );
            }

            ImageReader reader = readers.next();

            try {

                reader.setInput(stream);

                String format = reader.getFormatName();

                if (!format.equalsIgnoreCase("JPEG") &&
                        !format.equalsIgnoreCase("PNG")) {

                    throw new InvalidListingImageException(
                            "Only JPEG and PNG images are allowed"
                    );
                }

                if (reader.getWidth(0) > MAX_IMAGE_DIMENSION ||
                        reader.getHeight(0) > MAX_IMAGE_DIMENSION) {

                    throw new InvalidListingImageException(
                            "Image dimensions must not exceed 6000 pixels"
                    );
                }

                reader.read(0);

            } finally {

                reader.dispose();
            }

        } catch (IOException e) {

            throw new InvalidListingImageException(
                    "Invalid or corrupted image file"
            );
        }
    }


    // ================= UPDATE VALIDATION =================

    private void validateUpdateImage(
            UpdateListingImageRequest request,
            int totalImages
    ) {

        if (request.sortOrder() == null &&
                request.isCover() == null) {

            throw new InvalidListingImageException(
                    "Sort order or isCover must be provided"
            );
        }

        if (request.sortOrder() != null &&
                request.isCover() != null) {

            throw new InvalidListingImageException(
                    "Send either sortOrder or isCover, not both"
            );
        }

        if (Boolean.FALSE.equals(request.isCover())) {

            throw new InvalidListingImageException(
                    "isCover must be true"
            );
        }

        if (request.sortOrder() != null &&
                (request.sortOrder() < 1 ||
                        request.sortOrder() > totalImages)) {

            throw new InvalidListingImageException(
                    "Sort order must be between 1 and " + totalImages
            );
        }
    }


    // ================= FIND IMAGE =================

    private ListingImage findImage(
            List<ListingImage> images,
            Long imageId
    ) {

        return images.stream()
                .filter(image ->
                        Objects.equals(image.getId(), imageId))
                .findFirst()
                .orElseThrow(() ->
                        new ListingImageNotFoundException("Image Not Found")
                );
    }


    // ================= REORDER IMAGES =================

    private void reorderImages(List<ListingImage> images) {

        for (int i = 0; i < images.size(); i++) {

            images.get(i).setSortOrder(i + 1);
        }
    }


    // ================= RESPONSE MAPPER =================

    private ListingImageResponse toImageResponse(
            ListingImage image
    ) {

        return new ListingImageResponse(
                image.getId(),
                image.getUrl(),
                image.getSortOrder(),
                image.isCover()
        );
    }


    // ================= TRANSACTION CLEANUP =================

    private void registerUploadRollback(String publicId) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCompletion(int status) {

                                if (status == STATUS_ROLLED_BACK) {

                                    cloudinaryService
                                            .deleteSafely(publicId);
                                }
                            }
                        }
                );
    }

    private void registerImageDeletion(String publicId) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {

                                cloudinaryService
                                        .deleteSafely(publicId);
                            }
                        }
                );
    }
}