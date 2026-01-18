package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Question;
import com.example.demo.entity.QuestionWrapper;
import com.example.demo.entity.QuizResponse;
import com.example.demo.service.QuizService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/quiz")
public class QuizController {
	
	@Autowired
	QuizService qs;
	
	@PostMapping("/create")
	public ResponseEntity<String> createQuiz(@RequestParam String category,@RequestParam String difficultylevel,@RequestParam int numQ, @RequestParam String title){
		return qs.createQuiz(category,difficultylevel,numQ,title);
	}
	
	@GetMapping("/getQuizQuestions/{id}")
	public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(@PathVariable int id){
		return qs.getQuizQuestions(id);
		
	}
	
	@GetMapping("/selectquiz")
	public String selectQuiz(HttpSession session) {
		session.removeAttribute("questions");
	    session.removeAttribute("answers");
	    session.removeAttribute("quizType");
	    session.removeAttribute("difficulty");
	    return "quizselect";
	}
	
	


	
	@PostMapping("/submit/{id}")
	public ResponseEntity<String> submitQuiz(@PathVariable int id , @RequestBody List<QuizResponse> response){
		return qs.calculateResult(id,response);
		
	}

}
