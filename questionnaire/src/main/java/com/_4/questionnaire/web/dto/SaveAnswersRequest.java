package com._4.questionnaire.web.dto;

import java.util.List;

// DTO containing a session ID and its submitted answers.
public record SaveAnswersRequest(Integer sessionId,List<AnswerRequest> answers) {

}
