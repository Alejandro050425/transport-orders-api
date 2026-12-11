package com.pase.transport.model;

import java.util.Set;

public enum OrderStatus {
    CREATED,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus next) {
        if (next == null) return false;
        return switch (this) {
            case CREATED -> Set.of(IN_TRANSIT, CANCELLED).contains(next);
            case IN_TRANSIT -> Set.of(DELIVERED, CANCELLED).contains(next);
            case DELIVERED, CANCELLED -> false;
        };
    }
}
