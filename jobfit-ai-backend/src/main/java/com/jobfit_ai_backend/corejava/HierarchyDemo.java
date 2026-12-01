package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.exception.InvalidResumeException;
import com.jobfit_ai_backend.corejava.exception.ParsingException;
import com.jobfit_ai_backend.corejava.exception.ResumeException;
import com.jobfit_ai_backend.corejava.parser.ResumeParserFactory;

public class HierarchyDemo {

    static void checkResumeText(String text) {
        if (text == null || text.isBlank()) {
            throw new InvalidResumeException("Resume ka text khali hai");
        }
    }

    static void simulateParsingFailure() {
        throw new ParsingException("PDF corrupt hai");
    }

    public static void main(String[] args) {

        // 1. Specific exception pakdo
        try {
            checkResumeText("   ");
        } catch (InvalidResumeException e) {
            System.out.println("1: Invalid -> " + e.getMessage());
        }

        // 2. Parent se sab pakdo (child bhi pakde jate hain)
        try {
            simulateParsingFailure();
        } catch (ResumeException e) {
            System.out.println("2: " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }

        // 3. Factory ki exception bhi ResumeException hai
        try {
            ResumeParserFactory.getParser("notes.xyz");
        } catch (ResumeException e) {
            System.out.println("3: " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }

        // 4. Pehle specific, phir general (sahi order)
        String[] inputs = { "", "ok" };
        for (int i = 0; i < inputs.length; i++) {
            try {
                checkResumeText(inputs[i]);
                System.out.println("4: '" + inputs[i] + "' theek hai");
            } catch (InvalidResumeException e) {
                System.out.println("4: specific catch -> " + e.getMessage());
            } catch (ResumeException e) {
                System.out.println("4: general catch -> " + e.getMessage());
            }
        }
    }
}