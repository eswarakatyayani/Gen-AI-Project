package com.Gen.AI.Project.service;

import com.Gen.AI.Project.Repository.SecurityAlertRepository;
import com.Gen.AI.Project.model.FixStep;
import com.Gen.AI.Project.model.SecurityAlert;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AIService {

	private static final String OLLAMA_ENDPOINT = "http://localhost:11434/api/generate";

	@Autowired
	private SecurityAlertRepository repository;

	@SuppressWarnings({ "unchecked"})
	
	public SecurityAlert analyzeAlert(Map<String, Object> inputPayload) throws Exception {

		ObjectMapper mapper = new ObjectMapper();

		String alertJson = mapper.writeValueAsString(inputPayload);

		String prompt = """
				You are a senior DevSecOps engineer.
				
				Give 2 or more points in fix steps.

				Return STRICTLY valid JSON.
				Do NOT include explanations.
				Do NOT include markdown.
				Do NOT include any text outside JSON.

				Return format:
				{
				  "riskSummary": "",
				  "technicalImpact": "",
				  "businessImpact": "",
				  "recommendedFix": "",
				  "fixSteps": [],
				  "priorityLevel": "",
				  "confidenceScore": 0
				}

				Alert:
				""" + alertJson;

		Map<String, Object> requestMap = new HashMap<>();
		requestMap.put("model", "llama3:latest");
		requestMap.put("prompt", prompt);
		requestMap.put("stream", false);

		String requestBody = mapper.writeValueAsString(requestMap);

		HttpClient client = HttpClient.newHttpClient();

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(OLLAMA_ENDPOINT))
				.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(requestBody))
				.build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		Map<String, Object> outer = mapper.readValue(response.body(), Map.class);

		String aiText = outer.get("response").toString().trim();

		Map<String, Object> structured = mapper.readValue(aiText, Map.class);

		SecurityAlert alert = new SecurityAlert();

		alert.setRepository((String) inputPayload.get("repository"));
		alert.setAlertType((String) inputPayload.get("alertType"));
		alert.setDependency((String) inputPayload.get("dependency"));
		alert.setVulnerability((String) inputPayload.get("vulnerability"));

		alert.setRiskSummary((String) structured.get("riskSummary"));
		alert.setTechnicalImpact((String) structured.get("technicalImpact"));
		alert.setBusinessImpact((String) structured.get("businessImpact"));
		alert.setRecommendedFix((String) structured.get("recommendedFix"));
		alert.setFixSteps((java.util.List<FixStep>) structured.get("fixSteps"));
		alert.setPriorityLevel((String) structured.get("priorityLevel"));

		Object confidenceObj = structured.get("confidenceScore");

		if (confidenceObj instanceof Number) {
			alert.setConfidenceScore(((Number) confidenceObj).intValue());
		} else {
			alert.setConfidenceScore(0); // fallback
		}

		alert.setAnalyzedAt(LocalDateTime.now());

		repository.save(alert);

		return alert;
	}
}
