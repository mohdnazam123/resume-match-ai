package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.exception.ResumeException;
import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.parser.ResumeParser;
import com.jobfit_ai_backend.corejava.parser.ResumeParserFactory;
import com.jobfit_ai_backend.corejava.util.FileValidator;
import com.jobfit_ai_backend.corejava.util.KeywordExtractor;
import com.jobfit_ai_backend.corejava.util.KeywordFrequency;
import com.jobfit_ai_backend.corejava.util.StreamKeywordFrequency;
import com.jobfit_ai_backend.corejava.util.StreamSkillGap;
import com.jobfit_ai_backend.corejava.util.StreamSkillMatcher;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class ConsoleApp {

    private static final Scanner IN = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== JobFit AI (core java) ===");
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("1) Skills se match nikalo");
            System.out.println("2) Resume aur JD ka text paste karke match nikalo");
            System.out.println("3) File check karo (naam aur size)");
            System.out.println("0) Exit");
            String choice = ask("Option: ").trim();

            try {
                switch (choice) {
                    case "1" -> skillMatch();
                    case "2" -> textMatch();
                    case "3" -> fileCheck();
                    case "0" -> running = false;
                    default -> System.out.println("Galat option, 0 se 3 ke beech chuno");
                }
            } catch (ResumeException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Bye!");
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return IN.nextLine();
    }

    private static void skillMatch() {
        Resume resume = new Resume(ask("Naam: "));
        for (String part : ask("Resume skills (jaise java:4,spring:3): ").split(",")) {
            String[] pair = part.trim().split(":");
            if (pair[0].isBlank()) {
                continue;
            }
            int level = pair.length > 1 ? Integer.parseInt(pair[1].trim()) : 3;
            resume.addSkill(new Skill(pair[0], level));
        }

        JobDescription jd = new JobDescription(ask("Job title: "), ask("Company: "));
        for (String skill : ask("JD skills (jaise java,spring,docker): ").split(",")) {
            if (!skill.isBlank()) {
                jd.addRequiredSkill(skill);
            }
        }

        System.out.println("Matched : " + StreamSkillGap.matched(resume, jd));
        System.out.println("Missing : " + StreamSkillGap.missing(resume, jd));
        System.out.println("Extra   : " + StreamSkillGap.extra(resume, jd));
        System.out.println("Match % : " + String.format("%.1f", StreamSkillGap.matchPercentage(resume, jd)));
        System.out.println("Sabse strong matched skill: "
                + StreamSkillMatcher.strongestMatchedSkill(resume, jd).map(Skill::getName).orElse("koi nahi"));
    }

    private static void textMatch() {
        String resumeText = ask("Resume text paste karo: ");
        String jdText = ask("JD text paste karo: ");

        String[] resumeKeywords = KeywordExtractor.extract(resumeText);
        String[] jdKeywords = KeywordExtractor.extract(jdText);

        Map<String, Long> freq = StreamKeywordFrequency.count(jdKeywords);
        Set<String> resumeSet = new LinkedHashSet<>(Arrays.asList(resumeKeywords));

        Set<String> matched = new LinkedHashSet<>(freq.keySet());
        matched.retainAll(resumeSet);
        Set<String> missing = new LinkedHashSet<>(freq.keySet());
        missing.removeAll(resumeSet);

        double simple = freq.isEmpty() ? 0.0 : matched.size() * 100.0 / freq.size();
        double weighted = KeywordFrequency.weightedMatch(KeywordFrequency.count(jdKeywords), resumeSet);

        System.out.println("JD ke top 5 keywords : " + StreamKeywordFrequency.top(freq, 5));
        System.out.println("Matched              : " + matched);
        System.out.println("Missing              : " + missing);
        System.out.println("Simple match         : " + String.format("%.1f", simple) + "%");
        System.out.println("Weighted match       : " + String.format("%.1f", weighted) + "%");
    }

    private static void fileCheck() {
        String name = ask("File ka naam (jaise monaz.pdf): ");
        long size = Long.parseLong(ask("File ka size bytes mein: ").trim());

        FileValidator.validate(name, size);
        ResumeParser parser = ResumeParserFactory.getParser(name);
        System.out.println("OK -> " + parser.parse(name));
    }
}