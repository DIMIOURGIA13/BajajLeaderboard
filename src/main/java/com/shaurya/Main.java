package com.shaurya;

import java.util.List;

public class Main {

    static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    static final String REG_NO = "RA2311008020012";
    static final int POLL_COUNT = 10;
    static final int DELAY_MS = 5000;

    public static void main(String[] args) {
        ApiService apiService = new ApiService(BASE_URL, REG_NO);
        LeaderboardService leaderboardService = new LeaderboardService();

        for (int poll = 0; poll < POLL_COUNT; poll++) {
            try {
                List<Models.QuizEvent> events = apiService.fetchQuizEvents(poll);
                leaderboardService.processEvents(events);
                System.out.println("Completed poll " + poll + " — fetched " + events.size() + " events");

                if (poll < POLL_COUNT - 1) {
                    Thread.sleep(DELAY_MS);
                }
            } catch (InterruptedException e) {
                System.err.println("Interrupted during poll " + poll + ": " + e.getMessage());
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("Error during poll " + poll + ": " + e.getMessage());
            }
        }

        List<Models.LeaderboardEntry> leaderboard = leaderboardService.getFinalLeaderboard();

        System.out.println("\nFinal Leaderboard:");
        for (int i = 0; i < leaderboard.size(); i++) {
            Models.LeaderboardEntry entry = leaderboard.get(i);
            System.out.printf("%d. %s — %d points%n", i + 1, entry.getParticipant(), entry.getTotalScore());
        }

        System.out.println();
        try {
            Models.SubmissionResponse response = apiService.submitLeaderboard(leaderboard);
            System.out.println("Submission " + (response.isSuccess() ? "successful" : "failed"));
            System.out.println("Message: " + response.getMessage());
        } catch (InterruptedException e) {
            System.err.println("Interrupted during submission: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Error submitting leaderboard: " + e.getMessage());
        }
    }
}
