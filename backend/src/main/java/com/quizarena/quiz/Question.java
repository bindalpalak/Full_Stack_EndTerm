package com.quizarena.quiz;
import javax.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
public class Question {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String prompt;
 @Enumerated(EnumType.STRING) private QuestionType type;
 @Column(length=3000) private String optionsJson;
 private String correctAnswer;
 private Integer points=1000;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="quiz_id") private Quiz quiz;
 public enum QuestionType { MCQ, TRUE_FALSE, TEXT, POLL }
 public Long getId(){return id;} public String getPrompt(){return prompt;} public void setPrompt(String v){prompt=v;}
 public QuestionType getType(){return type;} public void setType(QuestionType v){type=v;}
 public String getOptionsJson(){return optionsJson;} public void setOptionsJson(String v){optionsJson=v;}
 public String getCorrectAnswer(){return correctAnswer;} public void setCorrectAnswer(String v){correctAnswer=v;}
 public Integer getPoints(){return points;} public void setPoints(Integer v){points=v;}
 @JsonIgnore public Quiz getQuiz(){return quiz;} public void setQuiz(Quiz v){quiz=v;}
}
