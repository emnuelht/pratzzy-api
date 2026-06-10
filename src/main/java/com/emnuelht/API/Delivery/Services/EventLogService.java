package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Entity.EventLogEntity;
import com.emnuelht.API.Delivery.Repository.EventLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EventLogService {
    @Autowired
    private EventLogRepository eventLogRepository;

    public void logEvent(String eventType, String source, String message, String details, String userId) {
        EventLogEntity event = new EventLogEntity();
        event.setEventType(eventType);
        event.setSource(source);
        event.setMessage(message);
        event.setDetails(details);
        event.setUserId(userId);
        eventLogRepository.save(event);
    }

    // Sobrecarga para eventos sem userId
    public void logEvent(String eventType, String source, String message, String details) {
        logEvent(eventType, source, message, details, null);
    }
}
