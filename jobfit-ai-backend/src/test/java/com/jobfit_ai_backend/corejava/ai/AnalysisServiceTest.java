package com.jobfit_ai_backend.corejava.ai;

import com.jobfit_ai_backend.corejava.exception.InvalidResumeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalysisServiceTest {

    private static final String RESUME = "Java Spring MySQL";
    private static final String JD = "Java Spring Docker Kafka";

    @Mock
    private AiProvider groq;

    @Mock
    private AiProvider gemini;

    private AnalysisService service;

    @BeforeEach
    void setUp() {
        service = new AnalysisService(groq, gemini);
    }

    @Test
    void primarySuccessDoesNotTouchFallback() {
        when(groq.analyze(RESUME, JD)).thenReturn("Add Docker and Kafka");
        when(groq.name()).thenReturn("groq");

        AnalysisResult result = service.analyze(RESUME, JD);

        assertEquals(50.0, result.keywordScore(), 0.001);
        assertEquals("Add Docker and Kafka", result.suggestions());
        assertEquals("groq", result.provider());
        verify(groq).analyze(RESUME, JD);
        verifyNoInteractions(gemini);
    }

    @Test
    void primaryFailureUsesFallback() {
        when(groq.analyze(anyString(), anyString())).thenThrow(new AiProviderException("groq timeout"));
        when(gemini.analyze(RESUME, JD)).thenReturn("Learn Kafka");
        when(gemini.name()).thenReturn("gemini");

        AnalysisResult result = service.analyze(RESUME, JD);

        assertEquals("gemini", result.provider());
        assertEquals("Learn Kafka", result.suggestions());
        assertEquals(50.0, result.keywordScore(), 0.001);
        verify(groq).analyze(RESUME, JD);
        verify(gemini).analyze(RESUME, JD);
    }

    @Test
    void bothProvidersFailingThrowsWithCause() {
        when(groq.analyze(anyString(), anyString())).thenThrow(new AiProviderException("groq down"));
        when(gemini.analyze(anyString(), anyString())).thenThrow(new AiProviderException("gemini down"));

        AiProviderException e = assertThrows(AiProviderException.class,
                () -> service.analyze(RESUME, JD));

        assertEquals("Dono AI providers fail hue", e.getMessage());
        assertEquals("gemini down", e.getCause().getMessage());
    }

    @Test
    void blankResumeIsRejectedBeforeAnyAiCall() {
        assertThrows(InvalidResumeException.class, () -> service.analyze("  ", JD));
        verifyNoInteractions(groq, gemini);
    }

    @Test
    void blankJdIsRejectedBeforeAnyAiCall() {
        assertThrows(IllegalArgumentException.class, () -> service.analyze(RESUME, ""));
        verifyNoInteractions(groq, gemini);
    }

    @Test
    void aiReceivesTheOriginalTexts() {
        when(groq.analyze(anyString(), anyString())).thenReturn("ok");
        when(groq.name()).thenReturn("groq");

        service.analyze(RESUME, JD);

        ArgumentCaptor<String> resumeCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> jdCaptor = ArgumentCaptor.forClass(String.class);
        verify(groq).analyze(resumeCaptor.capture(), jdCaptor.capture());
        verify(gemini, never()).analyze(anyString(), anyString());
        assertEquals(RESUME, resumeCaptor.getValue());
        assertEquals(JD, jdCaptor.getValue());
    }

    @Test
    void constructorRejectsNullProviders() {
        assertThrows(IllegalArgumentException.class, () -> new AnalysisService(null, gemini));
        assertThrows(IllegalArgumentException.class, () -> new AnalysisService(groq, null));
    }

    @Test
    void unstubbedMockReturnsNull() {
        assertNull(groq.name());
    }
}