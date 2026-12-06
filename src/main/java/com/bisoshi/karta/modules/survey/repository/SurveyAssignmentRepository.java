package com.bisoshi.karta.modules.survey.repository;

import com.bisoshi.karta.modules.survey.model.SurveyAssignment;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class SurveyAssignmentRepository implements PanacheRepositoryBase<SurveyAssignment, UUID> {

    public List<SurveyAssignment> findByUserId(UUID userId) {
        return list("userId", userId);
    }

    public Optional<SurveyAssignment> findByUserIdAndSurveyId(UUID userId, UUID surveyId) {
        return find("userId = ?1 and surveyId = ?2", userId, surveyId).firstResultOptional();
    }

    public List<SurveyAssignment> findBySurveyId(UUID surveyId) {
        return list("surveyId", surveyId);
    }
}
