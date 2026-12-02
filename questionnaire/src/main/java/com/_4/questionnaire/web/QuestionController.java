package com._4.questionnaire.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;


import com._4.questionnaire.domain.Inquiry;
import com._4.questionnaire.domain.InquiryRepository;
import com._4.questionnaire.domain.Question;

import jakarta.servlet.http.HttpServletRequest;

// MVC controller for displaying and managing inquiries and their questions
@Controller 
public class QuestionController {

    // Repository for retrieving and persisting inquiries
    private InquiryRepository iRepository;
    
    // Constructor-based dependency injection
    public QuestionController (InquiryRepository iRepository){
        
        this.iRepository = iRepository;
       
    }

    // Displays the home page with all inquiries
    @RequestMapping(value = "/")
    public String index(Model model){
        model.addAttribute("inquiries", iRepository.findAll());
        return "index.html"; // index
    }

    // Displays the form for creating a new inquiry
    @RequestMapping(value = "/inquiry")
    public String inquiry(){
        return "inquiry.html"; // inquiry.html
    }

    // Displays the REST API documentation
    @RequestMapping(value = "/restdocumentation")
    public String restDocumentation(){
        return "restdocumentation"; // restdocumentation.html
    }

    // Displays the details of an inquiry
    @RequestMapping (value = "/view/{id}")
    public String viewInquiry(@PathVariable ("id") Integer id ,Model model){
        Inquiry inquiry = iRepository.findById(id).orElse(null);
        model.addAttribute("inquiry", inquiry);
        return "inquirydetails"; // inquirydetail.html
    }

    // Handles the form submission for creating an inquiry.
    // Reads raw form values using getParameterValues to prevent
    // @RequestParam from splitting individual values at commas.
    @RequestMapping(value = "/add",method=RequestMethod.POST)
    public String add(@RequestParam("title") String title, 
    @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "createDate", required = false) String createDate,
            @RequestParam(value = "deadlineDate", required = false) String deadlineDate,
            HttpServletRequest request){
        return add(title,
                    description, createDate, deadlineDate,
                request.getParameterValues("questions"),
                request.getParameterValues("types"),
                request.getParameterValues("options"));
    }

    

    // Creates an inquiry and its non-blank questions from submitted form values
    String add(String title, String description, String createDate, String deadlineDate,
                String[] questions, String[] types, String[] options) {
        
        // Initialize a new inquiry with the submitted title
        // and the current date as its creation date.
        Inquiry inquiry = new Inquiry();
        inquiry.setTitle(title);
       inquiry.setDescription(description == null || description.isBlank() ? null : description.trim());
        inquiry.setCreateDate(createDate == null || createDate.isBlank()
                ? LocalDate.now() : LocalDate.parse(createDate));
        inquiry.setDeadlineDate(deadlineDate == null || deadlineDate.isBlank()
                ? null : LocalDate.parse(deadlineDate));

        // Check whether the form contains any question fields
        if (questions != null) {

            // Process each submitted question using its array index
            for (int i = 0; i < questions.length; i++) {
                String questionText = questions[i];

                // Ignore missing or blank questions to prevent
                // empty question entities from being created
                if (questionText != null && !questionText.isBlank()) {

                    // Create a question and remove unnecessary
                    // whitespace from the beginning and end
                    Question question = new Question();
                    question.setQuestion(questionText.trim());

                    // Retrieve the corresponding type and options
                    // using the same index as the question text.
                    // valueAt() safely handles missing array values.
                    applyTypeAndOptions(question, valueAt(types, i), valueAt(options, i));

                    // Associate the question with the inquiry and 
                    // maintain both sides of the entity relationship.
                    inquiry.addQuestion(question);
                }
            }
        }

        // Persist the inquiry and its associated questions.
        // CascadeType.ALL allows the questions to be saved
        // without calling QuestionRepository separately.
        iRepository.save(inquiry);

        // Redirect to the home page after successful creation.
        return "redirect:/"; 
    }

    // Handles the form submission for updating an existing inquiry.
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public String save(@RequestParam("id") Integer inquiryId,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "createDate", required = false) String createDate,
            @RequestParam(value = "deadlineDate", required = false) String deadlineDate,
            HttpServletRequest request) {

        return save(inquiryId, title,
            description, createDate, deadlineDate,
                request.getParameterValues("questions"),
                request.getParameterValues("types"),
                request.getParameterValues("options"));
    }

    // Updates an inquiry and synchronizes its questions 
    // with the questions submitted through the editing form
    String save(Integer inquiryId, String title,
                String description, String createDate, String deadlineDate,
                String[] questions, String[] types, String[] options) {

        // Retrieve the existing inquiry from the database.
        // Throw an exception if the inquiry does not exist.
        Inquiry inquiry = iRepository.findById(inquiryId).orElseThrow();

        // Update the inquiry title without creating a new inquiry.
        inquiry.setTitle(title);

        inquiry.setDescription(description == null || description.isBlank() ? null : description.trim());
        if (createDate != null && !createDate.isBlank()) {
            inquiry.setCreateDate(LocalDate.parse(createDate));
        }
        inquiry.setDeadlineDate(deadlineDate == null || deadlineDate.isBlank()
                ? null : LocalDate.parse(deadlineDate));
        
        // Retrueve the current list of associated questions.
        List<Question> existingQuestions = inquiry.getQuestions();

        // Tracks the number of valid submitted questions processed.
        // Unlike the form array index, this counter does not
        // increase when a blank question is encountered
        int questionIndex = 0;

        // Check whether the submitted form contains questions
        if (questions != null) {

            // Iterate through the original submitted form values.
            // Index i identifies the corresponding question,
            // type and options in their respective arrays.
            for (int i = 0; i < questions.length; i++) {
                String questionText = questions[i];

                // Skip missing or blank questions without
                // advancing the existing question index.
                if (questionText == null || questionText.isBlank()) {
                    continue;
                }

                // Remove the leading and trailing whitespace.
                String updatedText = questionText.trim();
                Question question;

                // Reuse an existing question when one is available
                // at the current position in the inquiry´s list.
                // This preserves the existing question´s database ID.
                if (questionIndex < existingQuestions.size()) {
                    question = existingQuestions.get(questionIndex);

                    // Update the question text only if it has changed
                    if (!updatedText.equals(question.getQuest())) {
                        question.setQuestion(updatedText);
                    }
                } else {

                    // Create a new question when the submitted form
                    // contains more valid questions than the inquiry
                    // currently has
                    question = new Question();
                    question.setQuestion(updatedText);

                    // Add the new question to the inquiry and
                    // establish the bidirectional relationship
                    inquiry.addQuestion(question);
                }

                // Update the question type and options using the
                // original form index to retrieve matching values.
                applyTypeAndOptions(question, valueAt(types, i), valueAt(options, i));
                
                // Advance to the next existing question only after
                // successfully processing a non-blank question
                questionIndex++;
            }
        }

        // Remove surplus questions when the updated form contains
        // fewer valid questions the the existing inquiry.
        // Iterate backwards to avoid index shifting during removal.
        // JPA orphanRemoval deletes the removed question entities
        // from the database when the changes are persisted
        for (int i = existingQuestions.size() - 1; 
                i >= questionIndex; i--) {
            inquiry.removeQuestion(existingQuestions.get(i));
        }


        // Persist the updated inquiry and its associated questions.
        // Cascading handles the presistance of new and updated questions.
        iRepository.save(inquiry);

        // Redirect to the home page after successful modification.
        return "redirect:/";
    }

    // Placeholder for inquiry deletion; currently only redirects to the home page.
    @RequestMapping(value = "/delete/{_id}", method = RequestMethod.GET)
    public String deleteInquiry(@PathVariable("_id") Long inquiryId, Model model){
        return "redirect:/"; // redirect to default page
    }

    // Loads an existing inquiry into the editing form.
    @RequestMapping(value="/edit/{_id}")
    public String editInquiry(@PathVariable("_id") Integer inquiryId, Model model){
        Inquiry inquiry = iRepository.findById(inquiryId).orElseThrow();
        model.addAttribute("inquiry", inquiry);
        return "inquiry";
    }

    // Sets the question type and processes the associated answer options.
    private void applyTypeAndOptions(Question q, String type, String optionsText) {
        
        // Set the question type to radio if explicitly selected.
        // Otherwise, default to a text-based question.
        q.setType(Question.TYPE_RADIO.equals(type) ? Question.TYPE_RADIO : Question.TYPE_TEXT);
        
        // Clear existing options to prevent outdated or duplicate options
        // when editing a question or changing its type.
        q.getOptions().clear();

        // Process answer options only for radio-button questions
        // and only when option text has been provided.
        if (Question.TYPE_RADIO.equals(type) && optionsText != null) {

            // Split the submitted option text into individual lines.
            // Each line represents a separate selectable answer option.
            // The \\R regex supports different line break formats.
            for (String line : optionsText.split("\\R")) {

                // Ignore empty or whitespace-only lines to prevent
                // blank answer options from being stored.
                if (!line.isBlank()) {

                    // Remove leading and trailing whitespace before
                    // adding the option to the question´s option list.
                    q.getOptions().add(line.trim());
                }
            }
        }
    }

    // Returns a form value safely when the array or requested entry is missing
    private static String valueAt(String[] values, int index) {
        return values != null && index < values.length ? values[index] : null;
    }

}
