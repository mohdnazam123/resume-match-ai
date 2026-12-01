package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.util.ResumeFileReader;

public class SwallowBugDemo {

    // BUG: exception khali catch mein gayab ho jati hai
    static String loadResumeBad(String path) {
        try {
            return ResumeFileReader.readText(path);
        } catch (Exception e) {
        }
        return "";
    }

    // FIX: exception ko aage jane do (ya kam se kam log karo)
    static String loadResumeGood(String path) {
        return ResumeFileReader.readText(path);
    }

    public static void main(String[] args) {
        String text = loadResumeBad("no-such-file.txt");
        System.out.println("Bad: text = '" + text + "' (koi error nahi dikha)");
        System.out.println("Bad: ab resume khali maan ke score 0% nikalega, user ko wajah pata nahi");

        try {
            loadResumeGood("no-such-file.txt");
        } catch (Exception e) {
            System.out.println("Good: " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }
    }
}