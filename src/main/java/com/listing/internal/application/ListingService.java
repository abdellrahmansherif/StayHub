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

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListingService {

    private final ListingRepository listingRepository;
    private final LocationFacade locationFacade;
    private final CurrentUserFacade currentUserFacade;
    private final CategoryRepository categoryRepository;
    private final ListingLocationRepository listingLocationRepository;
    private final AmenityRepository amenityRepository;
    private final ListingAmenityRepository listingAmenityRepository;
    private final ListingPricingRepository listingPricingRepository;
    private final ListingImageRepository listingImageRepository;


    // ================= CREATE DRAFT =================

    @Transactional
    public CreateListingResponse createDraft() {

        UUID hostId = currentUserFacade.getCurrentUserId();

        Listing listing = Listing.builder()
                .hostId(hostId)
                .status(ListingStatus.DRAFT)
                .createdAt(LocalDateTime.now(ZoneOffset.UTC))
                .updatedAt(LocalDateTime.now(ZoneOffset.UTC))
                .build();

        Listing savedListing = listingRepository.save(listing);

        return new CreateListingResponse(
                savedListing.getId(),
                savedListing.getStatus().name(),
                savedListing.getCreatedAt()
        );
    }


    // ================= SET DETAILS =================

    @Transactional
    public ListingResponse setDetails(
            UpdateListingDetailsRequest request,
            Long id
    ) {

        Listing listing = getEditableListing(id);

        validateDetails(request);

        if (request.categoryId() != null) {

            Category category = categoryRepository
                    .findById(request.categoryId())
                    .orElseThrow(CategoryNotFoundException::new);

            listing.setCategory(category);
        }

        if (request.title() != null)
            listing.setTitle(request.title());

        if (request.description() != null)
            listing.setDescription(request.description());

        if (request.maxGuests() != null)
            listing.setMaxGuests(request.maxGuests());

        if (request.bedrooms() != null)
            listing.setBedrooms(request.bedrooms());

        if (request.beds() != null)
            listing.setBeds(request.beds());

        if (request.bathrooms() != null)
            listing.setBathrooms(request.bathrooms());

        listing.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));

        Listing savedListing = listingRepository.save(listing);

        return toListingResponse(savedListing);
    }


    // ================= SET LOCATION =================

    @Transactional
    public ListingResponse setLocation(
            UpdateListingLocationRequest request,
            Long id
    ) {

        Listing listing = getEditableListing(id);

        validateLocation(request);

        ListingLocation listingLocation = listingLocationRepository
                .findByListingId(id)
                .orElseGet(() -> ListingLocation.builder()
                        .listing(listing)
                        .build());

        listingLocation.setAreaId(request.areaId());
        listingLocation.setLatitude(request.latitude());
        listingLocation.setLongitude(request.longitude());

        listingLocationRepository.save(listingLocation);

        listing.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));

        return toListingResponse(listing);
    }
// ================= LISTING RESPONSE MAPPER =================

    private ListingResponse toListingResponse(Listing listing) {

        ListingLocation location = listingLocationRepository
                .findByListingId(listing.getId())
                .orElse(null);

        return ListingResponse.builder()
                .id(listing.getId())
                .hostId(listing.getHostId())
                .status(listing.getStatus().name())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .category(listing.getCategory() != null
                        ? new ListingDto.CategoryResponse(
                        listing.getCategory().getId(),
                        listing.getCategory().getName()
                )
                        : null)
                .maxGuests(listing.getMaxGuests())
                .bedrooms(listing.getBedrooms())
                .beds(listing.getBeds())
                .bathrooms(listing.getBathrooms())
                .location(toLocationResponse(location))
                .amenities(List.of())
                .photos(List.of())
                .pricing(null)
                .policies(null)
                .createdAt(listing.getCreatedAt())
                .updatedAt(listing.getUpdatedAt())
                .submittedAt(listing.getSubmittedAt())
                .publishedAt(listing.getPublishedAt())
                .build();
    }


    // ================= LOCATION RESPONSE MAPPER =================

    private ListingDto.LocationResponse toLocationResponse(
            ListingLocation location
    ) {

        if (location == null) {
            return null;
        }

        var area = locationFacade.getAreaDetails(
                location.getAreaId()
        );

        return new ListingDto.LocationResponse(
                new ListingDto.GovernorateResponse(
                        area.governorateId(),
                        area.governorateName()
                ),
                new ListingDto.AreaResponse(
                        area.id(),
                        area.name()
                ),
                location.getLatitude(),
                location.getLongitude()
        );
    }

    // ================= COMMON VALIDATION =================

    private Listing getEditableListing(Long id) {

        UUID hostId = currentUserFacade.getCurrentUserId();

        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ListingNotFoundException(id));

        if (!Objects.equals(listing.getHostId(), hostId)) {
            throw new ListingOwnershipException();
        }

        if (listing.getStatus() != ListingStatus.DRAFT &&
                listing.getStatus() != ListingStatus.NEEDS_CHANGES) {

            throw new InvalidListingStatusException();
        }

        return listing;
    }


    // ================= DETAILS VALIDATION =================

    private void validateDetails(
            UpdateListingDetailsRequest request
    ) {

        if (request.title() != null) {

            if (request.title().isBlank()) {
                throw new InvalidListingDetailsException(
                        "Title must not be empty"
                );
            }

            if (request.title().length() > 150) {
                throw new InvalidListingDetailsException(
                        "Title must not exceed 150 characters"
                );
            }
        }

        if (request.description() != null &&
                request.description().isBlank()) {

            throw new InvalidListingDetailsException(
                    "Description must not be empty"
            );
        }

        if (request.maxGuests() != null &&
                request.maxGuests() <= 1) {

            throw new InvalidListingDetailsException(
                    "Maximum guests must be greater than 1"
            );
        }

        if (request.bedrooms() != null &&
                request.bedrooms() <= 1) {

            throw new InvalidListingDetailsException(
                    "Bedrooms must be greater than 1"
            );
        }

        if (request.beds() != null &&
                request.beds() <= 1) {

            throw new InvalidListingDetailsException(
                    "Beds must be greater than 1"
            );
        }

        if (request.bathrooms() != null) {

            BigDecimal bathrooms = request.bathrooms();

            if (bathrooms.compareTo(BigDecimal.ONE) <= 0) {

                throw new InvalidListingDetailsException(
                        "Bathrooms must be greater than 1"
                );
            }

            if (bathrooms.stripTrailingZeros().scale() > 1) {

                throw new InvalidListingDetailsException(
                        "Bathrooms must have at most one decimal place"
                );
            }

            if (bathrooms.compareTo(new BigDecimal("99.9")) > 0) {

                throw new InvalidListingDetailsException(
                        "Bathrooms must not exceed 99.9"
                );
            }
        }
    }


    // ================= LOCATION VALIDATION =================

    private void validateLocation(
            UpdateListingLocationRequest request
    ) {

        if (request.areaId() == null || request.areaId() <= 0) {
            throw new InvalidListingLocationException(
                    "Area ID must be positive"
            );
        }

        if (request.latitude() == null) {
            throw new InvalidListingLocationException(
                    "Latitude is required"
            );
        }

        if (request.longitude() == null) {
            throw new InvalidListingLocationException(
                    "Longitude is required"
            );
        }

        if (request.latitude().compareTo(BigDecimal.valueOf(-90)) < 0 ||
                request.latitude().compareTo(BigDecimal.valueOf(90)) > 0) {

            throw new InvalidListingLocationException(
                    "Latitude must be between -90 and 90"
            );
        }

        if (request.longitude().compareTo(BigDecimal.valueOf(-180)) < 0 ||
                request.longitude().compareTo(BigDecimal.valueOf(180)) > 0) {

            throw new InvalidListingLocationException(
                    "Longitude must be between -180 and 180"
            );
        }

        if (request.latitude().scale() > 7 ||
                request.longitude().scale() > 7) {

            throw new InvalidListingLocationException(
                    "Coordinates must have at most 7 decimal places"
            );
        }

        if (!locationFacade.existsByAreaId(request.areaId())) {
            throw new AreaNotFoundException();
        }
    }


    public List<Amenity> getAmenities() {
        return amenityRepository.findAll();
    }


    public List<ListingAmenitiesResponse> setAmenities(Long id, ListingAmenitiesRequest request) {

        Listing listing = getEditableListing(id);

        List<Amenity> amenities =
                amenityRepository.findAllById(request.amenityIds());


        List<ListingAmenity> listingAmenities = new ArrayList<>();

        for(Amenity a:amenities)
        {
            ListingAmenity listingAmenity = ListingAmenity.builder()
                    .listing(listing)
                    .amenity(a)
                    .build();

            listingAmenities.add(listingAmenity);
        }
        listingAmenityRepository.saveAll(listingAmenities);

        // 5. Return response
        return amenities.stream()
                .map(amenity -> new ListingAmenitiesResponse(
                        amenity.getId(),
                        amenity.getName(),
                        amenity.getIcon()
                ))
                .toList();


        
    }

    public ListingPricingResponse setPricing(@Valid UpdateListingPricingRequest request, Long id) {
        Listing listing=getEditableListing(id);

        ListingPricing listingPricing=listingPricingRepository.findByListingId(id).orElseGet(() -> ListingPricing.builder()
                .listing(listing)
                .build());


        if (request.nightlyPrice() != null) {
            listingPricing.setNightlyPrice(request.nightlyPrice());
        }

        if (request.securityDeposit() != null) {
            listingPricing.setSecurityDeposit(request.securityDeposit());
        }

        ListingPricing savedPricing =
                listingPricingRepository.save(listingPricing);

        return new ListingPricingResponse(
                savedPricing.getNightlyPrice(),
                savedPricing.getSecurityDeposit(),
                "EGP"
        );

    }

    public ListingResponse getListing(Long id) {
        Listing listing=getEditableListing(id);
        ListingLocation listingLocation=listingLocationRepository.findByListingId(id).orElse(null);
        List<ListingAmenity> listingAmenities=listingAmenityRepository.findAllByListingId(id);
        ListingPricing listingPricing=listingPricingRepository.findByListingId(id).orElse(null);
        List<ListingImage> listingImages=listingImageRepository.findAllByListingIdOrderBySortOrderAsc(id);

        ListingPolicy listingPolicy=new ListingPolicy();

        return toListingResponse(
                listing,
                listingLocation,
                listingAmenities,
                listingPricing,
                listingImages,
                listingPolicy
        );
    }

    private ListingResponse toListingResponse(
            Listing listing,
            ListingLocation location,
            List<ListingAmenity> amenities,
            ListingPricing pricing,
            List<ListingImage> images,
            ListingPolicy policy) {

        ListingDto.LocationResponse locationResponse = null;

        if (location != null) {

            var area = locationFacade.getAreaDetails(location.getAreaId());

            locationResponse = new ListingDto.LocationResponse(
                    new ListingDto.GovernorateResponse(
                            area.governorateId(),
                            area.governorateName()
                    ),
                    new ListingDto.AreaResponse(
                            area.id(),
                            area.name()
                    ),
                    location.getLatitude(),
                    location.getLongitude()
            );
        }

        return ListingResponse.builder()

                .id(listing.getId())
                .hostId(listing.getHostId())
                .status(listing.getStatus().name())
                .title(listing.getTitle())
                .description(listing.getDescription())

                .category(listing.getCategory() == null ? null :
                        new ListingDto.CategoryResponse(
                                listing.getCategory().getId(),
                                listing.getCategory().getName()
                        ))

                .maxGuests(listing.getMaxGuests())
                .bedrooms(listing.getBedrooms())
                .beds(listing.getBeds())
                .bathrooms(listing.getBathrooms())

                .location(locationResponse)

                .amenities(amenities.stream()
                        .map(amenity -> new ListingDto.AmenityResponse(
                                amenity.getAmenity().getId(),
                                amenity.getAmenity().getName(),
                                amenity.getAmenity().getIcon()
                        ))
                        .toList())

                .photos(images.stream()
                        .map(image -> new ListingDto.PhotoResponse(
                                image.getId(),
                                image.getUrl(),
                                image.getSortOrder()
                        ))
                        .toList())

                .pricing(pricing == null ? null :
                        new ListingDto.PricingResponse(
                                pricing.getNightlyPrice(),
                                pricing.getSecurityDeposit()
                        ))

                .policies(policy == null ? null :
                        new ListingDto.PoliciesResponse(
                                policy.getCheckIn(),
                                policy.getCheckOut(),
                                policy.getInstructions(),
                                policy.getCancellationAllowed(),
                                policy.getFreeCancellationHours(),
                                policy.getRefundPercentage()
                        ))

                .createdAt(listing.getCreatedAt())
                .updatedAt(listing.getUpdatedAt())
                .submittedAt(listing.getSubmittedAt())
                .publishedAt(listing.getPublishedAt())

                .build();
    }


    public List<ListingSummaryResponse> getMyListings() {

        UUID hostId = currentUserFacade.getCurrentUserId();

        List<Listing> listings = listingRepository
                .findAllByHostIdOrderByUpdatedAtDesc(hostId);

        return listings.stream().map(listing -> {

            String coverImageUrl = listingImageRepository
                    .findFirstByListingIdOrderBySortOrderAsc(listing.getId())
                    .map(ListingImage::getUrl)
                    .orElse(null);

            BigDecimal nightlyPrice = listingPricingRepository
                    .findByListingId(listing.getId())
                    .map(ListingPricing::getNightlyPrice)
                    .orElse(null);

            return new ListingSummaryResponse(
                    listing.getId(),
                    listing.getTitle(),
                    listing.getStatus().name(),
                    coverImageUrl,
                    nightlyPrice,
                    listing.getUpdatedAt()
            );

        }).toList();
    }


    public SubmitListingResponse submitListing(Long id) {

        UUID hostId = currentUserFacade.getCurrentUserId();

        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ListingNotFoundException(id));

        // 1. Check ownership
        if (!hostId.equals(listing.getHostId())) {
            throw new ListingOwnershipException();
        }

        // 2. Check listing status
        if (listing.getStatus() != ListingStatus.DRAFT
                && listing.getStatus() != ListingStatus.NEEDS_CHANGES) {

            throw new InvalidListingStatusException();
        }

        // 3. Validate required information
        List<String> missing = validateRequiredInformation(listing);

        if (!missing.isEmpty()) {
            throw new IncompleteListingException(missing);
        }

        // 4. Update listing status
        Instant submittedAt = Instant.now();

        listing.setStatus(ListingStatus.PENDING_REVIEW);

        listing.setSubmittedAt(
                LocalDateTime.ofInstant(submittedAt, ZoneOffset.UTC)
        );

        // 5. Save listing
        listingRepository.save(listing);

        // 6. Return response
        return new SubmitListingResponse(
                listing.getId(),
                listing.getStatus().name(),
                submittedAt
        );
    }
    private List<String> validateRequiredInformation(Listing listing) {

        List<String> missing = new ArrayList<>();

        Long listingId = listing.getId();

        if (listing.getTitle() == null
                || listing.getTitle().isBlank()) {
            missing.add("title");
        }

        if (listing.getDescription() == null
                || listing.getDescription().isBlank()) {
            missing.add("description");
        }

        if (listing.getCategory() == null) {
            missing.add("category");
        }

        if (listing.getMaxGuests() == null) {
            missing.add("maxGuests");
        }

        if (listing.getBedrooms() == null) {
            missing.add("bedrooms");
        }

        if (listing.getBeds() == null) {
            missing.add("beds");
        }

        if (listing.getBathrooms() == null) {
            missing.add("bathrooms");
        }

        if (!listingLocationRepository.existsByListingId(listingId)) {
            missing.add("location");
        }

        if (!listingImageRepository.existsByListingId(listingId)) {
            missing.add("photos");
        }

        if (!listingPricingRepository.existsByListingId(listingId)) {
            missing.add("pricing");
        }

        return missing;
    }

}