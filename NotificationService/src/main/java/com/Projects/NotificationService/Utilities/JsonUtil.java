package com.Projects.NotificationService.Utilities;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class JsonUtil {
	

	    private final ObjectMapper objectMapper;

	    public String toJson(Object obj) {
	        try {
	            return objectMapper.writeValueAsString(obj);
	        } catch (Exception e) {
	            return "Serialization failed";
	        }
	    }
}
