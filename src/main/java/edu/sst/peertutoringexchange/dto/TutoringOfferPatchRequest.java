package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for partially updating a tutoring offer.
 * Null fields (omitted or explicit null) preserve existing values.
 */
public record TutoringOfferPatchRequest(
        @Size(max = 160, message = "Title must be at most 160 characters")
        String title,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        List<@Size(max = 50, message = "Each tag must be at most 50 characters") String> tags,

        @Positive(message = "Owner ID must be positive")
        Long ownerId
) {
}
