# Quiz Leaderboard System

A Java console application that polls a quiz event API, deduplicates events, aggregates participant scores, and submits a final sorted leaderboard.

---

## What It Does

The application follows a strict sequence:

1. **Polls the API 10 times** — sends GET requests with `poll=0` through `poll=9`
2. **Waits 5 seconds** between each poll (as required by the task)
3. **Deduplicates events** — ignores any event already seen using a composite key of `roundId + participant`
4. **Aggregates scores** — sums up each participant's score across all unique events
5. **Sorts the leaderboard** — ranks participants by total score, highest first
6. **Submits once** — sends the final leaderboard via a single POST request

---

## Project Structure

```
quiz-leaderboard/
├── src/
│   └── main/java/com/shaurya/
│       ├── Main.java              # Entry point — orchestrates the full flow
│       ├── ApiService.java        # Handles all HTTP communication
│       ├── LeaderboardService.java # Deduplication, aggregation, sorting logic
│       └── Models.java            # Data models: QuizEvent, LeaderboardEntry, SubmissionResponse
├── pom.xml                        # Maven build config with Gson dependency
└── README.md
```

---

## How Each Class Works

### Main.java
The entry point. It:
- Creates an `ApiService` and `LeaderboardService`
- Runs a loop from `poll=0` to `poll=9`
- For each poll: fetches events, processes them, waits 5 seconds (except after the last poll)
- After all polls: retrieves the final leaderboard, prints it, and submits it
- Handles errors per-poll without stopping the whole run (a failed poll is logged and skipped)

### ApiService.java
Handles all HTTP calls using Java's built-in `HttpClient`. It:
- Sends GET requests to `/quiz/messages?regNo={regNo}&poll={poll}`
- Sends POST request to `/quiz/submit` with the final leaderboard as JSON
- Accepts both HTTP 200 and 201 as success on submission
- Retries up to 3 times (with a 3-second wait) on 502/503 server errors before giving up
- Uses Gson to parse JSON responses

### LeaderboardService.java
Contains the core business logic:
- Maintains a `HashSet<String>` called `seenKeys` to track processed events
- The deduplication key is `roundId + "_" + participant` — if this key was seen before, the event is ignored
- Maintains a `HashMap<String, Integer>` called `participantScores` to accumulate scores
- `getFinalLeaderboard()` streams the score map, wraps entries into `LeaderboardEntry` objects, and sorts them descending by total score

### Models.java
Three inner static classes used as data containers:
- `QuizEvent` — represents a single event from the API (`roundId`, `participant`, `score`)
- `LeaderboardEntry` — represents a ranked participant (`participant`, `totalScore`)
- `SubmissionResponse` — represents the API's response to the POST submission

---

## Deduplication Logic

The API may return the same event across multiple polls. To handle this:

```
key = roundId + "_" + participant
```

If this key has been seen before → skip the event.  
If not → add to `seenKeys` and add the score to that participant's total.

Example:
```
Poll 0 returns: { roundId: "r1", participant: "Alice", score: 10 }
Poll 1 returns: { roundId: "r1", participant: "Alice", score: 10 }  ← duplicate, ignored
Poll 1 returns: { roundId: "r2", participant: "Alice", score: 20 }  ← different round, counted
```
Alice's final score = 30 (not 40).

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/quiz/messages?regNo={regNo}&poll={poll}` | Fetch quiz events for a given poll index |
| POST | `/quiz/submit` | Submit the final leaderboard |

Base URL: `https://devapigw.vidalhealthtpa.com/srm-quiz-task`

POST body format:
```json
{
  "regNo": "RA2311008020012",
  "leaderboard": [
    { "participant": "Bob", "totalScore": 295 },
    { "participant": "Alice", "totalScore": 280 },
    { "participant": "Charlie", "totalScore": 260 }
  ]
}
```

---

## Build & Run

### Prerequisites
- Java 17+
- Maven (optional — can also compile manually)

### With Maven
```bash
mvn clean package
mvn exec:java
```

### Without Maven (if Gson jar is in local Maven cache)
```bash
# Compile
javac -cp "C:\Users\<you>\.m2\repository\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar" \
  -d target/classes src/main/java/com/shaurya/*.java

# Run
java -cp "target/classes;C:\Users\<you>\.m2\repository\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar" \
  com.shaurya.Main
```

---

## Dependencies

| Dependency | Version | Purpose |
|------------|---------|---------|
| Gson | 2.10.1 | JSON serialization/deserialization |
| Java HttpClient | built-in (Java 11+) | HTTP requests |

---

## Sample Output

```
Completed poll 0 — fetched 2 events
Completed poll 1 — fetched 1 events
...
Completed poll 9 — fetched 1 events

Final Leaderboard:
1. Bob — 295 points
2. Alice — 280 points
3. Charlie — 260 points

Submission raw response [201]: { ... }
Submission successful
Message: Leaderboard submitted successfully
```
