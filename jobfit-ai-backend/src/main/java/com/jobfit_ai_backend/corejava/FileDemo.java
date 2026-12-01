package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.exception.ParsingException;
import com.jobfit_ai_backend.corejava.util.KeywordExtractor;
import com.jobfit_ai_backend.corejava.util.ResumeFileReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class FileDemo {

    static class Resource implements AutoCloseable {
        private final String tag;
        private final String name;

        Resource(String tag, String name) {
            this.tag = tag;
            this.name = name;
            System.out.println(tag + ": " + name + " khula");
        }

        @Override
        public void close() {
            System.out.println(tag + ": " + name + " band");
        }
    }

    public static void main(String[] args) throws IOException {

        // 1. Asli file padhna
        Path temp = Files.createTempFile("resume", ".txt");
        Files.writeString(temp, "Experienced in Java, Spring-Boot and MySQL\nDocker basics");

        String text = ResumeFileReader.readText(temp.toString());
        System.out.println("1: " + text);
        System.out.println("1: Keywords " + Arrays.toString(KeywordExtractor.extract(text)));
        Files.delete(temp);

        // 2. File nahi mili
        try {
            ResumeFileReader.readText("no-such-file.txt");
        } catch (ParsingException e) {
            System.out.println("2: " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }

        // 3. Do resources, band hone ka order
        try (Resource a = new Resource("3", "A"); Resource b = new Resource("3", "B")) {
            System.out.println("3: kaam chal raha hai");
        }

        // 4. Error aaye tab bhi resource band hota hai
        try (Resource a = new Resource("4", "A")) {
            System.out.println("4: error aaya");
            throw new IllegalStateException("kuch toot gaya");
        } catch (IllegalStateException e) {
            System.out.println("4: pakda -> " + e.getMessage());
        }
    }
}