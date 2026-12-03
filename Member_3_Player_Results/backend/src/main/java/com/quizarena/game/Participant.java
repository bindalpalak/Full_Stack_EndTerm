package com.quizarena.game;
import javax.persistence.*;
@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"game_id","displayName"}))
public class Participant {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne private GameSession game;
 private String displayName;
 private Integer score=0;
 public Long getId(){return id;} public GameSession getGame(){return game;} public void setGame(GameSession v){game=v;}
 public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
 public Integer getScore(){return score;} public void setScore(Integer v){score=v;}
}
