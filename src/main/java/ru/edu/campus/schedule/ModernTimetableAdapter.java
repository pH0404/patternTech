package ru.edu.campus.schedule;

import ru.edu.campus.external.ModernTimetableApi;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class ModernTimetableAdapter implements Timetable {
    private final ModernTimetableApi api;

    public ModernTimetableAdapter(ModernTimetableApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @Override
    public List<BusyInterval> busyIntervals(String roomId, LocalDate date) {
        return api.occupiedSlots(date).stream()
            .filter(slot -> roomId.equals(slot.roomId()) && date.equals(slot.date()))
            .map(slot -> new BusyInterval(slot.start(), slot.end()))
            .toList();
    }
}
