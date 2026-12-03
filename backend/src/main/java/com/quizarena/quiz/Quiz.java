package com.quizarena.quiz;
import javax.persistence.*;
import java.util.*;
@Entity
public class Quiz {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String title; @Column(length=1500) private String description;
 @OneToMany(mappedBy="quiz",cascade=CascadeType.ALL,orphanRemoval=true) private List<Question> questions=new ArrayList<>();
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public List<Question> getQuestions(){return questions;}
 public void addQuestion(Question q){questions.add(q);q.setQuiz(this);}
}
