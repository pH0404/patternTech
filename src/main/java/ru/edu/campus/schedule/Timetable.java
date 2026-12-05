package ru.edu.campus.schedule;

import java.time.LocalDate;
import java.util.List;

public interface Timetable {
    /** Returns the busy intervals for this room and day, or an empty list if there are none. */
    List<BusyInterval> busyIntervals(String roomId, LocalDate date);
}
