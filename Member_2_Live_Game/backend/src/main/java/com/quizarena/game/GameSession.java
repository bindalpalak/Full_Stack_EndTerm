package com.quizarena.game;
import com.quizarena.quiz.Quiz;
import javax.persistence.*;
import java.time.Instant;
@Entity
public class GameSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true,nullable=false) private String pin;
 @ManyToOne private Quiz quiz;
 private String status="LOBBY";
 private Integer currentIndex=-1;
 private Integer questionSeconds=20;
 private Instant deadline;
 public Long getId(){return id;} public String getPin(){return pin;} public void setPin(String v){pin=v;}
 public Quiz getQuiz(){return quiz;} public void setQuiz(Quiz v){quiz=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Integer getCurrentIndex(){return currentIndex;} public void setCurrentIndex(Integer v){currentIndex=v;}
 public Integer getQuestionSeconds(){return questionSeconds;} public void setQuestionSeconds(Integer v){questionSeconds=v;}
 public Instant getDeadline(){return deadline;} public void setDeadline(Instant v){deadline=v;}
}
