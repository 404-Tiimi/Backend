package com._4.questionnaire.web;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com._4.questionnaire.domain.Inquiry;
import com._4.questionnaire.domain.InquiryRepository;
import com._4.questionnaire.domain.Session;
import com._4.questionnaire.domain.SessionRepository;


// REST controller for retrieving inquiries and creating response sessions
@RestController
@RequestMapping("/rest")
@CrossOrigin
public class InquiryRestController {

    // Repositories for retrieving and persisting entities
    private final InquiryRepository iRepository;
    private final SessionRepository sRepository;

    // Constructor-based dependency injection
    public InquiryRestController(
            InquiryRepository iRepository, SessionRepository sRepository) {
        this.iRepository = iRepository;
        this.sRepository = sRepository;
    }

    // Returns all inquiries stored in the database
    @GetMapping("/inquiries")
    public List<Inquiry> findAllInquiriesRest() {
        return (List<Inquiry>) iRepository.findAll();
    }

    // Retrieves an inquiry by its ID
    @GetMapping("/inquiry/{id}")
    public Optional<Inquiry> getOneInquiryRest(@PathVariable(name = "id") Integer id) {
        return iRepository.findById(id);
    }

    // Creates a response session with the current start time
    @PostMapping("/sessions")
    public Session createSession() {
        return sRepository.save(new Session(LocalDateTime.now()));
    }

}
