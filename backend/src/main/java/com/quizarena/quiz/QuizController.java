package com.quizarena.quiz;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.util.*;
import java.io.InputStream;
@RestController @RequestMapping("/api/quizzes")
@CrossOrigin(origins="*")
public class QuizController {
 private final QuizRepository quizzes;
 public QuizController(QuizRepository quizzes){this.quizzes=quizzes;}
 @GetMapping public List<Quiz> all(){return quizzes.findAll();}
 @GetMapping("/{id}") public Quiz get(@PathVariable Long id){return quizzes.findById(id).orElseThrow(()->new RuntimeException("Quiz not found"));}
 @PostMapping public Quiz create(@RequestBody Map<String,String> body){Quiz q=new Quiz();q.setTitle(body.get("title"));q.setDescription(body.getOrDefault("description",""));return quizzes.save(q);}
 @PostMapping("/{id}/questions") public Quiz addQuestion(@PathVariable Long id,@RequestBody Map<String,Object> body){
  Quiz q=get(id); Question x=new Question();x.setPrompt(String.valueOf(body.get("prompt")));
  x.setType(Question.QuestionType.valueOf(String.valueOf(body.getOrDefault("type","MCQ")).toUpperCase()));
  x.setOptionsJson(String.valueOf(body.getOrDefault("options","[]")));
  x.setCorrectAnswer(String.valueOf(body.getOrDefault("correctAnswer","")));
  Object pts=body.get("points"); if(pts!=null)x.setPoints(Integer.valueOf(pts.toString()));
  q.addQuestion(x);return quizzes.save(q);
 }
 @PostMapping("/{id}/pdf-drafts") public Map<String,Object> pdf(@PathVariable Long id,@RequestParam("file") MultipartFile file)throws Exception{
  get(id); try(InputStream in=file.getInputStream();PDDocument doc=PDDocument.load(in)){
   String text=new PDFTextStripper().getText(doc);
   Map<String,Object> out=new LinkedHashMap<>();out.put("message","PDF text extracted. Review and create questions manually; no unverified questions are auto-published.");out.put("extractedText",text);return out;
  }
 }
}
