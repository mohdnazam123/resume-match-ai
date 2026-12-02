package com.jobfit_ai_backend.corejava.util;

import java.util.Collection;
import java.util.List;

public class GenericUtils {

    public static <T> T firstOrDefault(List<T> list, T defaultValue) {
        if (list == null || list.isEmpty()) {
            return defaultValue;
        }
        return list.get(0);
    }

    public static <T extends Comparable<T>> T max(List<T> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("List khali hai");
        }
        T best = list.get(0);
        for (T item : list) {
            if (item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }

    public static int totalSize(Collection<?>... collections) {
        int total = 0;
        for (Collection<?> c : collections) {
            if (c != null) {
                total += c.size();
            }
        }
        return total;
    }
}