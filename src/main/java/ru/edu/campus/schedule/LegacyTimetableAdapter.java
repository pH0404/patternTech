package ru.edu.campus.schedule;

import ru.edu.campus.external.LegacyTimetableApi;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class LegacyTimetableAdapter implements Timetable {
    private final LegacyTimetableApi api;

    public LegacyTimetableAdapter(LegacyTimetableApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @Override
    public List<BusyInterval> busyIntervals(String roomId, LocalDate date) {
        String text = api.loadBusyHours(date.toString()).getOrDefault(roomId, "");
        if (text.isBlank()) {
            return List.of();
        }

        return Arrays.stream(text.split(";"))
            .map(LegacyTimetableAdapter::parseInterval)
            .toList();
    }

    private static BusyInterval parseInterval(String interval) {
        String[] times = interval.split("-", -1);
        if (times.length != 2) {
            throw new IllegalArgumentException("Invalid legacy busy interval: " + interval);
        }
        return new BusyInterval(LocalTime.parse(times[0].trim()), LocalTime.parse(times[1].trim()));
    }
}
