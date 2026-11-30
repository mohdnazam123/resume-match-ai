package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.util.KeywordExtractor;

public class Main {
    public static void main(String[] args) {
        String resume = "Experienced in Java, Spring-Boot and MySQL with REST APIs";
        String jd = "We need a Java developer with Spring Boot, MySQL, Docker and Kafka";

        String[] resumeKeywords = KeywordExtractor.extract(resume);
        String[] jdKeywords = KeywordExtractor.extract(jd);

        System.out.println("Resume keywords:");
        for (int i = 0; i < resumeKeywords.length; i++) {
            System.out.println("  " + resumeKeywords[i]);
        }

        System.out.println("JD keywords:");
        for (int i = 0; i < jdKeywords.length; i++) {
            System.out.println("  " + jdKeywords[i]);

        }


    }

}