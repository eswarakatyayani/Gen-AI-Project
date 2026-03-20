package com.Gen.AI.Project.Repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.Gen.AI.Project.model.SecurityAlert;

public interface SecurityAlertRepository extends MongoRepository<SecurityAlert, String> {
}