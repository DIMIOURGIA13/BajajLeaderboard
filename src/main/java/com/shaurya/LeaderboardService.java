package com.shaurya;

import java.util.*;
import java.util.stream.Collectors;

public class LeaderboardService {

    private Set<String> seenKeys = new HashSet<>();
    private Map<String, Integer> participantScores = new HashMap<>();

    public void processEvents(List<Models.QuizEvent> events) {
        if (events == null) return;

        for (Models.QuizEvent event : events) {
            if (event == null) continue;

            String compositeKey = event.getCompositeKey();

            if (!seenKeys.contains(compositeKey)) {
                seenKeys.add(compositeKey);
                participantScores.put(
                    event.getParticipant(),
                    participantScores.getOrDefault(event.getParticipant(), 0) + event.getScore()
                );
            }
        }
    }

    public List<Models.LeaderboardEntry> getFinalLeaderboard() {
        return participantScores.entrySet().stream()
            .map(entry -> new Models.LeaderboardEntry(entry.getKey(), entry.getValue()))
            .sorted((a, b) -> Integer.compare(b.getTotalScore(), a.getTotalScore()))
            .collect(Collectors.toList());
    }
}
