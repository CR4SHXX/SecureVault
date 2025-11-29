package com.securevault.service;

import com.securevault.model.PasswordEntry;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class AnalysisService {

    public static class AnalysisResult {
        public int weakCount = 0;
        public int mediumCount = 0;
        public int strongCount = 0;
        public int completedCount = 0;
        public List<PasswordEntry> weakPasswords = Collections.synchronizedList(new ArrayList<>());
    }

    public interface AnalysisCallback {
        void onProgress(AnalysisResult result, int threadId, String status);
        void onComplete(AnalysisResult result);
    }

    private final PasswordAnalyzer analyzer = new PasswordAnalyzer();

    public void analyzeAllPasswords(List<PasswordEntry> passwords, AnalysisCallback callback) {
        if (passwords == null || passwords.isEmpty()) {
            callback.onComplete(new AnalysisResult());
            return;
        }

        AnalysisResult sharedResult = new AnalysisResult();
        int totalPasswords = passwords.size();
        int threadCount = (int) Math.ceil(totalPasswords / 3.0);

        final AtomicInteger activeThreads = new AtomicInteger(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int startIndex = i * 3;
            final int endIndex = Math.min(startIndex + 3, totalPasswords);
            final int threadId = i + 1;

            Thread thread = new Thread(new PasswordAnalysisTask(
                    passwords, startIndex, endIndex, sharedResult, callback, threadId, activeThreads
            ));
            thread.start();
        }
    }

    private class PasswordAnalysisTask implements Runnable {
        private final List<PasswordEntry> passwords;
        private final int startIndex;
        private final int endIndex;
        private final AnalysisResult sharedResult;
        private final AnalysisCallback callback;
        private final int threadId;
        private final AtomicInteger activeThreads;

        public PasswordAnalysisTask(List<PasswordEntry> passwords, int start, int end,
                                    AnalysisResult result, AnalysisCallback cb, int id, AtomicInteger active) {
            this.passwords = passwords;
            this.startIndex = start;
            this.endIndex = end;
            this.sharedResult = result;
            this.callback = cb;
            this.threadId = id;
            this.activeThreads = active;
        }

        @Override
        public void run() {
            Platform.runLater(() -> callback.onProgress(sharedResult, threadId, "En cours..."));

            for (int i = startIndex; i < endIndex; i++) {
                PasswordEntry pwd = passwords.get(i);
                int strength = analyzer.calculateStrength(pwd.getPassword());

                // Simulate some work
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}

                synchronized (sharedResult) {
                    if (strength < 50) {
                        sharedResult.weakCount++;
                        sharedResult.weakPasswords.add(pwd);
                    } else if (strength < 75) {
                        sharedResult.mediumCount++;
                    } else {
                        sharedResult.strongCount++;
                    }
                    sharedResult.completedCount++;
                }

                final int current = i - startIndex + 1;
                Platform.runLater(() -> callback.onProgress(sharedResult, threadId,
                        "En cours... (" + current + "/3)"));
            }

            Platform.runLater(() -> callback.onProgress(sharedResult, threadId, "Terminé"));

            if (activeThreads.decrementAndGet() == 0) {
                Platform.runLater(() -> callback.onComplete(sharedResult));
            }
        }
    }
}