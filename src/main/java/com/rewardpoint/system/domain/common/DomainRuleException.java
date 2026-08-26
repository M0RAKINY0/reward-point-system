package com.rewardpoint.system.domain.common;

public class DomainRuleException extends RuntimeException {

    private final String code;

    public DomainRuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
