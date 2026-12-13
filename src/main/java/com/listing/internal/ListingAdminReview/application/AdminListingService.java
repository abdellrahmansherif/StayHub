package com.listing.internal.ListingAdminReview.application;

import com.listing.internal.ListingAdminReview.domain.ListingReview;
import com.listing.internal.ListingAdminReview.domain.ListingReviewDecision;
import com.listing.internal.ListingAdminReview.exception.InvalidListingStatusFilterException;
import com.listing.internal.ListingAdminReview.exception.InvalidReviewDecisionException;
import com.listing.internal.ListingAdminReview.exception.ListingNotPendingReviewException;
import com.listing.internal.ListingAdminReview.persistence.AdminListingRepository;
import com.listing.internal.ListingAdminReview.persistence.ListingPolicyRepository;
import com.listing.internal.ListingAdminReview.persistence.ListingReviewRepository;
import com.listing.internal.ListingAdminReview.web.Dto.AdminListingDecisionRequest;
import com.listing.internal.ListingAdminReview.web.Dto.AdminListingDecisionResponse;
import com.listing.internal.ListingAdminReview.web.Dto.AdminListingDetailsResponse;
import com.listing.internal.ListingAdminReview.web.Dto.AdminListingSummaryResponse;
import com.listing.internal.domain.*;
import com.listing.internal.exception.*;
import com.listing.internal.persistence.*;

import com.listing.internal.web.ListingDto.ListingDto;
import com.listing.internal.web.ListingDto.ListingImageResponse;
import com.location.api.LocationFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.apache.hc.client5.http.utils.DateUtils.toInstant;

@Service
@RequiredArgsConstructor
public class AdminListingService {

                     // ===== Dependencies =====

    // listings         -> قراءة الـ listings (ومعاها lock وقت القرار)
    private final AdminListingRepository listings;
    // reviews          -> حفظ قرارات المراجعة
    private final ListingReviewRepository reviews;
    // policies         -> قراءة سياسات الـ listing
    private final ListingPolicyRepository policies;
    // locations        -> قراءة مكان الـ listing
    private final ListingLocationRepository locations;
    // listingAmenities -> قراءة المميزات
    private final ListingAmenityRepository listingAmenities;
    // pricing         -> قراءة السعر والتأمين
    private final ListingPricingRepository pricing;
    // images           -> قراءة الصور
    private final ListingImageRepository images;
    // locationFacade   -> جلب اسم المنطقة والمحافظة
    private final LocationFacade locationFacade;


                 //Function Needed

// from localDate to UTC --> الفايدة انه هيوحد الوقت مهما كنت فاي مكان فالعالم مش حسب تخزين الوقت بتاع بلدك
private static Instant toInstant(LocalDateTime value) {
    return value==null ? null : value.toInstant(ZoneOffset.UTC);
}

// تشيل المسافات الزيادة، والنص الفاضي يبقى null
//cleanCode

private static String clean(String value) {
    return value == null || value.isBlank() ? null : value.trim();
}


    // تحول نص الحالة لـ enum، ولو غلط ترجع 400
    private ListingStatus parseStatus(String value) {
        try {
            return ListingStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidListingStatusFilterException(value);
        }
    }

    // تحول نص الحالة لـ enum، ولو غلط ترجع 400
private ListingReviewDecision parseDecision(String value) {
    try {
        return ListingReviewDecision.valueOf(value.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
        throw new InvalidReviewDecisionException(
                "decision must be APPROVED, REJECTED or NEEDS_CHANGES");
    }
}

private ListingDto.LocationResponse toLocation(ListingLocation location) {
   // var بتجيب نوع المتغير ده تلقائيا بديلا areaDetailsResponse
    var area =
            locationFacade.getAreaDetails(location.getAreaId());
    return new ListingDto.LocationResponse(
            new ListingDto.GovernorateResponse(area.governorateId(), area.governorateName()),
            new ListingDto.AreaResponse(area.id(), area.name()),
            location.getLatitude(),
            location.getLongitude());
}

                           // Service Main Functions

// بترجع قايمة مختصرة بالـ listings حسب الحالة،
// مترتبة من الأقدم إرسالاً للأحدث
    // byDefault --> read&write
    @Transactional(readOnly = true)

    public List<AdminListingSummaryResponse> list(String status) {
        return listings.findAllByStatusOrderBySubmittedAtAsc(parseStatus(status))
                .stream()
                .map(l -> new AdminListingSummaryResponse(
                        l.getId(),
                        l.getHostId(),
                        l.getTitle(),
                        l.getCategory() == null ? null : l.getCategory().getName(),
                        l.getStatus(),
                        images.findFirstByListingIdOrderBySortOrderAsc(l.getId())
                                .map(ListingImage::getUrl)
                                .orElse(null),
                        toInstant(l.getSubmittedAt())))
                .toList();
    }


   // بجيب كل تفاصيل ال listings
    @Transactional(readOnly = true)
    public AdminListingDetailsResponse get(Long id) {
        Listing l = listings.findById(id)
                .orElseThrow(() -> new ListingNotFoundException(id));
        return AdminListingDetailsResponse.builder()
                .id(l.getId())
                .hostId(l.getHostId())
                .status(l.getStatus())
                .title(l.getTitle())
                .description(l.getDescription())
                .category(l.getCategory() == null ? null : new ListingDto.CategoryResponse(
                        l.getCategory().getId(), l.getCategory().getName()))
                .maxGuests(l.getMaxGuests())
                .bedrooms(l.getBedrooms())
                .beds(l.getBeds())
                .bathrooms(l.getBathrooms())
                .location(locations.findByListingId(id).map(this::toLocation).orElse(null))
                .amenities(listingAmenities.findAllByListingId(id).stream()
                        .map(a -> new ListingDto.AmenityResponse(
                                a.getAmenity().getId(),
                                a.getAmenity().getName(),
                                a.getAmenity().getIcon()))
                        .toList())
                .photos(images.findAllByListingIdOrderBySortOrderAsc(id).stream()
                        .map(i -> new ListingImageResponse(
                                i.getId(), i.getUrl(), i.getSortOrder(), i.isCover()))
                        .toList())
                .pricing(pricing.findByListingId(id)
                        .map(p -> new ListingDto.PricingResponse(
                                p.getNightlyPrice(), p.getSecurityDeposit()))
                        .orElse(null))
                .policies(policies.findByListingId(id)
                        .map(p -> new ListingDto.PoliciesResponse(
                                p.getCheckIn(),
                                p.getCheckOut(),
                                p.getInstructions(),
                                p.getCancellationAllowed(),
                                p.getFreeCancellationHours(),
                                p.getRefundPercentage()))
                        .orElse(null))
                .createdAt(toInstant(l.getCreatedAt()))
                .updatedAt(toInstant(l.getUpdatedAt()))
                .submittedAt(toInstant(l.getSubmittedAt()))
                .publishedAt(toInstant(l.getPublishedAt()))
                .build();
    }

    // ===== decide =====

// 1. تتأكد إن القرار صحيح

// الـ decision جاي كنص فبنحوله لـ enum
// المقبول: APPROVED, REJECTED, NEEDS_CHANGES
// أي قيمة تانية ترجع 400

// 2. reason مطلوب مع REJECTED و NEEDS_CHANGES
// عشان الـ host يعرف السبب
// ومع APPROVED مش مطلوب

// 3. adminNotes مطلوبة مع NEEDS_CHANGES
// عشان الـ host يعرف يعدل إيه بالظبط
// مثال: ارفع صور أوضح للمطبخ

// 4. تقفل الـ listing (PESSIMISTIC_WRITE)
// عشان لو 2 admins قرروا في نفس اللحظة
// التاني يستنى لحد ما الأول يخلص
// ولو الـ listing مش موجود ترجع 404

// 5. تتأكد إن حالته PENDING_REVIEW
// مينفعش قرار على DRAFT أو listing اتراجع قبل كده
// وإلا ترجع 409

// 6. تغير الحالة
// APPROVED      -> PUBLISHED وتسجل publishedAt
// REJECTED      -> REJECTED
// NEEDS_CHANGES -> NEEDS_CHANGES والـ host يعدل ويبعت تاني

    // 7. تحفظ القرار في listing_reviews
// (الـ listing، الـ admin، القرار، السبب، الملاحظات، الوقت)
// @Transactional: تغيير الحالة وحفظ القرار بيتنفذوا مع بعض
// ولو واحد فشل الاتنين بيتلغوا
    @Transactional
    public AdminListingDecisionResponse decide(UUID adminId, Long id,
                                               AdminListingDecisionRequest request) {
        ListingReviewDecision decision = parseDecision(request.decision());
        String reason = clean(request.reason());
        String notes = clean(request.adminNotes());

        if (decision != ListingReviewDecision.APPROVED && reason == null) {
            throw new InvalidReviewDecisionException("reason is required when decision is " + decision);
        }
        if (decision == ListingReviewDecision.NEEDS_CHANGES && notes == null) {
            throw new InvalidReviewDecisionException("adminNotes is required when decision is NEEDS_CHANGES");
        }

        Listing listing = listings.findForReviewById(id)
                .orElseThrow(() -> new ListingNotFoundException(id));

        if (listing.getStatus() != ListingStatus.PENDING_REVIEW) {
            throw new ListingNotPendingReviewException();
        }

        Instant now = Instant.now();
        LocalDateTime nowUtc = LocalDateTime.ofInstant(now, ZoneOffset.UTC);

        listing.setStatus(switch (decision) {
            case APPROVED -> ListingStatus.PUBLISHED;
            case REJECTED -> ListingStatus.REJECTED;
            case NEEDS_CHANGES -> ListingStatus.NEEDS_CHANGES;
        });
        if (decision == ListingReviewDecision.APPROVED) {
            listing.setPublishedAt(nowUtc);
        }
        listing.setUpdatedAt(nowUtc);

        reviews.save(ListingReview.builder()
                .listing(listing)
                .adminID(adminId)
                .decision(decision)
                .reason(reason)
                .adminNotes(notes)
                .reviewedAt(now)
                .build());

        return new AdminListingDecisionResponse(listing.getId(), decision, listing.getStatus(), now);
    }



}
