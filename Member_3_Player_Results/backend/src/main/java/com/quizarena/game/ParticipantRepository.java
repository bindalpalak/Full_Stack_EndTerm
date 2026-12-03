package com.quizarena.game;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ParticipantRepository extends JpaRepository<Participant,Long> { List<Participant> findByGameId(Long gameId); }
