package com.quizarena.game;
import com.quizarena.quiz.Question;
import javax.persistence.*;
@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"participant_id","question_id"}))
public class Answer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne private GameSession game;
 @ManyToOne private Participant participant;
 @ManyToOne private Question question;
 @Column(length=2000) private String answerText;
 private Boolean correct=false;
 private Integer awardedPoints=0;
 public Long getId(){return id;} public GameSession getGame(){return game;} public void setGame(GameSession v){game=v;}
 public Participant getParticipant(){return participant;} public void setParticipant(Participant v){participant=v;}
 public Question getQuestion(){return question;} public void setQuestion(Question v){question=v;}
 public String getAnswerText(){return answerText;} public void setAnswerText(String v){answerText=v;}
 public Boolean getCorrect(){return correct;} public void setCorrect(Boolean v){correct=v;}
 public Integer getAwardedPoints(){return awardedPoints;} public void setAwardedPoints(Integer v){awardedPoints=v;}
}
