package com.Gen.AI.Project.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "tickets")
public class Ticket {

    @Id
    private String id;
    private String originalMessage;
    private String summary;
    private String severity;
    private String category;

    // Getters & Setters
}