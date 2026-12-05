package ru.edu.campus.schedule;

import java.time.LocalTime;
import java.util.Objects;

/** A half-open interval [start, end) within one day. */
public record BusyInterval(LocalTime start, LocalTime end) {
    public BusyInterval {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Busy interval start must be before end");
        }
    }
}
