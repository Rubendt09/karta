package com.bisoshi.karta.modules.audit.repository;

import com.bisoshi.karta.modules.audit.model.ActivityLog;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ActivityLogRepository implements PanacheRepositoryBase<ActivityLog, UUID> {

    private static final Sort BY_TIMESTAMP_DESC = Sort.descending("timestamp");

    public List<ActivityLog> findAllByOrderByTimestampDesc() {
        return listAll(BY_TIMESTAMP_DESC);
    }

    public List<ActivityLog> findByUserIdOrderByTimestampDesc(UUID userId) {
        return list("userId", BY_TIMESTAMP_DESC, userId);
    }

    public List<ActivityLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime start, LocalDateTime end) {
        return list("timestamp between ?1 and ?2", BY_TIMESTAMP_DESC, start, end);
    }

    public List<ActivityLog> findByUserIdAndTimestampBetweenOrderByTimestampDesc(UUID userId, LocalDateTime start, LocalDateTime end) {
        return list("userId = ?1 and timestamp between ?2 and ?3", BY_TIMESTAMP_DESC, userId, start, end);
    }

    public List<ActivityLog> findByActionOrderByTimestampDesc(String action) {
        return list("action", BY_TIMESTAMP_DESC, action);
    }

    public List<ActivityLog> findByModuleOrderByTimestampDesc(String module) {
        return list("module", BY_TIMESTAMP_DESC, module);
    }

    public List<ActivityLog> findByModuleAndTimestampBetweenOrderByTimestampDesc(String module, LocalDateTime start, LocalDateTime end) {
        return list("module = ?1 and timestamp between ?2 and ?3", BY_TIMESTAMP_DESC, module, start, end);
    }

    public List<ActivityLog> findByActionAndTimestampBetweenOrderByTimestampDesc(String action, LocalDateTime start, LocalDateTime end) {
        return list("action = ?1 and timestamp between ?2 and ?3", BY_TIMESTAMP_DESC, action, start, end);
    }

    public List<ActivityLog> findByUserIdAndModuleAndTimestampBetweenOrderByTimestampDesc(
            UUID userId, String module, LocalDateTime start, LocalDateTime end) {
        return list("userId = ?1 and module = ?2 and timestamp between ?3 and ?4", BY_TIMESTAMP_DESC, userId, module, start, end);
    }

    public List<ActivityLog> findByUserIdAndActionAndTimestampBetweenOrderByTimestampDesc(
            UUID userId, String action, LocalDateTime start, LocalDateTime end) {
        return list("userId = ?1 and action = ?2 and timestamp between ?3 and ?4", BY_TIMESTAMP_DESC, userId, action, start, end);
    }

    public List<ActivityLog> findByModuleAndActionAndTimestampBetweenOrderByTimestampDesc(
            String module, String action, LocalDateTime start, LocalDateTime end) {
        return list("module = ?1 and action = ?2 and timestamp between ?3 and ?4", BY_TIMESTAMP_DESC, module, action, start, end);
    }

    public List<ActivityLog> findByUserIdAndModuleAndActionAndTimestampBetweenOrderByTimestampDesc(
            UUID userId, String module, String action, LocalDateTime start, LocalDateTime end) {
        return list("userId = ?1 and module = ?2 and action = ?3 and timestamp between ?4 and ?5",
                BY_TIMESTAMP_DESC, userId, module, action, start, end);
    }
}
