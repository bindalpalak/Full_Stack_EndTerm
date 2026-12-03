package com.quizarena.game;

import com.quizarena.quiz.Quiz;
import com.quizarena.quiz.QuizRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/games")
@CrossOrigin(origins = "*")
public class GameController {
    private final GameRepository games;
    private final QuizRepository quizzes;
    private final SimpMessagingTemplate messaging;

    public GameController(GameRepository games, QuizRepository quizzes,
                          SimpMessagingTemplate messaging) {
        this.games = games;
        this.quizzes = quizzes;
        this.messaging = messaging;
    }

    @PostMapping
    public GameSession create(@RequestBody Map<String, Object> body) {
        Object quizId = body.get("quizId");
        if (quizId == null) {
            throw new IllegalArgumentException("quizId is required");
        }

        Quiz quiz = quizzes.findById(Long.valueOf(quizId.toString()))
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        GameSession game = new GameSession();
        game.setQuiz(quiz);
        game.setPin(String.format("%06d", new Random().nextInt(1_000_000)));

        Object seconds = body.get("questionSeconds");
        if (seconds != null) {
            int duration = Integer.parseInt(seconds.toString());
            if (duration < 5 || duration > 600) {
                throw new IllegalArgumentException("questionSeconds must be between 5 and 600");
            }
            game.setQuestionSeconds(duration);
        }

        return games.save(game);
    }

    @PostMapping("/{id}/start")
    public GameSession start(@PathVariable Long id) {
        GameSession game = findGame(id);
        if (!"LOBBY".equals(game.getStatus())) {
            throw new IllegalStateException("Game already started");
        }
        if (game.getQuiz().getQuestions().isEmpty()) {
            throw new IllegalStateException("Add at least one question before starting the game");
        }

        game.setStatus("RUNNING");
        game.setCurrentIndex(-1);
        game.setDeadline(null);
        game = games.save(game);
        broadcast(game);
        return game;
    }

    @PostMapping("/{id}/next")
    public GameSession next(@PathVariable Long id) {
        GameSession game = findGame(id);
        if (!"RUNNING".equals(game.getStatus())) {
            throw new IllegalStateException("Game is not running");
        }

        int nextIndex = game.getCurrentIndex() + 1;
        if (nextIndex >= game.getQuiz().getQuestions().size()) {
            game.setStatus("FINISHED");
            game.setDeadline(null);
        } else {
            game.setCurrentIndex(nextIndex);
            game.setDeadline(Instant.now().plusSeconds(game.getQuestionSeconds()));
        }

        game = games.save(game);
        broadcast(game);
        return game;
    }

    @GetMapping("/{id}")
    public GameSession getGame(@PathVariable Long id) {
        return findGame(id);
    }

    private GameSession findGame(Long id) {
        return games.findById(id)
                .orElseThrow(() -> new RuntimeException("Game not found"));
    }

    private void broadcast(GameSession game) {
        Map<String, Object> event = new HashMap<>();
        event.put("gameId", game.getId());
        event.put("pin", game.getPin());
        event.put("status", game.getStatus());
        event.put("currentIndex", game.getCurrentIndex());
        event.put("deadline", game.getDeadline());
        event.put("questionSeconds", game.getQuestionSeconds());
        event.put("questionCount", game.getQuiz().getQuestions().size());

        if (game.getCurrentIndex() != null
                && game.getCurrentIndex() >= 0
                && game.getCurrentIndex() < game.getQuiz().getQuestions().size()) {
            var question = game.getQuiz().getQuestions().get(game.getCurrentIndex());
            event.put("question", question.getPrompt());
            event.put("questionType", question.getType().name());
            event.put("optionsJson", question.getOptionsJson());
        }

        messaging.convertAndSend("/topic/games/" + game.getPin(), event);
    }
}
