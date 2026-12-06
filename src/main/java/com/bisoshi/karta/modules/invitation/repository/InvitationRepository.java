package com.bisoshi.karta.modules.invitation.repository;

import com.bisoshi.karta.modules.invitation.model.Invitation;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class InvitationRepository implements PanacheRepositoryBase<Invitation, UUID> {

    public Optional<Invitation> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    public List<Invitation> findByProjectId(UUID projectId) {
        return list("projectId", projectId);
    }

    public List<Invitation> findByInvitedBy(UUID invitedBy) {
        return list("invitedBy", invitedBy);
    }

    public Optional<Invitation> findByEmailAndProjectId(String email, UUID projectId) {
        return find("email = ?1 and projectId = ?2", email, projectId).firstResultOptional();
    }
}
