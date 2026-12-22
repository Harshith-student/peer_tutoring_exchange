package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic and DTO mapping for tutoring offers.
 */
@Service
public class TutoringOfferService {

    private final TutoringOfferRepository tutoringOfferRepository;
    private final TutorProfileRepository tutorProfileRepository;

    public TutoringOfferService(
            TutoringOfferRepository tutoringOfferRepository,
            TutorProfileRepository tutorProfileRepository) {
        this.tutoringOfferRepository = tutoringOfferRepository;
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        String title = ServiceSupport.requireNonBlank(request.title(), "title");
        String description = ServiceSupport.requireNonBlank(request.description(), "description");
        List<String> tags = ServiceSupport.normalizeTags(request.tags());
        TutorProfile owner = getOwnerOrThrow(request.ownerId());

        TutoringOffer saved = tutoringOfferRepository.save(new TutoringOffer(title, description, tags, owner));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return tutoringOfferRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(getOfferOrThrow(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOfferOrThrow(id);

        String title = ServiceSupport.requireNonBlank(request.title(), "title");
        String description = ServiceSupport.requireNonBlank(request.description(), "description");
        List<String> tags = ServiceSupport.normalizeTags(request.tags());
        TutorProfile owner = getOwnerOrThrow(request.ownerId());

        offer.setTitle(title);
        offer.setDescription(description);
        offer.setTags(tags);
        offer.setOwner(owner);

        return toResponse(tutoringOfferRepository.save(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOfferOrThrow(id);

        if (request.title() != null) {
            offer.setTitle(ServiceSupport.requireNonBlank(request.title(), "title"));
        }
        if (request.description() != null) {
            offer.setDescription(ServiceSupport.requireNonBlank(request.description(), "description"));
        }
        if (request.tags() != null) {
            offer.setTags(ServiceSupport.normalizeTags(request.tags()));
        }
        if (request.ownerId() != null) {
            offer.setOwner(getOwnerOrThrow(request.ownerId()));
        }

        return toResponse(tutoringOfferRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        String normalizedTag = ServiceSupport.requireNonBlank(tag, "tag");
        return tutoringOfferRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        if (!tutorProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found: " + ownerId);
        }
        return tutoringOfferRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TutoringOffer getOfferOrThrow(Long id) {
        return tutoringOfferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutoring offer not found: " + id));
    }

    private TutorProfile getOwnerOrThrow(Long ownerId) {
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutor profile not found: " + ownerId));
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        TutorProfile owner = offer.getOwner();
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                List.copyOf(offer.getTags()),
                owner.getId(),
                owner.getName()
        );
    }
}
