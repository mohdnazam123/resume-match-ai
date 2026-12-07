package com.jobfit_ai_backend.service;

import com.jobfit_ai_backend.api.MatchRequest;
import com.jobfit_ai_backend.api.MatchRequest.SkillInput;
import com.jobfit_ai_backend.api.MatchResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchServiceTest {

    private final MatchService service = new MatchService();

    private MatchRequest request(String candidate, String company, List<String> jdSkills) {
        return new MatchRequest(
                candidate,
                List.of(new SkillInput("java", 4), new SkillInput("spring", 3), new SkillInput("mysql", 3)),
                "Java Developer",
                company,
                jdSkills);
    }

    @Test
    void halfMatch() {
        MatchResponse response = service.match(
                request("Monaz", "TCS", List.of("java", "spring", "docker", "kafka")));

        assertEquals(List.of("java", "spring"), response.matched());
        assertEquals(List.of("docker", "kafka"), response.missing());
        assertEquals(List.of("mysql"), response.extra());
        assertEquals(50.0, response.matchPercentage(), 0.001);
        assertEquals("java", response.strongestSkill());
    }

    @Test
    void noMatchHasNoStrongestSkill() {
        MatchResponse response = service.match(request("Monaz", "TCS", List.of("python")));

        assertEquals(0.0, response.matchPercentage(), 0.001);
        assertNull(response.strongestSkill());
    }

    @Test
    void missingCompanyIsAllowed() {
        assertDoesNotThrow(() -> service.match(request("Monaz", null, List.of("java"))));
    }

    @Test
    void nullSkillListsAreTreatedAsEmpty() {
        MatchResponse response = service.match(new MatchRequest("Monaz", null, "Dev", null, null));

        assertTrue(response.matched().isEmpty());
        assertEquals(0.0, response.matchPercentage(), 0.001);
    }

    @Test
    void blankCandidateNameThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> service.match(request("  ", "TCS", List.of("java"))));
    }

    @Test
    void invalidSkillLevelThrows() {
        MatchRequest bad = new MatchRequest("Monaz", List.of(new SkillInput("java", 9)),
                "Dev", "TCS", List.of("java"));
        assertThrows(IllegalArgumentException.class, () -> service.match(bad));
    }
}