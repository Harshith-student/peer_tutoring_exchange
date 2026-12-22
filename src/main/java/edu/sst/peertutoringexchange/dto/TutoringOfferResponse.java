package edu.sst.peertutoringexchange.dto;

import java.util.List;

/**
 * Response representation of a tutoring offer.
 */
public record TutoringOfferResponse(
        Long id,
        String title,
        String description,
        List<String> tags,
        Long ownerId,
        String ownerName
) {
}
