package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Entity.AuditLogEntity;
import com.emnuelht.API.Delivery.Repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {
    @Autowired
    private AuditLogRepository auditLogRepository;

    public void createLog(String userId, String action, String actionType, String description, String details, String status) {
        AuditLogEntity auditLogEntity = new AuditLogEntity();
        auditLogEntity.setUserId(userId);
        auditLogEntity.setAction(action);
        auditLogEntity.setActionType(actionType);
        auditLogEntity.setDescription(description);
        auditLogEntity.setDetails(details);
        auditLogEntity.setStatus(status);
        auditLogRepository.save(auditLogEntity);
    }
}
