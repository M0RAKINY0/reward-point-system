package com.rewardpoint.system.application.exception;

public class ResourceNotFoundException extends RewardApplicationException {

    public ResourceNotFoundException(String resource, Object identifier) {
        super("RESOURCE_NOT_FOUND", resource + " not found: " + identifier, 404);
    }
}
