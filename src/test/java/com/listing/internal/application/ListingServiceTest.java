package com.listing.internal.application;

import com.common.exception.InvalidListingDetailsException;
import com.identity.api.CurrentUserFacade;
import com.listing.internal.domain.*;
import com.listing.internal.exception.*;
import com.listing.internal.persistence.*;
import com.listing.internal.web.ListingDto.*;
import com.listing.internal.web.ListingDto.ListingDto.ListingResponse;
import com.location.api.LocationFacade;
import com.location.internal.exception.AreaNotFoundException;
import com.location.internal.web.dto.AreaDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    @Mock private ListingRepository listingRepository;
    @Mock private LocationFacade locationFacade;
    @Mock private CurrentUserFacade currentUserFacade;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ListingLocationRepository listingLocationRepository;
    @Mock private AmenityRepository amenityRepository;
    @Mock private ListingAmenityRepository listingAmenityRepository;
    @Mock private ListingPricingRepository listingPricingRepository;
    @Mock private ListingImageRepository listingImageRepository;

    @InjectMocks
    private ListingService listingService;

    private UUID hostId;
    private UUID otherHostId;

    @BeforeEach
    void setUp() {
        hostId = UUID.randomUUID();
        otherHostId = UUID.randomUUID();
    }

    private Listing draftListing(Long id) {
        return Listing.builder()
                .id(id)
                .hostId(hostId)
                .status(ListingStatus.DRAFT)
                .createdAt(LocalDateTime.of(2026, 1, 1, 10, 0))
                .updatedAt(LocalDateTime.of(2026, 1, 1, 10, 0))
                .build();
    }

    private Listing completeListing(Long id) {
        Category category = Category.builder().id(1L).name("Apartment").imageUrl("https://img/cat.png").build();
        return Listing.builder()
                .id(id)
                .hostId(hostId)
                .status(ListingStatus.DRAFT)
                .title("Cozy Nile View Apartment")
                .description("Spacious apartment overlooking the Nile")
                .category(category)
                .maxGuests(4)
                .bedrooms(2)
                .beds(3)
                .bathrooms(new BigDecimal("2.0"))
                .createdAt(LocalDateTime.of(2026, 1, 1, 10, 0))
                .updatedAt(LocalDateTime.of(2026, 1, 1, 10, 0))
                .build();
    }

    // =========================================================
    // createDraft()
    // =========================================================

    @Nested
    @DisplayName("createDraft()")
    class CreateDraft {

        @Test
        @DisplayName("creates and returns a DRAFT listing for current user")
        void createsDraft() {
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.save(any(Listing.class))).thenAnswer(inv -> {
                Listing l = inv.getArgument(0);
                l.setId(42L);
                return l;
            });

            CreateListingResponse response = listingService.createDraft();

            assertThat(response.id()).isEqualTo(42L);
            assertThat(response.status()).isEqualTo("DRAFT");
            assertThat(response.createdAt()).isNotNull();

            ArgumentCaptor<Listing> captor = ArgumentCaptor.forClass(Listing.class);
            verify(listingRepository).save(captor.capture());
            assertThat(captor.getValue().getHostId()).isEqualTo(hostId);
            assertThat(captor.getValue().getStatus()).isEqualTo(ListingStatus.DRAFT);
        }
    }

    // =========================================================
    // setDetails()
    // =========================================================

    @Nested
    @DisplayName("setDetails()")
    class SetDetails {

        @Test
        @DisplayName("updates all provided details and returns ListingResponse")
        void updatesAllDetails() {
            Listing listing = draftListing(1L);
            Category category = Category.builder().id(5L).name("Villa").build();
            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    "Sunny Villa", "Great place", 5L, 6, 3, 4, new BigDecimal("2.5")
            );

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(categoryRepository.findById(5L)).thenReturn(Optional.of(category));
            when(listingRepository.save(listing)).thenReturn(listing);
            when(listingLocationRepository.findByListingId(1L)).thenReturn(Optional.empty());

            ListingResponse response = listingService.setDetails(request, 1L);

            assertThat(response.title()).isEqualTo("Sunny Villa");
            assertThat(response.description()).isEqualTo("Great place");
            assertThat(response.category().id()).isEqualTo(5L);
            assertThat(response.category().name()).isEqualTo("Villa");
            assertThat(response.maxGuests()).isEqualTo(6);
            assertThat(response.bedrooms()).isEqualTo(3);
            assertThat(response.beds()).isEqualTo(4);
            assertThat(response.bathrooms()).isEqualByComparingTo("2.5");
        }

        @Test
        @DisplayName("allows editing when status is NEEDS_CHANGES")
        void allowsNeedsChangesStatus() {
            Listing listing = draftListing(1L);
            listing.setStatus(ListingStatus.NEEDS_CHANGES);
            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    "Updated Title", null, null, null, null, null, null
            );

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(listingRepository.save(listing)).thenReturn(listing);
            when(listingLocationRepository.findByListingId(1L)).thenReturn(Optional.empty());

            ListingResponse response = listingService.setDetails(request, 1L);

            assertThat(response.title()).isEqualTo("Updated Title");
        }

        @Test
        @DisplayName("throws ListingNotFoundException when listing does not exist")
        void throwsWhenListingNotFound() {
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(99L)).thenReturn(Optional.empty());

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    "Title", null, null, null, null, null, null
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 99L))
                    .isInstanceOf(ListingNotFoundException.class);
        }

        @Test
        @DisplayName("throws ListingOwnershipException when user is not the host")
        void throwsWhenNotOwner() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(otherHostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    "Title", null, null, null, null, null, null
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 1L))
                    .isInstanceOf(ListingOwnershipException.class);
        }

        @Test
        @DisplayName("throws InvalidListingStatusException when listing is PENDING_REVIEW")
        void throwsWhenInvalidStatus() {
            Listing listing = draftListing(1L);
            listing.setStatus(ListingStatus.PENDING_REVIEW);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    "Title", null, null, null, null, null, null
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 1L))
                    .isInstanceOf(InvalidListingStatusException.class);
        }

        @Test
        @DisplayName("throws CategoryNotFoundException when category does not exist")
        void throwsWhenCategoryNotFound() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    null, null, 999L, null, null, null, null
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 1L))
                    .isInstanceOf(CategoryNotFoundException.class);
        }

        @Test
        @DisplayName("throws InvalidListingDetailsException when title is blank")
        void throwsWhenTitleBlank() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    "   ", null, null, null, null, null, null
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 1L))
                    .isInstanceOf(InvalidListingDetailsException.class)
                    .hasMessage("Title must not be empty");
        }

        @Test
        @DisplayName("throws InvalidListingDetailsException when title exceeds 150 chars")
        void throwsWhenTitleTooLong() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    "a".repeat(151), null, null, null, null, null, null
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 1L))
                    .isInstanceOf(InvalidListingDetailsException.class)
                    .hasMessage("Title must not exceed 150 characters");
        }

        @Test
        @DisplayName("throws InvalidListingDetailsException when maxGuests <= 1")
        void throwsWhenMaxGuestsTooLow() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    null, null, null, 1, null, null, null
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 1L))
                    .isInstanceOf(InvalidListingDetailsException.class)
                    .hasMessage("Maximum guests must be greater than 1");
        }

        @Test
        @DisplayName("throws InvalidListingDetailsException when bathrooms has more than 1 decimal place")
        void throwsWhenBathroomsScaleInvalid() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    null, null, null, null, null, null, new BigDecimal("2.25")
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 1L))
                    .isInstanceOf(InvalidListingDetailsException.class)
                    .hasMessage("Bathrooms must have at most one decimal place");
        }

        @Test
        @DisplayName("throws InvalidListingDetailsException when bathrooms exceeds 99.9")
        void throwsWhenBathroomsExceedsMax() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingDetailsRequest request = new UpdateListingDetailsRequest(
                    null, null, null, null, null, null, new BigDecimal("100.0")
            );

            assertThatThrownBy(() -> listingService.setDetails(request, 1L))
                    .isInstanceOf(InvalidListingDetailsException.class)
                    .hasMessage("Bathrooms must not exceed 99.9");
        }
    }

    // =========================================================
    // setLocation()
    // =========================================================

    @Nested
    @DisplayName("setLocation()")
    class SetLocation {

        @Test
        @DisplayName("creates new location when none exists and returns mapped response")
        void createsLocation() {
            Listing listing = draftListing(1L);
            UpdateListingLocationRequest request = new UpdateListingLocationRequest(
                    10L, new BigDecimal("30.0444000"), new BigDecimal("31.2357000")
            );
            AreaDetails areaDetails = new AreaDetails(10L, "Maadi", 1L, "Cairo");

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(locationFacade.existsByAreaId(10L)).thenReturn(true);
            when(listingLocationRepository.findByListingId(1L))
                    .thenReturn(Optional.empty())
                    .thenReturn(Optional.of(ListingLocation.builder()
                            .listing(listing)
                            .areaId(10L)
                            .latitude(request.latitude())
                            .longitude(request.longitude())
                            .build()));
            when(locationFacade.getAreaDetails(10L)).thenReturn(areaDetails);

            ListingResponse response = listingService.setLocation(request, 1L);

            verify(listingLocationRepository).save(any(ListingLocation.class));
            assertThat(response.location()).isNotNull();
            assertThat(response.location().area().name()).isEqualTo("Maadi");
            assertThat(response.location().governorate().name()).isEqualTo("Cairo");
            assertThat(response.location().latitude()).isEqualByComparingTo("30.0444000");
        }

        @Test
        @DisplayName("throws InvalidListingLocationException when areaId is non-positive")
        void throwsWhenAreaIdNonPositive() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingLocationRequest request = new UpdateListingLocationRequest(
                    0L, new BigDecimal("30.0"), new BigDecimal("31.0")
            );

            assertThatThrownBy(() -> listingService.setLocation(request, 1L))
                    .isInstanceOf(InvalidListingLocationException.class)
                    .hasMessage("Area ID must be positive");
        }

        @Test
        @DisplayName("throws InvalidListingLocationException when latitude is out of range")
        void throwsWhenLatitudeOutOfRange() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingLocationRequest request = new UpdateListingLocationRequest(
                    10L, new BigDecimal("91.0"), new BigDecimal("31.0")
            );

            assertThatThrownBy(() -> listingService.setLocation(request, 1L))
                    .isInstanceOf(InvalidListingLocationException.class)
                    .hasMessage("Latitude must be between -90 and 90");
        }

        @Test
        @DisplayName("throws InvalidListingLocationException when coordinates have > 7 decimal places")
        void throwsWhenCoordinatesExceedPrecision() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            UpdateListingLocationRequest request = new UpdateListingLocationRequest(
                    10L, new BigDecimal("30.12345678"), new BigDecimal("31.0")
            );

            assertThatThrownBy(() -> listingService.setLocation(request, 1L))
                    .isInstanceOf(InvalidListingLocationException.class)
                    .hasMessage("Coordinates must have at most 7 decimal places");
        }

        @Test
        @DisplayName("throws AreaNotFoundException when area does not exist")
        void throwsWhenAreaNotFound() {
            Listing listing = draftListing(1L);
            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(locationFacade.existsByAreaId(999L)).thenReturn(false);

            UpdateListingLocationRequest request = new UpdateListingLocationRequest(
                    999L, new BigDecimal("30.0"), new BigDecimal("31.0")
            );

            assertThatThrownBy(() -> listingService.setLocation(request, 1L))
                    .isInstanceOf(AreaNotFoundException.class);
        }
    }

    // =========================================================
    // getAmenities() & setAmenities()
    // =========================================================

    @Nested
    @DisplayName("amenities")
    class Amenities {

        @Test
        @DisplayName("getAmenities() returns all amenities from repository")
        void getAmenitiesReturnsAll() {
            List<Amenity> amenities = List.of(
                    Amenity.builder().id(1L).name("WiFi").icon("wifi").build(),
                    Amenity.builder().id(2L).name("Pool").icon("pool").build()
            );
            when(amenityRepository.findAll()).thenReturn(amenities);

            assertThat(listingService.getAmenities()).hasSize(2).isEqualTo(amenities);
        }

        @Test
        @DisplayName("setAmenities() saves listing amenities and returns mapped responses")
        void setAmenitiesSavesAndMaps() {
            Listing listing = draftListing(1L);
            List<Amenity> amenities = List.of(
                    Amenity.builder().id(1L).name("WiFi").icon("wifi").build(),
                    Amenity.builder().id(2L).name("Pool").icon("pool").build()
            );
            ListingAmenitiesRequest request = new ListingAmenitiesRequest(Set.of(1L, 2L));

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(amenityRepository.findAllById(request.amenityIds())).thenReturn(amenities);

            List<ListingAmenitiesResponse> response = listingService.setAmenities(1L, request);

            verify(listingAmenityRepository).saveAll(anyList());
            assertThat(response).containsExactly(
                    new ListingAmenitiesResponse(1L, "WiFi", "wifi"),
                    new ListingAmenitiesResponse(2L, "Pool", "pool")
            );
        }
    }

    // =========================================================
    // setPricing()
    // =========================================================

    @Nested
    @DisplayName("setPricing()")
    class SetPricing {

        @Test
        @DisplayName("creates pricing when none exists and returns EGP response")
        void createsPricing() {
            Listing listing = draftListing(1L);
            UpdateListingPricingRequest request = new UpdateListingPricingRequest(
                    new BigDecimal("1500.00"), new BigDecimal("500.00")
            );

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(listingPricingRepository.findByListingId(1L)).thenReturn(Optional.empty());
            when(listingPricingRepository.save(any(ListingPricing.class))).thenAnswer(inv -> inv.getArgument(0));

            ListingPricingResponse response = listingService.setPricing(request, 1L);

            assertThat(response.nightlyPrice()).isEqualByComparingTo("1500.00");
            assertThat(response.securityDeposit()).isEqualByComparingTo("500.00");
            assertThat(response.currency()).isEqualTo("EGP");
        }
    }

    // =========================================================
    // getListing()
    // =========================================================

    @Nested
    @DisplayName("getListing()")
    class GetListing {

        @Test
        @DisplayName("aggregates listing details, location, amenities, pricing, and images")
        void returnsFullListing() {
            Listing listing = completeListing(1L);
            ListingLocation location = ListingLocation.builder()
                    .listing(listing).areaId(10L)
                    .latitude(new BigDecimal("30.05")).longitude(new BigDecimal("31.23"))
                    .build();
            Amenity wifi = Amenity.builder().id(1L).name("WiFi").icon("wifi").build();
            ListingAmenity listingAmenity = ListingAmenity.builder().listing(listing).amenity(wifi).build();
            ListingPricing pricing = ListingPricing.builder()
                    .listing(listing)
                    .nightlyPrice(new BigDecimal("1200.00"))
                    .securityDeposit(new BigDecimal("300.00"))
                    .build();
            ListingImage image = ListingImage.builder()
                    .id(100L).listing(listing).url("https://img/1.jpg").sortOrder(1)
                    .build();

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(listingLocationRepository.findByListingId(1L)).thenReturn(Optional.of(location));
            when(listingAmenityRepository.findAllByListingId(1L)).thenReturn(List.of(listingAmenity));
            when(listingPricingRepository.findByListingId(1L)).thenReturn(Optional.of(pricing));
            when(listingImageRepository.findAllByListingIdOrderBySortOrderAsc(1L)).thenReturn(List.of(image));
            when(locationFacade.getAreaDetails(10L)).thenReturn(new AreaDetails(10L, "Maadi", 1L, "Cairo"));

            ListingResponse response = listingService.getListing(1L);

            assertThat(response.id()).isEqualTo(1L);
            assertThat(response.title()).isEqualTo("Cozy Nile View Apartment");
            assertThat(response.location().area().name()).isEqualTo("Maadi");
            assertThat(response.amenities()).containsExactly(new ListingDto.AmenityResponse(1L, "WiFi", "wifi"));
            assertThat(response.photos()).containsExactly(new ListingDto.PhotoResponse(100L, "https://img/1.jpg", 1));
            assertThat(response.pricing().nightlyPrice()).isEqualByComparingTo("1200.00");
        }
    }

    // =========================================================
    // getMyListings()
    // =========================================================

    @Nested
    @DisplayName("getMyListings()")
    class GetMyListings {

        @Test
        @DisplayName("returns summary list with cover image and nightly price when present")
        void returnsSummaries() {
            Listing l1 = completeListing(1L);
            Listing l2 = draftListing(2L);

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findAllByHostIdOrderByUpdatedAtDesc(hostId)).thenReturn(List.of(l1, l2));
            when(listingImageRepository.findFirstByListingIdOrderBySortOrderAsc(1L))
                    .thenReturn(Optional.of(ListingImage.builder().url("https://img/cover.jpg").build()));
            when(listingImageRepository.findFirstByListingIdOrderBySortOrderAsc(2L))
                    .thenReturn(Optional.empty());
            when(listingPricingRepository.findByListingId(1L))
                    .thenReturn(Optional.of(ListingPricing.builder().nightlyPrice(new BigDecimal("950.00")).build()));
            when(listingPricingRepository.findByListingId(2L))
                    .thenReturn(Optional.empty());

            List<ListingSummaryResponse> result = listingService.getMyListings();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).coverImageUrl()).isEqualTo("https://img/cover.jpg");
            assertThat(result.get(0).nightlyPrice()).isEqualByComparingTo("950.00");
            assertThat(result.get(1).coverImageUrl()).isNull();
            assertThat(result.get(1).nightlyPrice()).isNull();
        }
    }

    // =========================================================
    // submitListing()
    // =========================================================

    @Nested
    @DisplayName("submitListing()")
    class SubmitListing {

        @Test
        @DisplayName("transitions complete DRAFT listing to PENDING_REVIEW")
        void submitsCompleteListing() {
            Listing listing = completeListing(1L);

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(listingLocationRepository.existsByListingId(1L)).thenReturn(true);
            when(listingImageRepository.existsByListingId(1L)).thenReturn(true);
            when(listingPricingRepository.existsByListingId(1L)).thenReturn(true);
            when(listingRepository.save(listing)).thenReturn(listing);

            SubmitListingResponse response = listingService.submitListing(1L);

            assertThat(response.id()).isEqualTo(1L);
            assertThat(response.status()).isEqualTo("PENDING_REVIEW");
            assertThat(response.submittedAt()).isNotNull();
            assertThat(listing.getStatus()).isEqualTo(ListingStatus.PENDING_REVIEW);
            verify(listingRepository).save(listing);
        }

        @Test
        @DisplayName("throws IncompleteListingException listing all missing fields when draft is empty")
        void throwsWhenIncomplete() {
            Listing listing = draftListing(1L);

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
            when(listingLocationRepository.existsByListingId(1L)).thenReturn(false);
            when(listingImageRepository.existsByListingId(1L)).thenReturn(false);
            when(listingPricingRepository.existsByListingId(1L)).thenReturn(false);

            assertThatThrownBy(() -> listingService.submitListing(1L))
                    .isInstanceOf(IncompleteListingException.class);

            verify(listingRepository, never()).save(any());
        }

        @Test
        @DisplayName("throws InvalidListingStatusException when already PENDING_REVIEW")
        void throwsWhenAlreadySubmitted() {
            Listing listing = completeListing(1L);
            listing.setStatus(ListingStatus.PENDING_REVIEW);

            when(currentUserFacade.getCurrentUserId()).thenReturn(hostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            assertThatThrownBy(() -> listingService.submitListing(1L))
                    .isInstanceOf(InvalidListingStatusException.class);
        }

        @Test
        @DisplayName("throws ListingOwnershipException when user is not owner")
        void throwsWhenNotOwner() {
            Listing listing = completeListing(1L);

            when(currentUserFacade.getCurrentUserId()).thenReturn(otherHostId);
            when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

            assertThatThrownBy(() -> listingService.submitListing(1L))
                    .isInstanceOf(ListingOwnershipException.class);
        }
    }
}
