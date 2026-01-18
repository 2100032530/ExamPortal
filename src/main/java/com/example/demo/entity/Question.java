package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
@JsonPropertyOrder({"id", "questiontitle", "option1", "option2", "option3", "option4", "rightanswer", "category", "difficultylevel" })
public class Question {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;
	private String Questiontitle;
	private String option1;
	private String option2;
	private String option3;
	private String option4;
	private String rightanswer;
	private String category;
	private String difficultylevel;
}
