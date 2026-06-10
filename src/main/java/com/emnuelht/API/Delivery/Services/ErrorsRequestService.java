package com.emnuelht.API.Delivery.Services;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ErrorsRequestService {
    @Autowired
    private EventLogService eventLogService;

    public Map<String, String> messageErrors(List<ObjectError> errors) {
        Map<String, String> map = new LinkedHashMap<>();
        int i = 0;
        for (ObjectError error : errors) {
            if (error instanceof FieldError fieldError) {
                map.put(fieldError.getField(), fieldError.getDefaultMessage());
            } else {
                map.put("val" + (i++), error.getDefaultMessage());
            }
        }
        eventLogService.logEvent(
                "ERROR",
                "ErrorsRequestService",
                "Erros de validação processados",
                map.toString()
        );
        return map;
    }
}
