package com.Gen.AI.Project.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
@Document(collection = "security_alerts")
public class SecurityAlert {

	 @Id
	    private String id;

	    private String repository;
	    private String alertType;
	    private String dependency;
	    private String vulnerability;

	    private String riskSummary;
	    private String technicalImpact;
	    private String businessImpact;
	    private String recommendedFix;
	    private List<FixStep> fixSteps;
	    private String priorityLevel;
	    private int confidenceScore;

	    private LocalDateTime analyzedAt;

}