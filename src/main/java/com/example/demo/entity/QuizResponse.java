package com.example.demo.entity;

import lombok.Data;

@Data
public class QuizResponse {

	private int id;
	private String response;
	
	
	public QuizResponse(int id, String response) {
		super();
		this.id = id;
		this.response = response;
	}
	
}
