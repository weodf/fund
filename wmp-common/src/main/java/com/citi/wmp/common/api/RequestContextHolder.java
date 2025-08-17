package com.citi.wmp.common.api;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

public class RequestContextHolder {
    private static final String REQUEST_ID_ATTRIBUTE = "requestId";
    
    public static String getRequestId() {
        RequestAttributes attributes = org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            Object requestId = attributes.getAttribute(REQUEST_ID_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
            return requestId != null ? requestId.toString() : null;
        }
        return null;
    }
    
    public static void setRequestId(String requestId) {
        RequestAttributes attributes = org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            attributes.setAttribute(REQUEST_ID_ATTRIBUTE, requestId, RequestAttributes.SCOPE_REQUEST);
        }
    }
}