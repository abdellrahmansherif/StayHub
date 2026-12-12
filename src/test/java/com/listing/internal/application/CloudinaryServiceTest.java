package com.listing.internal.application;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.listing.internal.web.ListingDto.CloudinaryImageResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CloudinaryServiceTest {

    @Mock
    private Cloudinary cloudinary;

    @InjectMocks
    private CloudinaryService cloudinaryService;

    @Nested
    @DisplayName("uploadImage()")
    class UploadImage {

        @Test
        @DisplayName("uploads image bytes and returns CloudinaryImageResponse")
        void uploadsSuccessfully() throws IOException {
            Uploader uploader = mock(Uploader.class);
            MockMultipartFile file = new MockMultipartFile("image", "pic.png", "image/png", new byte[]{1, 2, 3});

            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.upload(any(byte[].class), anyMap()))
                    .thenReturn(Map.of(
                            "secure_url", "https://res.cloudinary.com/demo/image/upload/v1/listings/5/uuid.png",
                            "public_id", "listings/5/uuid"
                    ));

            CloudinaryImageResponse response = cloudinaryService.uploadImage(file, 5L);

            assertThat(response.url()).isEqualTo("https://res.cloudinary.com/demo/image/upload/v1/listings/5/uuid.png");
            assertThat(response.publicId()).isEqualTo("listings/5/uuid");
        }

        @Test
        @DisplayName("throws IllegalStateException when upload fails with IOException")
        void throwsOnIOException() throws IOException {
            Uploader uploader = mock(Uploader.class);
            MockMultipartFile file = new MockMultipartFile("image", "pic.png", "image/png", new byte[]{1, 2, 3});

            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("timeout"));

            assertThatThrownBy(() -> cloudinaryService.uploadImage(file, 5L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Failed to upload image to Cloudinary");
        }
    }

    @Nested
    @DisplayName("deleteImage()")
    class DeleteImage {

        @Test
        @DisplayName("succeeds when Cloudinary returns ok")
        void succeedsOnOk() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.destroy(eq("listings/5/uuid"), anyMap())).thenReturn(Map.of("result", "ok"));

            assertThatCode(() -> cloudinaryService.deleteImage("listings/5/uuid"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("succeeds when Cloudinary returns not found")
        void succeedsOnNotFound() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.destroy(eq("listings/5/uuid"), anyMap())).thenReturn(Map.of("result", "not found"));

            assertThatCode(() -> cloudinaryService.deleteImage("listings/5/uuid"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("throws IllegalStateException on unexpected Cloudinary result")
        void throwsOnUnexpectedResult() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.destroy(eq("listings/5/uuid"), anyMap())).thenReturn(Map.of("result", "error"));

            assertThatThrownBy(() -> cloudinaryService.deleteImage("listings/5/uuid"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Failed to delete image from Cloudinary");
        }

        @Test
        @DisplayName("throws IllegalStateException when destroy throws IOException")
        void throwsOnIOException() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.destroy(eq("listings/5/uuid"), anyMap())).thenThrow(new IOException("network"));

            assertThatThrownBy(() -> cloudinaryService.deleteImage("listings/5/uuid"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Failed to delete image from Cloudinary");
        }
    }

    @Nested
    @DisplayName("deleteSafely()")
    class DeleteSafely {

        @Test
        @DisplayName("swallows RuntimeException when deletion fails")
        void swallowsRuntimeException() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.destroy(eq("listings/5/uuid"), anyMap())).thenThrow(new IOException("network"));

            assertThatCode(() -> cloudinaryService.deleteSafely("listings/5/uuid"))
                    .doesNotThrowAnyException();
        }
    }
}
