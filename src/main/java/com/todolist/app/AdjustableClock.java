package com.todolist.app;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/** Clock that can be moved relative to another clock while sample data is loaded. */
class AdjustableClock extends Clock {

    private final Clock base;
    private Duration offset = Duration.ZERO;

    AdjustableClock(Clock base) {
        this.base = base;
    }

    void setOffset(Duration offset) {
        this.offset = offset;
    }

    @Override
    public Instant instant() {
        return base.instant().plus(offset);
    }

    @Override
    public ZoneId getZone() {
        return base.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        AdjustableClock copy = new AdjustableClock(base.withZone(zone));
        copy.setOffset(offset);
        return copy;
    }
}
