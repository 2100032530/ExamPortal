package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.example.demo.entity.Question;
import com.example.demo.repository.QuestionsRepository;

@Service
public class QuestionService {
	
	@Autowired
	QuestionsRepository qr;

	public ResponseEntity<List<Question>> getAllQuestions() {
		// TODO Auto-generated method stub
		try {
			return new ResponseEntity<>(qr.findAll(), HttpStatus.OK);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
		
		
	}

	public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
		// TODO Auto-generated method stub
		try {
			return new ResponseEntity<>(qr.findByCategory(category), HttpStatus.OK);
		}
		catch(Exception e){
			e.printStackTrace();
			
		}
		return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
		
	}
	
	public List<Question> getQuestions(String quizType, String difficulty) {
		Pageable pageable = PageRequest.of(0, 20);
        return qr.findRandomQuestionsByCategory(quizType, difficulty, pageable);
    }

	public void addQuestions(Question q) {
		// TODO Auto-generated method stub	
			qr.save(q);
	}

	public ResponseEntity<String> deleteQuestion(int id) {
		// TODO Auto-generated method stub
		try {
			qr.deleteById(id);
			return new ResponseEntity<>("Question deleted successfully",HttpStatus.OK);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}

	public ResponseEntity<String> updateQuestion(int id, Question q2) {
		// TODO Auto-generated method stub
		try {
			Question q = qr.findById(id).orElse(null);

	        if (q == null) {
	            return new ResponseEntity<>("Question not found", HttpStatus.NOT_FOUND);
	        }
			q.setQuestiontitle(q2.getQuestiontitle());
			q.setCategory(q2.getCategory());
			q.setDifficultylevel(q2.getDifficultylevel());
			q.setOption1(q2.getOption1());
			q.setOption2(q2.getOption2());
			q.setOption3(q2.getOption3());
			q.setOption4(q2.getOption4());
			q.setRightanswer(q2.getRightanswer());
			qr.save(q);
			
			return new ResponseEntity<>("Question Updated Successfully", HttpStatus.OK);
			
			
		}
		catch(Exception e) {
			e.printStackTrace();
			return new ResponseEntity<>("Error updating question", HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}

}
