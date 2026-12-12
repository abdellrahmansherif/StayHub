package com.listing.internal.application;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.listing.internal.web.ListingDto.CloudinaryImageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryImageResponse uploadImage(
            MultipartFile image,
            Long listingId
    ) {

        String publicId =
                "listings/" + listingId + "/" + UUID.randomUUID();

        try {

            Map<?, ?> result = cloudinary.uploader().upload(
                    image.getBytes(),
                    ObjectUtils.asMap(
                            "public_id", publicId,
                            "resource_type", "image",
                            "overwrite", false
                    )
            );

            return new CloudinaryImageResponse(
                    (String) result.get("secure_url"),
                    (String) result.get("public_id")
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Failed to upload image to Cloudinary", e
            );
        }
    }

    public void deleteImage(String publicId) {

        try {

            Map<?, ?> result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap(
                            "resource_type", "image",
                            "invalidate", true
                    )
            );

            String status = (String) result.get("result");

            if (!"ok".equals(status) &&
                    !"not found".equals(status)) {

                throw new IllegalStateException(
                        "Failed to delete image from Cloudinary"
                );
            }

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Failed to delete image from Cloudinary", e
            );
        }
    }

    public void deleteSafely(String publicId) {

        try {
            deleteImage(publicId);

        } catch (RuntimeException e) {

            log.error(
                    "Failed to delete Cloudinary image: {}",
                    publicId,
                    e
            );
        }
    }
}