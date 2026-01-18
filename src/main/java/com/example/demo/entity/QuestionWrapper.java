package com.example.demo.entity;

import lombok.Data;

@Data
public class QuestionWrapper {
	
	private int id;
	private String Questiontitle;
	private String option1;
	private String option2;
	private String option3;
	private String option4;
	public QuestionWrapper(int id, String questiontitle, String option1, String option2, String option3,
			String option4) {
		super();
		this.id = id;
		Questiontitle = questiontitle;
		this.option1 = option1;
		this.option2 = option2;
		this.option3 = option3;
		this.option4 = option4;
	}

	
	

}
