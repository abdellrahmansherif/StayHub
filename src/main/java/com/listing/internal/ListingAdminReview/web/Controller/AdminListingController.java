package com.listing.internal.ListingAdminReview.web.Controller;

import com.identity.api.CurrentUserFacade;
import com.listing.internal.ListingAdminReview.application.AdminListingService;
import com.listing.internal.ListingAdminReview.web.Dto.AdminListingDecisionRequest;
import com.listing.internal.ListingAdminReview.web.Dto.AdminListingDecisionResponse;
import com.listing.internal.ListingAdminReview.web.Dto.AdminListingDetailsResponse;
import com.listing.internal.ListingAdminReview.web.Dto.AdminListingSummaryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/listings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminListingController {

private  final AdminListingService adminListingService;

// بنجيب منه بيانات المستخدم اللي عامل login (من الـ token)
private final CurrentUserFacade currentUserFacade;


//هنا انا شارط عليه ان بشوف ال lists اللي الحالة بتاعتهمPENDING_REVIEW

// @PathVariable -> بجيب id الـ listing من اللينك
// مثال: /api/v1/admin/listings/101 -> id = 101
@GetMapping
public ResponseEntity<List<AdminListingSummaryResponse>> list(
        @RequestParam(defaultValue = "PENDING_REVIEW") String status) {
    return ResponseEntity.ok(adminListingService.list(status));
}


    @GetMapping("/{id}")
    public ResponseEntity<AdminListingDetailsResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(adminListingService.get(id));
    }

    @PostMapping("/{id}/decision")
    public ResponseEntity<AdminListingDecisionResponse> decide(
            @PathVariable Long id,
            @Valid @RequestBody AdminListingDecisionRequest request) {
        return ResponseEntity.ok(adminListingService.decide(currentUserFacade.getCurrentUserId(), id, request));
    }

}
