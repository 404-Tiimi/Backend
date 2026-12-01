package com._4.questionnaire.web.dto;


// DTO containing the question ID and submitted answer text
public record AnswerRequest(Integer questionId, String text) {

}
