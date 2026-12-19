package com.exam.repository;

import com.exam.model.ExamResult;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Data access repository for Exam Results, backed by Java Serialization.
 */
public class ResultRepository {
    private static final String FILE_NAME = "results.ser";
    private final StorageManager storageManager;
    private final List<ExamResult> results = new CopyOnWriteArrayList<>();

    public ResultRepository(StorageManager storageManager) {
        this.storageManager = storageManager;
        loadData();
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        Serializable loaded = storageManager.loadFromFile(FILE_NAME);
        if (loaded instanceof List<?> loadedList) {
            for (Object obj : loadedList) {
                if (obj instanceof ExamResult r) {
                    results.add(r);
                }
            }
        }
    }

    public synchronized void persist() {
        storageManager.saveToFile(FILE_NAME, new ArrayList<>(results));
    }

    public synchronized void saveResult(ExamResult result) {
        results.add(result);
        persist();
    }

    public List<ExamResult> findAll() {
        return results.stream()
                .sorted(Comparator.comparing(ExamResult::getCompletedAt).reversed())
                .collect(Collectors.toList());
    }

    public List<ExamResult> findByStudentUsername(String username) {
        if (username == null) return Collections.emptyList();
        return results.stream()
                .filter(r -> r.getStudentUsername().equalsIgnoreCase(username.trim()))
                .sorted(Comparator.comparing(ExamResult::getCompletedAt).reversed())
                .collect(Collectors.toList());
    }

    public Optional<ExamResult> findById(String resultId) {
        if (resultId == null) return Optional.empty();
        return results.stream()
                .filter(r -> r.getResultId().equalsIgnoreCase(resultId.trim()))
                .findFirst();
    }

    public int count() {
        return results.size();
    }
}
