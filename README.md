# Quiz Leaderboard System

## Logic Used

Polls the quiz API 10 times sequentially with a 5-second delay between each poll.
Duplicate events are filtered using a composite key of `roundId_participant` via a `HashSet`.
Scores are aggregated per participant in a `HashMap`, then sorted descending before submission.

## Steps

1. Poll API 10 times (`poll=0` to `poll=9`)
2. Wait 5 seconds between each poll
3. Deduplicate events by `roundId + participant`
4. Aggregate participant scores
5. Sort leaderboard descending by total score
6. Submit once via POST `/quiz/submit`

## Build & Run

Requires Java 17+ and Maven.

```bash
mvn clean package
mvn exec:java
```

Or run the compiled jar directly:

```bash
java -cp target/quiz-leaderboard-1.0.jar com.shaurya.Main
```
