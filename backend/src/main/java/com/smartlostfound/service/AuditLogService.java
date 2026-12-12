package com.smartlostfound.service;

import com.smartlostfound.dto.response.AuditLogDto;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.entity.AuditLog;
import com.smartlostfound.entity.User;
import com.smartlostfound.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(User actor, String action, String entityType, Long entityId, String details) {
        AuditLog log = new AuditLog();
        log.setPerformedBy(actor);
        log.setPerformedByEmail(actor != null ? actor.getEmail() : "system");
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLogDto> getRecentUserActivities(Long userId) {
        return auditLogRepository.findTop10ByPerformedByIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(AuditLogDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogDto> getAllAuditLogs(int page, int size) {
        Page<AuditLogDto> logs = auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                .map(AuditLogDto::from);
        return PageResponse.from(logs);
    }
}
