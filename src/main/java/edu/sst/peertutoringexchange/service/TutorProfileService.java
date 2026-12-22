package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic and DTO mapping for tutor profiles.
 */
@Service
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String name = ServiceSupport.requireNonBlank(request.name(), "name");
        String email = ServiceSupport.requireNonBlank(request.email(), "email");
        String bio = ServiceSupport.requireNonBlank(request.bio(), "bio");
        List<String> tags = ServiceSupport.normalizeTags(request.tags());

        ensureEmailAvailable(email, null);

        TutorProfile saved = tutorProfileRepository.save(new TutorProfile(name, email, bio, tags));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return tutorProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(getProfileOrThrow(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getProfileOrThrow(id);

        String name = ServiceSupport.requireNonBlank(request.name(), "name");
        String email = ServiceSupport.requireNonBlank(request.email(), "email");
        String bio = ServiceSupport.requireNonBlank(request.bio(), "bio");
        List<String> tags = ServiceSupport.normalizeTags(request.tags());

        ensureEmailAvailable(email, id);

        profile.setName(name);
        profile.setEmail(email);
        profile.setBio(bio);
        profile.setTags(tags);

        return toResponse(tutorProfileRepository.save(profile));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getProfileOrThrow(id);

        if (request.name() != null) {
            profile.setName(ServiceSupport.requireNonBlank(request.name(), "name"));
        }
        if (request.email() != null) {
            String email = ServiceSupport.requireNonBlank(request.email(), "email");
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.bio() != null) {
            profile.setBio(ServiceSupport.requireNonBlank(request.bio(), "bio"));
        }
        if (request.tags() != null) {
            profile.setTags(ServiceSupport.normalizeTags(request.tags()));
        }

        return toResponse(tutorProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        String normalizedTag = ServiceSupport.requireNonBlank(tag, "tag");
        return tutorProfileRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private TutorProfile getProfileOrThrow(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutor profile not found: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        tutorProfileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentProfileId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "A tutor profile with email '" + email + "' already exists");
                });
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                List.copyOf(profile.getTags())
        );
    }
}
