package com.listing.internal.ListingAdminReview.web.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// AdminListingDecisionRequest
// POST /api/v1/admin/listings/{id}/decision
// Request: قرار الـ admin
// (decision, reason, adminNotes)
public record AdminListingDecisionRequest(

@NotBlank(message = "Decision is required")
String decision,

@Size(max = 255,message = "Reason must not exceed 255 characters")
String reason,

String adminNotes
) {
}
