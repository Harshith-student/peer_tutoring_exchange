package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for TutorProfile records.
 */
public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    Optional<TutorProfile> findByEmailIgnoreCase(String email);

    @Query("SELECT DISTINCT t FROM TutorProfile t JOIN t.tags tag WHERE LOWER(tag) = LOWER(:tag)")
    List<TutorProfile> findDistinctByTag(@Param("tag") String tag);
}
