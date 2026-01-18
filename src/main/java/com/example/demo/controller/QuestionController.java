package com.example.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Question;
import com.example.demo.service.QuestionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/question")
public class QuestionController {
	
	@Autowired
	QuestionService qs;
	
	@GetMapping("/getallquestions")
	public ResponseEntity<List<Question>> getAllQuestions() {
		 return qs.getAllQuestions();
	}
	
	@PostMapping("/startquiz")
	public String startQuiz(
	        @RequestParam String quizType,
	        @RequestParam String difficulty,
	        HttpSession session,
	        Model model) {
		
		List<Question> questions =
	            qs.getQuestions(quizType, difficulty);
		if (questions.isEmpty()) {
	        model.addAttribute("error", 
	            "No questions found for selected category and difficulty");

	        model.addAttribute("selectedQuizType", quizType);
	        model.addAttribute("selectedDifficulty", difficulty);

	        return "quizselect";  // 👈 IMPORTANT
	    }

		session.setAttribute("questions", questions);
	    session.setAttribute("quizType", quizType);
	    session.setAttribute("difficulty", difficulty);

	    return "redirect:/question/quizpage/0"; 
	}
	
	@SuppressWarnings("unchecked")
	@GetMapping("/quizpage/{page}")
	public String quizPage(
	        @PathVariable int page,
	        HttpSession session,
	        Model model) {

	    List<Question> allQuestions =
	              (List<Question>) session.getAttribute("questions");
	    
	    @SuppressWarnings("unchecked")
	    Map<Integer, String> answers =
	            (Map<Integer, String>) session.getAttribute("answers");
	    
	    if (allQuestions == null || allQuestions.isEmpty()) {
	        return "redirect:/quiz/selectquiz";
	    }
	    
	    

	    int pageSize = 5;
	    int totalQuestions = allQuestions.size();
	    int answeredTillNow = (answers != null) ? answers.size() : 0;
	    int progressPercent =
	            (int) (((double) answeredTillNow / totalQuestions) * 100);
	    int totalPages =
	            (int) Math.ceil((double) allQuestions.size() / pageSize);

	    
	    if (page < 0) {
	        page = 0;
	    }

	    
	    if (page >= totalPages) {
	        page = totalPages - 1;
	    }

	    int start = page * pageSize;
	    int end = Math.min(start + pageSize, allQuestions.size());

	    
	    if (start > end) {
	        start = end;
	    }

	    List<Question> pageQuestions =
	            allQuestions.subList(start, end);
	    

        model.addAttribute("progress", progressPercent);
	    model.addAttribute("questions", pageQuestions);
	    model.addAttribute("currentPage", page);
	    model.addAttribute("totalPages",
	            (int) Math.ceil((double) allQuestions.size() / pageSize));
	    model.addAttribute("answers",
	            session.getAttribute("answers"));


	    return "quizpage";
	}
	
	@PostMapping("/saveAnswers")
	public String saveAnswers(
	        @RequestParam int currentPage,
	        @RequestParam String action,
	        HttpSession session,
	        HttpServletRequest request) {

	    // 1️⃣ Get answers map from session (or create new)
	    @SuppressWarnings("unchecked")
	    Map<Integer, String> answers =
	            (Map<Integer, String>) session.getAttribute("answers");

	    if (answers == null) {
	        answers = new HashMap<>();
	    }

	    // 2️⃣ Read all submitted answers from request
	    Map<String, String[]> paramMap = request.getParameterMap();

	    for (String param : paramMap.keySet()) {
	        if (param.startsWith("ans_")) {
	            int questionId =
	                    Integer.parseInt(param.substring(4));
	            String selectedAnswer =
	                    paramMap.get(param)[0];

	            answers.put(questionId, selectedAnswer);
	        }
	    }

	    // 3️⃣ Save answers back to session
	    session.setAttribute("answers", answers);
	    
	    if ("submit".equals(action)) {
	        return "redirect:/question/result";
	    }

	    // 4️⃣ Decide navigation
	    int targetPage = currentPage;

	    if ("next".equals(action)) {
	        targetPage++;
	    } else if ("prev".equals(action)) {
	        targetPage--;
	    } else if ("submit".equals(action)) {
	        return "redirect:/question/result";
	    }

	    return "redirect:/question/quizpage/" + targetPage;
	}
	
	
	@GetMapping("/result")
	public String showResult(HttpSession session, Model model) {

	    @SuppressWarnings("unchecked")
	    List<Question> questions =
	            (List<Question>) session.getAttribute("questions");

	    @SuppressWarnings("unchecked")
	    Map<Integer, String> answers =
	            (Map<Integer, String>) session.getAttribute("answers");
	    
	    if (questions == null || answers == null) {
	        return "redirect:/quiz/selectquiz";
	    }
	    
	    int score = 0;

	    for (Question q : questions) {
	        String userAns = answers.get(q.getId());
	        if ((q.getRightanswer().equals(userAns))&&userAns != null) {
	            score++;
	        }
	    }
	    String quizType = (String) session.getAttribute("quizType");
	    String difficulty = (String) session.getAttribute("difficulty");
	    
	    model.addAttribute("quizType", quizType);
	    model.addAttribute("difficulty", difficulty);
	    model.addAttribute("questions", questions);
	    model.addAttribute("answers", answers);
	    model.addAttribute("score", score);
	    model.addAttribute("total", questions.size());
	    System.out.println("QUIZ TYPE = " + quizType);
	    System.out.println("DIFFICULTY = " + difficulty);

	    return "result";
	}
	
	

	@PostMapping("/addQuestion")
	public String addQuestion(@ModelAttribute Question q,RedirectAttributes redirectAttributes) {
		qs.addQuestions(q);
		redirectAttributes.addFlashAttribute("message", "Question saved successfully!");
		return "redirect:/question/createquestion"; 
	}
	
	
	@GetMapping("/resultpdf")
	public void downloadResultPdf(
	        HttpSession session,
	        HttpServletResponse response) throws Exception {

	    @SuppressWarnings("unchecked")
	    List<Question> questions =
	            (List<Question>) session.getAttribute("questions");

	    @SuppressWarnings("unchecked")
	    Map<Integer, String> answers =
	            (Map<Integer, String>) session.getAttribute("answers");

	    if (questions == null || answers == null) {
	        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
	                "Quiz data not found");
	        return;
	    }

	    String quizType = (String) session.getAttribute("quizType");
	    String difficulty = (String) session.getAttribute("difficulty");
	    
	    response.reset(); // 🔥 IMPORTANT
	    response.setContentType("application/pdf");
	    response.setHeader(
	            "Content-Disposition",
	            "attachment; filename=quiz-result.pdf");

	    Document document = new Document();
	    PdfWriter.getInstance(document, response.getOutputStream());

	    document.open();

	    document.add(new Paragraph(
	            "Quiz Result",
	            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)
	    ));

	    document.add(new Paragraph(
	            "QuizType: " + quizType
	    ));

	    document.add(new Paragraph(
	            "Difficulty: " + difficulty
	    ));
	    int score = 0;
	    int ques=1;

	    for (Question q : questions) {
	        String userAns = answers.get(q.getId());
	        if(userAns==null) {
	        	userAns="You didn't attempt this question";
	        }
	        boolean correct =
	                q.getRightanswer().equals(userAns);

	        if (correct) score++;
	       

	        document.add(new Paragraph("Q"+ques+"." + q.getQuestiontitle()));
	        document.add(new Paragraph("Your Answer: " + userAns));
	        document.add(new Paragraph("Correct Answer: " + q.getRightanswer()));
	        document.add(new Paragraph(correct ? "✔ Correct" : "✘ Wrong"));
	        document.add(new Paragraph(" "));
	        ques++;
	    }

	    document.add(new Paragraph(
	            "Final Score: " + score + " / " + questions.size(),
	            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
	    
	    document.close();
	}

	@GetMapping("/createquestion")
	public String createQuestionPage(Model model) {
	    model.addAttribute("question", new Question());
	    return "createQuestion"; 
	}

	
	@DeleteMapping("/deleteQuestion/{id}")
	public ResponseEntity<String> deleteQuestion(@PathVariable int id){
		return qs.deleteQuestion(id);	
	}
	
	@PutMapping("/updateQuestion/{id}")
	public ResponseEntity<String> updateQuestion(@PathVariable int id , @RequestBody Question q){
		return qs.updateQuestion(id,q);
		
	}

}
