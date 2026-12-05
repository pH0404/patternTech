package ru.edu.campus.service;

import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.policy.RoomPolicies;
import ru.edu.campus.policy.RoomSelectionPolicy;
import ru.edu.campus.schedule.BusyInterval;
import ru.edu.campus.schedule.LegacyTimetableAdapter;
import ru.edu.campus.schedule.Timetable;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class BookingService {
    private final List<Room> rooms;
    private final Timetable timetable;
    private final Map<EventType, RoomSelectionPolicy> roomPolicies;
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    /** Compatibility constructor for callers of the starter project. */
    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this(rooms, new LegacyTimetableAdapter(legacyApi), RoomPolicies.standard());
    }

    public BookingService(List<Room> rooms, Timetable timetable,
                          Map<EventType, RoomSelectionPolicy> roomPolicies) {
        this.rooms = List.copyOf(rooms);
        this.timetable = Objects.requireNonNull(timetable, "timetable");
        this.roomPolicies = Map.copyOf(roomPolicies);
    }

    public Booking book(BookingRequest request) {
        RoomSelectionPolicy policy = roomPolicies.get(request.type());
        if (policy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + request.type());
        }

        Room room = rooms.stream()
            .filter(candidate -> policy.isSuitable(candidate, request.attendees()))
            .filter(candidate -> isFree(candidate, request))
            .min(Comparator.comparingInt(Room::capacity))
            .orElseThrow(() -> new IllegalStateException("No suitable room available"));

        Booking booking = new Booking(nextId++, room, request);
        bookings.add(booking);
        System.out.println("[notification] Confirmed " + booking.id()
            + " for " + request.organizer());
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                System.out.println("[notification] Cancelled " + removed.id());
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private boolean isFree(Room room, BookingRequest request) {
        for (BusyInterval interval : timetable.busyIntervals(room.id(), request.date())) {
            if (overlap(request.start(), request.end(), interval.start(), interval.end())) {
                return false;
            }
        }
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && overlap(request.start(), request.end(),
                               current.request().start(), current.request().end())) {
                return false;
            }
        }
        return true;
    }

    private boolean overlap(LocalTime firstStart, LocalTime firstEnd,
                            LocalTime secondStart, LocalTime secondEnd) {
        // Intervals are half-open: [start, end). Adjacent events do not collide.
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}
