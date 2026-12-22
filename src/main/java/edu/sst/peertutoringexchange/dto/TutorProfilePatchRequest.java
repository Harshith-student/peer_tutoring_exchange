package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for partially updating a tutor profile.
 * Null fields (omitted or explicit null) preserve existing values.
 */
public record TutorProfilePatchRequest(
        @Size(max = 120, message = "Name must be at most 120 characters")
        String name,

        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email must be at most 255 characters")
        String email,

        @Size(max = 2000, message = "Bio must be at most 2000 characters")
        String bio,

        List<@Size(max = 50, message = "Each tag must be at most 50 characters") String> tags
) {
}
