package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for replacing the full editable state of a tutor profile.
 */
public record TutorProfileReplaceRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 120, message = "Name must be at most 120 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email must be at most 255 characters")
        String email,

        @NotBlank(message = "Bio is required")
        @Size(max = 2000, message = "Bio must be at most 2000 characters")
        String bio,

        @NotEmpty(message = "At least one subject tag is required")
        List<@NotBlank(message = "Tags must not contain blank values")
                @Size(max = 50, message = "Each tag must be at most 50 characters") String> tags
) {
}
