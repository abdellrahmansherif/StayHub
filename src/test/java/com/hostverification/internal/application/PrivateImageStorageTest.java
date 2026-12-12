package com.hostverification.internal.application;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.common.exception.BadRequestException;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrivateImageStorageTest {

    @Mock
    private Cloudinary cloudinary;

    @InjectMocks
    private PrivateImageStorage storage;

    private final UUID verificationId = UUID.randomUUID();

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("uploads authenticated image and returns key with format")
        void savesSuccessfully() throws IOException {
            Uploader uploader = mock(Uploader.class);
            MockMultipartFile file = new MockMultipartFile("id_front", "id.jpg", "image/jpeg", new byte[]{1, 2, 3});
            String expectedPublicId = "stayhub/host-verifications/" + verificationId + "/id_front";

            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.upload(any(byte[].class), anyMap()))
                    .thenReturn(Map.of("public_id", expectedPublicId, "format", "jpg"));

            String key = storage.save(verificationId, "id_front", "jpg", file);

            assertThat(key).isEqualTo(expectedPublicId + ".jpg");
        }

        @Test
        @DisplayName("throws BadRequestException when file is empty")
        void throwsWhenEmpty() {
            MockMultipartFile empty = new MockMultipartFile("id_front", "id.jpg", "image/jpeg", new byte[0]);

            assertThatThrownBy(() -> storage.save(verificationId, "id_front", "jpg", empty))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessage("Image is required");
        }

        @Test
        @DisplayName("throws BadRequestException when file exceeds 5 MB")
        void throwsWhenTooLarge() {
            byte[] oversized = new byte[5 * 1024 * 1024 + 1];
            MockMultipartFile file = new MockMultipartFile("id_front", "id.jpg", "image/jpeg", oversized);

            assertThatThrownBy(() -> storage.save(verificationId, "id_front", "jpg", file))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessage("Image must not exceed 5 MB");
        }

        @Test
        @DisplayName("throws BadRequestException for unsupported extension")
        void throwsForUnsupportedExtension() {
            MockMultipartFile file = new MockMultipartFile("id_front", "id.gif", "image/gif", new byte[]{1, 2});

            assertThatThrownBy(() -> storage.save(verificationId, "id_front", "gif", file))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessage("Only JPG and PNG are supported");
        }

        @Test
        @DisplayName("throws IllegalStateException when upload response is incomplete")
        void throwsWhenResponseIncomplete() throws IOException {
            Uploader uploader = mock(Uploader.class);
            MockMultipartFile file = new MockMultipartFile("id_front", "id.png", "image/png", new byte[]{1, 2});

            when(cloudinary.uploader()).thenReturn(uploader);
            when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of("public_id", "abc"));

            assertThatThrownBy(() -> storage.save(verificationId, "id_front", "png", file))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Invalid Cloudinary upload response");
        }
    }

    @Nested
    @DisplayName("urlFor()")
    class UrlFor {

        @Test
        @DisplayName("returns null when key is null or blank")
        void returnsNullForBlankKey() {
            assertThat(storage.urlFor(null)).isNull();
            assertThat(storage.urlFor("   ")).isNull();
        }

        @Test
        @DisplayName("throws IllegalArgumentException when key has no extension")
        void throwsWhenKeyInvalid() {
            assertThatThrownBy(() -> storage.urlFor("invalid-key-without-dot"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Invalid Cloudinary image key");
        }

        @Test
        @DisplayName("generates private download URL for valid key")
        void generatesPrivateUrl() throws Exception {
            when(cloudinary.privateDownload(eq("stayhub/host-verifications/1/id_front"), eq("jpg"), anyMap()))
                    .thenReturn("https://res.cloudinary.com/private/signed-url");

            String url = storage.urlFor("stayhub/host-verifications/1/id_front.jpg");

            assertThat(url).isEqualTo("https://res.cloudinary.com/private/signed-url");
        }

        @Test
        @DisplayName("wraps Cloudinary exception in IllegalStateException")
        void wrapsException() throws Exception {
            when(cloudinary.privateDownload(any(), any(), anyMap()))
                    .thenThrow(new RuntimeException("signing failed"));

            assertThatThrownBy(() -> storage.urlFor("folder/img.png"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Failed to generate image URL");
        }
    }

    @Nested
    @DisplayName("delete()")
    class Delete {

        @Test
        @DisplayName("does nothing when key is null or blank")
        void ignoresBlankKey() {
            assertThatCode(() -> storage.delete(null)).doesNotThrowAnyException();
            assertThatCode(() -> storage.delete("  ")).doesNotThrowAnyException();
            verifyNoInteractions(cloudinary);
        }

        @Test
        @DisplayName("throws IllegalArgumentException when key has no extension")
        void throwsWhenKeyInvalid() {
            assertThatThrownBy(() -> storage.delete("no-extension"))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("destroys authenticated image by publicId")
        void deletesSuccessfully() throws IOException {
            Uploader uploader = mock(Uploader.class);
            when(cloudinary.uploader()).thenReturn(uploader);

            storage.delete("stayhub/host-verifications/1/id_front.jpg");

            verify(uploader).destroy(eq("stayhub/host-verifications/1/id_front"), anyMap());
        }
    }
}
