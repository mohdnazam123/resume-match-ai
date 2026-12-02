package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.dto.ApiResponse;
import com.jobfit_ai_backend.corejava.exception.ResumeException;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.parser.ResumeParser;
import com.jobfit_ai_backend.corejava.parser.ResumeParserFactory;
import com.jobfit_ai_backend.corejava.util.FileValidator;
import com.jobfit_ai_backend.corejava.util.GenericUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GenericDemo {

    // Asli project ka chhota roop: upload ka jawab ek hi shape mein
    static ApiResponse<String> upload(String fileName, long size) {
        try {
            FileValidator.validate(fileName, size);
            ResumeParser parser = ResumeParserFactory.getParser(fileName);
            return ApiResponse.ok(parser.parse(fileName));
        } catch (ResumeException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void rawTypeBug() {
        List<String> names = new ArrayList<>();
        List raw = names;
        raw.add(123);
        try {
            String s = names.get(0);
            System.out.println(s);
        } catch (ClassCastException e) {
            System.out.println("9: ClassCastException (raw type ne generics ko chakma diya)");
        }
    }

    public static void main(String[] args) {

        ApiResponse<String> r1 = ApiResponse.ok("hello");
        System.out.println("1: " + r1);

        ApiResponse<Integer> r2 = ApiResponse.ok(42);
        int n = r2.getData() + 1;
        System.out.println("2: " + n);

        ApiResponse<List<Skill>> r3 = ApiResponse.ok(List.of(new Skill("java", 4), new Skill("spring", 3)));
        System.out.println("3: " + r3.getData().size() + " skills, first = " + r3.getData().get(0).getName());

        ApiResponse<String> r4 = ApiResponse.fail("file khali hai");
        System.out.println("4: " + r4);

        System.out.println("5: " + GenericUtils.firstOrDefault(new ArrayList<String>(), "none")
                + " " + GenericUtils.firstOrDefault(List.of("a", "b"), "none"));

        List<Skill> skills = List.of(new Skill("java", 4), new Skill("docker", 2), new Skill("spring", 3));
        System.out.println("6: " + GenericUtils.max(List.of(3, 9, 4))
                + " " + GenericUtils.max(List.of("java", "spring", "docker"))
                + " " + GenericUtils.max(skills));

        try {
            GenericUtils.max(new ArrayList<Integer>());
        } catch (IllegalArgumentException e) {
            System.out.println("7: " + e.getMessage());
        }

        System.out.println("8: " + GenericUtils.totalSize(List.of("a", "b"), Set.of(1, 2, 3), new ArrayList<Skill>()));

        rawTypeBug();

        System.out.println("10: " + upload("monaz.pdf", 200_000));
        System.out.println("10: " + upload("virus.exe", 1_000));
        System.out.println("10: " + upload("empty.pdf", 0));
    }
}