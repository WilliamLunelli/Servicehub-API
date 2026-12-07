package com.servicehub.api.model;

public enum RequestStatus {
    PENDING, ACCEPTED, IN_PROGRESS, COMPLETED, CANCELLED;

    /** Maquina de estados da ordem. COMPLETED e CANCELLED sao terminais. */
    public boolean canChangeTo(RequestStatus next) {
        return switch (this) {
            case PENDING -> next == ACCEPTED || next == CANCELLED;
            case ACCEPTED -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
