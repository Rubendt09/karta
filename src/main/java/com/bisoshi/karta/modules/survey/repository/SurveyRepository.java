package com.bisoshi.karta.modules.survey.repository;

import com.bisoshi.karta.modules.survey.model.Survey;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class SurveyRepository implements PanacheRepositoryBase<Survey, UUID> {

    public List<Survey> findByActiveTrue() {
        return list("active", true);
    }
}
