package com.example.homework.controller;

import java.util.LinkedHashMap;
import java.util.Map;

final class ScoreBands {
    private static final String[] LABELS = {"0–59", "60–69", "70–79", "80–89", "90–100"};
    private final int[] counts = new int[LABELS.length];

    void add(int score) {
        if (score < 0 || score > 100) return;
        counts[score < 60 ? 0 : Math.min(4, score / 10 - 5)]++;
    }

    Map<String, Integer> rows() {
        Map<String, Integer> rows = new LinkedHashMap<>();
        for (int i = 0; i < counts.length; i++) rows.put(LABELS[i], counts[i]);
        return rows;
    }
}
