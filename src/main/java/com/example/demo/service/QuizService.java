package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Question;
import com.example.demo.entity.QuestionWrapper;
import com.example.demo.entity.Quiz;
import com.example.demo.entity.QuizResponse;
import com.example.demo.repository.QuestionsRepository;
import com.example.demo.repository.QuizRepository;

@Service
public class QuizService {
	@Autowired
	QuizRepository qr;
	
	@Autowired
	QuestionsRepository qrepo;
	
	public ResponseEntity<String> createQuiz(String category, String difficultylevel, int numQ, String title) {
	    try {
	        // Validate input
	        if (category == null || category.trim().isEmpty()) {
	            return new ResponseEntity<>("Category is required", HttpStatus.BAD_REQUEST);
	        }

	        if (difficultylevel == null || difficultylevel.trim().isEmpty()) {
	            return new ResponseEntity<>("Difficulty level is required", HttpStatus.BAD_REQUEST);
	        }

	        if (title == null || title.trim().isEmpty()) {
	            return new ResponseEntity<>("Title is required", HttpStatus.BAD_REQUEST);
	        }

	        if (numQ <= 0) {
	            return new ResponseEntity<>("Number of questions must be greater than 0", HttpStatus.BAD_REQUEST);
	        }

	        Pageable pageable = PageRequest.of(0, numQ);
	        List<Question> questions = qrepo.findRandomQuestionsByCategory(category, difficultylevel, pageable);

	        if (questions == null || questions.isEmpty()) {
	            return new ResponseEntity<>("No questions found for the given category and difficulty level", HttpStatus.NOT_FOUND);
	        }

	        if (questions.size() < numQ) {
	            return new ResponseEntity<>("Not enough questions available. Requested: " + numQ + ", Available: " + questions.size(), HttpStatus.BAD_REQUEST);
	        }

	        Quiz q = new Quiz();
	        q.setTitle(title);
	        q.setQuestions(questions);
	        qr.save(q);

	        return new ResponseEntity<>("Quiz created successfully", HttpStatus.CREATED);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return new ResponseEntity<>("Error while creating quiz", HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}


	public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(int id) {
		// TODO Auto-generated method stub
		Optional<Quiz> quiz = qr.findById(id);
		if(quiz.isEmpty()) {
			return new ResponseEntity<>(new ArrayList<>(), HttpStatus.NOT_FOUND);
		}
		List<Question> q = quiz.get().getQuestions();
		List<QuestionWrapper> qw=new ArrayList<>();
		for(Question qu : q) {
			QuestionWrapper questionwrapper= new QuestionWrapper(qu.getId(),qu.getQuestiontitle(),qu.getOption1(),qu.getOption2(),qu.getOption3(),qu.getOption4());
			qw.add(questionwrapper);
		}
		return new ResponseEntity<>(qw, HttpStatus.OK);
	}
	
	

	public ResponseEntity<String> calculateResult(int id, List<QuizResponse> response) {
		// TODO Auto-generated method stub
		Optional<Quiz> quiz = qr.findById(id);
		List<Question> q = quiz.get().getQuestions();
		int res=0;
		int i=0;
		for(QuizResponse qp : response) {
			if(qp.getResponse().equals(q.get(i).getRightanswer())) {
				res++;
			}
			i++;
		}
		return new ResponseEntity<>("Score :" +res,HttpStatus.OK);
	}
	

}
