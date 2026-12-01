package com._4.questionnaire.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com._4.questionnaire.domain.Answer;
import com._4.questionnaire.domain.AnswerRepository;
import com._4.questionnaire.domain.Question;
import com._4.questionnaire.domain.QuestionRepository;
import com._4.questionnaire.domain.Session;
import com._4.questionnaire.domain.SessionRepository;
import com._4.questionnaire.web.dto.AnswerRequest;
import com._4.questionnaire.web.dto.SaveAnswersRequest;
import org.springframework.web.bind.annotation.GetMapping;

// REST controller for retrieving and saving questionnaire answers
@RestController 
@RequestMapping("/rest")
@CrossOrigin 
public class AnswerRestController {
    // Repositories for retrieving and persisting entities
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final SessionRepository sessionRepository;

    // Constructor-based dependency injection
    public AnswerRestController(AnswerRepository answerRepository,
            QuestionRepository questionRepository,
            SessionRepository sessionRepository){
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.sessionRepository = sessionRepository;

    }

    // Returns all answers stored in the database
    @GetMapping("/answers")
    public Iterable<Answer> findAllAnswers() {
        return answerRepository.findAll();
    }
    

     // Saves all answers submitted in the request to the same session
    @PostMapping("/answers")
    public Iterable<Answer> saveAnswers(@RequestBody SaveAnswersRequest request) {
        // Retrieves the session by ID or returns HTTP 404 if not found
        Session session = sessionRepository.findById(request.sessionId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Session not found"));

        // Converts each answer request DTO into an Answer entity
        List<Answer> answers = request.answers().stream()
                .map(answerRequest -> createAnswer(answerRequest, session))
                .toList();

        // Saves all answers to the database
        return answerRepository.saveAll(answers);
    }

    // Creates an Answer entity and associates it with a question and session.
    private Answer createAnswer(AnswerRequest request, Session session) {
        // Retrieves the associated question or returns HTTP 404 if not found
        Question question = questionRepository.findById(request.questionId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Question not found"));

        // Initializes the answer with its associations and text
        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setSession(session);
        answer.setAnswer(request.text());
        return answer;
    }
}
