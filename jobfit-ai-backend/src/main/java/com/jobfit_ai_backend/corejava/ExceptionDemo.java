package com.jobfit_ai_backend.corejava;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExceptionDemo {

    // Checked exception: compiler throws likhwata hai
    static String readResume(String path) throws IOException {
        return Files.readString(Path.of(path));
    }

    public static void main(String[] args) {

        // 1. Unchecked: galat number
        try {
            int level = Integer.parseInt("abc");
            System.out.println("Level: " + level);
        } catch (NumberFormatException e) {
            System.out.println("1: Level number nahi hai -> " + e.getMessage());
        }

        // 2. Unchecked: null
        try {
            String name = null;
            System.out.println(name.length());
        } catch (NullPointerException e) {
            System.out.println("2: Name null hai, length nahi nikal sakte");
        }

        // 3. Checked: file nahi mili
        try {
            String text = readResume("resume-does-not-exist.txt");
            System.out.println(text);
        } catch (IOException e) {
            System.out.println("3: " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }

        // 4. finally: error aaye ya na aaye, chalta hai
        try {
            System.out.println("4: kaam shuru");
            int result = 10 / 0;
            System.out.println("Ye line nahi chalegi: " + result);
        } catch (ArithmeticException e) {
            System.out.println("4: zero se divide nahi hota");
        } finally {
            System.out.println("4: finally hamesha chalta hai");
        }

        // 5. Dono kaam: Skill validation ka exception pakadna
        try {
            new com.jobfit_ai_backend.corejava.model.Skill("java", 9);
        } catch (IllegalArgumentException e) {
            System.out.println("5: " + e.getMessage());
        }

        System.out.println("Program poora chala, crash nahi hua");
    }
}