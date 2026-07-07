package com.sebag.itsm.application.ticket;

public record PriorityPolicyResponse(
        String code,
        long responseTargetHours,
        long resolutionTargetHours
) {
}
