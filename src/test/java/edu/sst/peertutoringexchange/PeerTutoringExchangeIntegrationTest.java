package edu.sst.peertutoringexchange;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PeerTutoringExchangeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void sampleWalkthroughAndSearchesWorkEndToEnd() throws Exception {
        long ashaId = createProfile(
                "Asha Rao",
                "asha@example.test",
                "Teaches Java to beginners",
                "[\"java\", \"Java\"]"
        );

        long offerId = createListing(
                "Java collections practice",
                "Beginner exercises on lists and maps",
                "[\"collections\"]",
                ashaId
        );

        mockMvc.perform(get("/api/profiles/{id}", ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ashaId))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Java to beginners"))
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0]").value("java"));

        mockMvc.perform(get("/api/listings/{id}", offerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.description").value("Beginner exercises on lists and maps"))
                .andExpect(jsonPath("$.ownerId").value(ashaId))
                .andExpect(jsonPath("$.ownerName").value("Asha Rao"));

        // Mixed-case complete tag search returns distinct matches
        mockMvc.perform(get("/api/profiles/search").param("tag", "JaVa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(ashaId));

        // Partial tag should NOT match complete-tag query
        mockMvc.perform(get("/api/profiles/search").param("tag", "jav"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "CoLlEcTiOnS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(offerId));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(offerId));
    }

    @Test
    void patchPreservesUnspecifiedAndExplicitNullFieldsWhilePutReplacesAll() throws Exception {
        long firstOwnerId = createProfile(
                "Asha Rao",
                "asha.patch@example.test",
                "Original bio",
                "[\"java\"]"
        );
        long secondOwnerId = createProfile(
                "Vikram Sen",
                "vikram.patch@example.test",
                "Algorithms mentor",
                "[\"dsa\"]"
        );
        long offerId = createListing(
                "Java collections practice",
                "Original description",
                "[\"collections\"]",
                firstOwnerId
        );

        // PATCH one field with explicit null on another preserves existing values and ID
        mockMvc.perform(patch("/api/profiles/{id}", firstOwnerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "Updated bio only",
                                  "name": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstOwnerId))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha.patch@example.test"))
                .andExpect(jsonPath("$.bio").value("Updated bio only"))
                .andExpect(jsonPath("$.tags[0]").value("java"));

        // PUT replaces full editable state while keeping the same ID and same email
        mockMvc.perform(put("/api/profiles/{id}", firstOwnerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha R.",
                                  "email": "asha.patch@example.test",
                                  "bio": "Full replacement bio",
                                  "tags": ["java", "spring"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstOwnerId))
                .andExpect(jsonPath("$.name").value("Asha R."))
                .andExpect(jsonPath("$.bio").value("Full replacement bio"))
                .andExpect(jsonPath("$.tags", hasSize(2)));

        // PATCH listing one field + explicit null preserves title, tags, and ownerId
        mockMvc.perform(patch("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Updated description only",
                                  "title": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.description").value("Updated description only"))
                .andExpect(jsonPath("$.ownerId").value(firstOwnerId));

        // PUT listing replaces full editable state including owner
        mockMvc.perform(put("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "DSA & Java collections",
                                  "description": "Intermediate lists, maps, and trees",
                                  "tags": ["dsa", "collections"],
                                  "ownerId": %d
                                }
                                """.formatted(secondOwnerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("DSA & Java collections"))
                .andExpect(jsonPath("$.ownerId").value(secondOwnerId));
    }

    @Test
    void validationMissingRecordsAndDuplicateEmailsReturnExpectedStatusCodes() throws Exception {
        long profileId = createProfile(
                "Asha Rao",
                "unique@example.test",
                "Java tutor",
                "[\"java\"]"
        );
        createProfile(
                "Other Tutor",
                "other@example.test",
                "Python tutor",
                "[\"python\"]"
        );

        // 409 Conflict on duplicate email (case-insensitive) on POST and PATCH
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Clone Tutor",
                                  "email": "UNIQUE@EXAMPLE.TEST",
                                  "bio": "Duplicate",
                                  "tags": ["java"]
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "OTHER@EXAMPLE.TEST"
                                }
                                """))
                .andExpect(status().isConflict());

        // 400 Bad Request on invalid inputs
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "bad-email",
                                  "bio": "Bio",
                                  "tags": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest());

        // 404 Not Found on missing profile, listing, or owner
        mockMvc.perform(get("/api/profiles/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/by-owner/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Orphan offer",
                                  "description": "Missing owner",
                                  "tags": ["java"],
                                  "ownerId": 999999
                                }
                                """))
                .andExpect(status().isNotFound());

        // Existing owner with no listings returns 200 with empty array
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private long createProfile(String name, String email, String bio, String tagsJson) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "email": "%s",
                                  "bio": "%s",
                                  "tags": %s
                                }
                                """.formatted(name, email, bio, tagsJson)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private long createListing(String title, String description, String tagsJson, long ownerId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "description": "%s",
                                  "tags": %s,
                                  "ownerId": %d
                                }
                                """.formatted(title, description, tagsJson, ownerId)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }
}
