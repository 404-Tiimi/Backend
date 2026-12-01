package com._4.questionnaire.domain;

import org.springframework.data.repository.CrudRepository;

// Repository for managing question entities
public interface QuestionRepository extends CrudRepository <Question, Integer>{

}
