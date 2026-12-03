package com.quizarena.game;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/games")
@CrossOrigin(origins = "*")
public class ResultsController {
    private final GameRepository games;
    private final ParticipantRepository participants;

    public ResultsController(GameRepository games, ParticipantRepository participants) {
        this.games = games;
        this.participants = participants;
    }

    @GetMapping("/{id}/leaderboard")
    public List<Map<String, Object>> leaderboard(@PathVariable Long id) {
        games.findById(id).orElseThrow(() -> new RuntimeException("Game not found"));

        List<Participant> ranked = new ArrayList<>(participants.findByGameId(id));
        ranked.sort(Comparator.comparing(Participant::getScore).reversed());

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Participant participant : ranked) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("participantId", participant.getId());
            row.put("name", participant.getDisplayName());
            row.put("score", participant.getScore());
            rows.add(row);
        }
        return rows;
    }

    @GetMapping("/{id}/report.csv")
    public ResponseEntity<String> downloadCsv(@PathVariable Long id) {
        List<Map<String, Object>> rows = leaderboard(id);
        StringBuilder csv = new StringBuilder("Rank,Player,Score\n");

        int rank = 1;
        for (Map<String, Object> row : rows) {
            csv.append(rank++)
                .append(",")
                .append(escapeCsv(String.valueOf(row.get("name"))))
                .append(",")
                .append(row.get("score"))
                .append("\n");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=quiz-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    private String escapeCsv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
