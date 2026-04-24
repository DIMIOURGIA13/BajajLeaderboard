package com.shaurya;

public class Models {

    public static class QuizEvent {
        private String roundId;
        private String participant;
        private int score;

        public String getRoundId() { return roundId; }
        public void setRoundId(String roundId) { this.roundId = roundId; }

        public String getParticipant() { return participant; }
        public void setParticipant(String participant) { this.participant = participant; }

        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }

        public String getCompositeKey() {
            return roundId + "_" + participant;
        }
    }

    public static class LeaderboardEntry {
        private String participant;
        private int totalScore;

        public LeaderboardEntry(String participant, int totalScore) {
            this.participant = participant;
            this.totalScore = totalScore;
        }

        public String getParticipant() { return participant; }
        public int getTotalScore() { return totalScore; }
    }

    public static class SubmissionResponse {
        private boolean success;
        private String message;

        public SubmissionResponse() {}

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
