package com.jobfit_ai_backend.corejava.parser;

import com.jobfit_ai_backend.corejava.exception.ResumeException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeParserFactoryTest {

    @Test
    void pdfGivesPdfParser() {
        assertInstanceOf(PdfResumeParser.class, ResumeParserFactory.getParser("monaz.pdf"));
    }

    @Test
    void docxGivesDocxParser() {
        assertInstanceOf(DocxResumeParser.class, ResumeParserFactory.getParser("ali.docx"));
    }

    @Test
    void extensionCaseIsIgnored() {
        assertInstanceOf(DocxResumeParser.class, ResumeParserFactory.getParser("ALI.DOCX"));
    }

    @Test
    void unsupportedTypeThrowsWithFileNameInMessage() {
        UnsupportedFileTypeException e = assertThrows(UnsupportedFileTypeException.class,
                () -> ResumeParserFactory.getParser("notes.xyz"));
        assertTrue(e.getMessage().contains("notes.xyz"));
    }

    @Test
    void unsupportedTypeIsAlsoAResumeException() {
        assertThrows(ResumeException.class, () -> ResumeParserFactory.getParser("virus.exe"));
    }

    @Test
    void nullNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> ResumeParserFactory.getParser(null));
    }

    @Test
    void blankNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> ResumeParserFactory.getParser("  "));
    }

    @Test
    void parseOutputComesFromTheRightParser() {
        assertEquals("PDF text from monaz.pdf",
                ResumeParserFactory.getParser("monaz.pdf").parse("monaz.pdf"));
    }

    @Test
    void parserSupportsOnlyItsOwnType() {
        PdfResumeParser parser = new PdfResumeParser();
        assertTrue(parser.supports("a.pdf"));
        assertFalse(parser.supports("a.docx"));
        assertFalse(parser.supports(null));
    }
}