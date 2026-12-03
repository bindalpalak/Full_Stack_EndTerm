package com.quizarena.game;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface GameRepository extends JpaRepository<GameSession,Long> { Optional<GameSession> findByPin(String pin); }
