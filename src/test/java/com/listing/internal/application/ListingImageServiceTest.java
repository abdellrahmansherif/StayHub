package com.listing.internal.application;

import com.identity.api.CurrentUserFacade;
import com.listing.internal.domain.Listing;
import com.listing.internal.domain.ListingImage;
import com.listing.internal.domain.ListingStatus;
import com.listing.internal.exception.InvalidListingImageException;
import com.listing.internal.exception.InvalidListingStatusException;
import com.listing.internal.exception.ListingImageNotFoundException;
import com.listing.internal.exception.ListingNotFoundException;
import com.listing.internal.exception.ListingOwnershipException;
import com.listing.internal.persistence.ListingImageRepository;
import com.listing.internal.persistence.ListingRepository;
import com.listing.internal.web.ListingDto.CloudinaryImageResponse;
import com.listing.internal.web.ListingDto.ListingImageResponse;
import com.listing.internal.web.ListingDto.UpdateListingImageRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListingImageServiceTest {

    @Mock private ListingRepository listingRepository;
    @Mock private ListingImageRepository listingImageRepository;
    @Mock private CurrentUserFacade currentUserFacade;
    @Mock private CloudinaryService cloudinaryService;

    @InjectMocks
    private ListingImageService listingImageService;

    private UUID hostId;

    @BeforeEach
    void setUp() {
        hostId = UUID.randomUUID();
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    private Listing draftListing(Long id) {
        return Listing.builder()
                .id(id)
                .hostId(hostId)
                .status(ListingStatus.DRAFT)
                .build();
    }

    private static byte[] validPngBytes() throws IOException {
        BufferedImage img = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    private static byte[] validGifBytes() throws IOException {
        BufferedImage img = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "gif", out);
        return out.toByteArray();
    }

    // =========================================================
    // uploadImage()
    // =========================================================

    @Nested
    @DisplayName("uploadImage()")
    class UploadImage {

        @Test
        @DisplayName("uploads valid PNG, assigns next sortOrder, and registers rollback cleanup")
        void uploadsValidImage() throws IOException {
            Listing listing = draftListing(1L);
            MockMultipartFile file = new MockMultipartFile("image", "photo.png", "image/png", validPngBytes());

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));
            when(listingImageRepository.findAllByListingIdOrderBySortOrderAsc(1L))
                    .thenReturn(List.of(ListingImage.builder().id(10L).sortOrder(1).build()));
            when(cloudinaryService.uploadImage(file, 1L))
                    .thenReturn(new CloudinaryImageResponse("https://cdn/2.png", "listings/1/abc"));
            when(listingImageRepository.save(any(ListingImage.class))).thenAnswer(inv -> {
                ListingImage saved = inv.getArgument(0);
                saved.setId(20L);
                return saved;
            });

            ListingImageResponse response = listingImageService.uploadImage(1L, file);

            assertThat(response.id()).isEqualTo(20L);
            assertThat(response.url()).isEqualTo("https://cdn/2.png");
            assertThat(response.sortOrder()).isEqualTo(2);

            List<TransactionSynchronization> syncs = TransactionSynchronizationManager.getSynchronizations();
            assertThat(syncs).hasSize(1);
            syncs.get(0).afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            verify(cloudinaryService).deleteSafely("listings/1/abc");
        }

        @Test
        @DisplayName("throws InvalidListingImageException when file is empty")
        void throwsWhenEmpty() {
            Listing listing = draftListing(1L);
            MockMultipartFile empty = new MockMultipartFile("image", "empty.png", "image/png", new byte[0]);

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));

            assertThatThrownBy(() -> listingImageService.uploadImage(1L, empty))
                    .isInstanceOf(InvalidListingImageException.class)
                    .hasMessage("Image is required");
        }

        @Test
        @DisplayName("throws InvalidListingImageException when file exceeds 5 MB")
        void throwsWhenTooLarge() {
            Listing listing = draftListing(1L);
            byte[] oversized = new byte[5 * 1024 * 1024 + 1];
            MockMultipartFile file = new MockMultipartFile("image", "big.png", "image/png", oversized);

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));

            assertThatThrownBy(() -> listingImageService.uploadImage(1L, file))
                    .isInstanceOf(InvalidListingImageException.class)
                    .hasMessage("Image size must not exceed 5 MB");
        }

        @Test
        @DisplayName("throws InvalidListingImageException for unsupported format (GIF)")
        void throwsForUnsupportedFormat() throws IOException {
            Listing listing = draftListing(1L);
            MockMultipartFile gif = new MockMultipartFile("image", "anim.gif", "image/gif", validGifBytes());

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));

            assertThatThrownBy(() -> listingImageService.uploadImage(1L, gif))
                    .isInstanceOf(InvalidListingImageException.class)
                    .hasMessage("Only JPEG and PNG images are allowed");
        }

        @Test
        @DisplayName("throws ListingNotFoundException when listing does not exist")
        void throwsWhenListingMissing() throws IOException {
            MockMultipartFile file = new MockMultipartFile("image", "photo.png", "image/png", validPngBytes());
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> listingImageService.uploadImage(99L, file))
                    .isInstanceOf(ListingNotFoundException.class);
        }
    }

    // =========================================================
    // updateImage()
    // =========================================================

    @Nested
    @DisplayName("updateImage()")
    class UpdateImage {

        @Test
        @DisplayName("promotes image to cover (sortOrder 1) and reorders remaining images")
        void promotesToCover() {
            Listing listing = draftListing(1L);
            ListingImage img1 = ListingImage.builder().id(10L).url("u1").sortOrder(1).build();
            ListingImage img2 = ListingImage.builder().id(20L).url("u2").sortOrder(2).build();
            ListingImage img3 = ListingImage.builder().id(30L).url("u3").sortOrder(3).build();

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));
            when(listingImageRepository.findAllByListingIdOrderBySortOrderAsc(1L))
                    .thenReturn(List.of(img1, img2, img3));

            List<ListingImageResponse> result = listingImageService.updateImage(
                    1L, 30L, new UpdateListingImageRequest(null, true)
            );

            verify(listingImageRepository).saveAll(anyList());
            assertThat(result).extracting(ListingImageResponse::id).containsExactly(30L, 10L, 20L);
            assertThat(result).extracting(ListingImageResponse::sortOrder).containsExactly(1, 2, 3);
        }

        @Test
        @DisplayName("moves image to specified sortOrder")
        void movesToSortOrder() {
            Listing listing = draftListing(1L);
            ListingImage img1 = ListingImage.builder().id(10L).url("u1").sortOrder(1).build();
            ListingImage img2 = ListingImage.builder().id(20L).url("u2").sortOrder(2).build();
            ListingImage img3 = ListingImage.builder().id(30L).url("u3").sortOrder(3).build();

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));
            when(listingImageRepository.findAllByListingIdOrderBySortOrderAsc(1L))
                    .thenReturn(List.of(img1, img2, img3));

            List<ListingImageResponse> result = listingImageService.updateImage(
                    1L, 10L, new UpdateListingImageRequest(3, null)
            );

            assertThat(result).extracting(ListingImageResponse::id).containsExactly(20L, 30L, 10L);
            assertThat(result).extracting(ListingImageResponse::sortOrder).containsExactly(1, 2, 3);
        }

        @Test
        @DisplayName("throws ListingImageNotFoundException when imageId does not belong to listing")
        void throwsWhenImageNotFound() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));
            when(listingImageRepository.findAllByListingIdOrderBySortOrderAsc(1L)).thenReturn(List.of());

            assertThatThrownBy(() -> listingImageService.updateImage(
                    1L, 999L, new UpdateListingImageRequest(1, null)))
                    .isInstanceOf(ListingImageNotFoundException.class);
        }

        @Test
        @DisplayName("throws InvalidListingImageException when both sortOrder and isCover are provided")
        void throwsWhenBothProvided() {
            Listing listing = draftListing(1L);
            ListingImage img1 = ListingImage.builder().id(10L).url("u1").sortOrder(1).build();

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));
            when(listingImageRepository.findAllByListingIdOrderBySortOrderAsc(1L)).thenReturn(List.of(img1));

            assertThatThrownBy(() -> listingImageService.updateImage(
                    1L, 10L, new UpdateListingImageRequest(1, true)))
                    .isInstanceOf(InvalidListingImageException.class)
                    .hasMessage("Send either sortOrder or isCover, not both");
        }

        @Test
        @DisplayName("throws InvalidListingImageException when sortOrder is out of bounds")
        void throwsWhenSortOrderOutOfBounds() {
            Listing listing = draftListing(1L);
            ListingImage img1 = ListingImage.builder().id(10L).url("u1").sortOrder(1).build();

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));
            when(listingImageRepository.findAllByListingIdOrderBySortOrderAsc(1L)).thenReturn(List.of(img1));

            assertThatThrownBy(() -> listingImageService.updateImage(
                    1L, 10L, new UpdateListingImageRequest(2, null)))
                    .isInstanceOf(InvalidListingImageException.class)
                    .hasMessage("Sort order must be between 1 and 1");
        }
    }

    // =========================================================
    // deleteImage()
    // =========================================================

    @Nested
    @DisplayName("deleteImage()")
    class DeleteImage {

        @Test
        @DisplayName("deletes image, reorders remaining images, and schedules Cloudinary deletion after commit")
        void deletesAndReorders() {
            Listing listing = draftListing(1L);
            ListingImage img1 = ListingImage.builder().id(10L).publicId("p1").sortOrder(1).build();
            ListingImage img2 = ListingImage.builder().id(20L).publicId("p2").sortOrder(2).build();

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));
            when(listingImageRepository.findAllByListingIdOrderBySortOrderAsc(1L)).thenReturn(List.of(img1, img2));

            listingImageService.deleteImage(1L, 10L);

            verify(listingImageRepository).delete(img1);
            assertThat(img2.getSortOrder()).isEqualTo(1);
            verify(listingImageRepository).saveAll(List.of(img2));

            List<TransactionSynchronization> syncs = TransactionSynchronizationManager.getSynchronizations();
            assertThat(syncs).hasSize(1);
            syncs.get(0).afterCommit();
            verify(cloudinaryService).deleteSafely("p1");
        }

        @Test
        @DisplayName("throws ListingOwnershipException when caller is not the host")
        void throwsWhenNotOwner() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(UUID.randomUUID());
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));

            assertThatThrownBy(() -> listingImageService.deleteImage(1L, 10L))
                    .isInstanceOf(ListingOwnershipException.class);
        }

        @Test
        @DisplayName("throws InvalidListingStatusException when listing is PUBLISHED")
        void throwsWhenPublished() {
            Listing listing = draftListing(1L);
            listing.setStatus(ListingStatus.PUBLISHED);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(listing));

            assertThatThrownBy(() -> listingImageService.deleteImage(1L, 10L))
                    .isInstanceOf(InvalidListingStatusException.class);
        }
    }
}
