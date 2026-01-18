package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {
	
	@GetMapping("/admin/home")
	public String adminhome() {
		return "adminhome";
	}
	
	@GetMapping("/QuestionsTab")
	public String questions() {
		return "QuestionsTab";
	}
	
	@GetMapping("/QuizesTab")
	public String quizes() {
		return "QuizesTab";
	}
	
	

}
