package com.quizarena.game;

import com.quizarena.quiz.Question;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/games")
@CrossOrigin(origins = "*")
public class PlayerController {
    private final GameRepository games;
    private final ParticipantRepository participants;
    private final AnswerRepository answers;

    public PlayerController(GameRepository games,
                            ParticipantRepository participants,
                            AnswerRepository answers) {
        this.games = games;
        this.participants = participants;
        this.answers = answers;
    }

    @PostMapping("/{pin}/join")
    public Map<String, Object> join(@PathVariable String pin,
                                    @RequestBody Map<String, String> body) {
        GameSession game = games.findByPin(pin)
                .orElseThrow(() -> new RuntimeException("Invalid PIN"));

        if (!"LOBBY".equals(game.getStatus())) {
            throw new IllegalStateException("Game already started");
        }

        String displayName = body.get("displayName");
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new IllegalArgumentException("displayName is required");
        }

        Participant participant = new Participant();
        participant.setGame(game);
        participant.setDisplayName(displayName.trim());
        participant = participants.save(participant);

        Map<String, Object> response = new HashMap<>();
        response.put("participantId", participant.getId());
        response.put("displayName", participant.getDisplayName());
        response.put("gameId", game.getId());
        return response;
    }

    @PostMapping("/{id}/answers")
    public Map<String, Object> submitAnswer(@PathVariable Long id,
                                            @RequestBody Map<String, String> body) {
        GameSession game = games.findById(id)
                .orElseThrow(() -> new RuntimeException("Game not found"));

        if (!"RUNNING".equals(game.getStatus())
                || game.getCurrentIndex() == null
                || game.getCurrentIndex() < 0
                || game.getDeadline() == null
                || Instant.now().isAfter(game.getDeadline())) {
            throw new IllegalStateException("Question is closed or has not started yet");
        }

        String participantId = body.get("participantId");
        String submittedAnswer = body.get("answerText");
        if (participantId == null || submittedAnswer == null || submittedAnswer.trim().isEmpty()) {
            throw new IllegalArgumentException("participantId and answerText are required");
        }

        if (game.getCurrentIndex() >= game.getQuiz().getQuestions().size()) {
            throw new IllegalStateException("There is no active question");
        }

        Question question = game.getQuiz().getQuestions().get(game.getCurrentIndex());
        Participant participant = participants.findById(Long.valueOf(participantId))
                .orElseThrow(() -> new RuntimeException("Player not found"));

        if (!participant.getGame().getId().equals(game.getId())) {
            throw new IllegalArgumentException("Player is not in this game");
        }

        if (answers.findByParticipantIdAndQuestionId(participant.getId(), question.getId()).isPresent()) {
            throw new IllegalStateException("One answer per player per question");
        }

        String answerText = submittedAnswer.trim();
        boolean autoGraded = question.getType() != Question.QuestionType.POLL
                && question.getType() != Question.QuestionType.TEXT
                && question.getCorrectAnswer() != null;
        boolean correct = autoGraded
                && question.getCorrectAnswer().trim().equalsIgnoreCase(answerText);

        int points = correct ? question.getPoints() : 0;
        if (correct) {
            participant.setScore(participant.getScore() + points);
            participants.save(participant);
        }

        Answer answer = new Answer();
        answer.setGame(game);
        answer.setParticipant(participant);
        answer.setQuestion(question);
        answer.setAnswerText(answerText);
        answer.setCorrect(correct);
        answer.setAwardedPoints(points);
        answers.save(answer);

        Map<String, Object> response = new HashMap<>();
        response.put("correct", correct);
        response.put("awardedPoints", points);
        response.put("score", participant.getScore());
        return response;
    }
}
