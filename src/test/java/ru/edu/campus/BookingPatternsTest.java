package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;
import ru.edu.campus.policy.RoomPolicies;
import ru.edu.campus.policy.RoomSelectionPolicy;
import ru.edu.campus.schedule.LegacyTimetableAdapter;
import ru.edu.campus.schedule.ModernTimetableAdapter;
import ru.edu.campus.schedule.Timetable;
import ru.edu.campus.service.BookingService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingPatternsTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    @Test
    void hybridSelectsSmallestFreeEquippedRoom() {
        assertEquals("A101", room(service(legacy()), request(EventType.HYBRID, "11:00", "12:00")));
    }

    @Test
    void hybridSkipsRoomBlockedByTimetable() {
        assertEquals("E201", room(service(legacy()), request(EventType.HYBRID, "09:30", "10:00")));
    }

    @Test
    void hybridSkipsRoomWithExistingBooking() {
        BookingService service = service(legacy());
        BookingRequest hybrid = request(EventType.HYBRID, "11:00", "12:00");
        assertEquals("A101", room(service, hybrid));
        assertEquals("E201", room(service, hybrid));
    }

    @Test
    void hybridRequiresBothDevicesAndSufficientSeatsAndRejectsLabs() {
        var rooms = List.of(
            new Room("TOO_SMALL", RoomType.LECTURE_HALL, 24, true, true),
            new Room("COMPUTER_LAB", RoomType.COMPUTER_LAB, 25, true, true),
            new Room("NO_PROJECTOR", RoomType.LECTURE_HALL, 25, false, true),
            new Room("NO_VIDEO", RoomType.LECTURE_HALL, 25, true, false),
            new Room("SEMINAR", RoomType.SEMINAR_ROOM, 25, true, true),
            new Room("LARGER", RoomType.LECTURE_HALL, 30, true, true)
        );
        BookingService service = new BookingService(rooms, (roomId, date) -> List.of(), RoomPolicies.standard());
        assertEquals("SEMINAR", room(service, request(EventType.HYBRID, "11:00", "12:00")));
    }

    @Test
    void bothSourcesSelectSameRoomForFreeHybridSlot() {
        assertSameRoomForBothSources("A101", request(EventType.HYBRID, "11:00", "12:00"));
    }

    @Test
    void bothSourcesRespectConflictAndAllowAdjacentInterval() {
        assertSameRoomForBothSources("E201", request(EventType.HYBRID, "09:30", "10:00"));
        assertSameRoomForBothSources("A101", request(EventType.LECTURE, "10:30", "11:00"));
    }

    @Test
    void injectedPolicyCanSelectADifferentRoom() {
        RoomSelectionPolicy seminarOnly = (room, attendees) ->
            room.type() == RoomType.SEMINAR_ROOM && room.capacity() >= attendees;
        var policies = Map.of(EventType.LECTURE, seminarOnly);
        var service = new BookingService(DemoData.rooms(), legacy(), policies);
        var lecture = new BookingRequest(EventType.LECTURE, 20, DAY,
            LocalTime.of(11, 0), LocalTime.of(12, 0), "Test Organizer");

        assertEquals("C301", room(service, lecture));
        assertEquals(1, service.allBookings().size());
    }

    private static void assertSameRoomForBothSources(String expected, BookingRequest request) {
        assertEquals(expected, room(service(legacy()), request), "Legacy provider");
        assertEquals(expected, room(service(new ModernTimetableAdapter(new ModernTimetableApi())), request),
            "Modern provider");
    }

    private static BookingService service(Timetable timetable) {
        return new BookingService(DemoData.rooms(), timetable, RoomPolicies.standard());
    }

    private static Timetable legacy() {
        return new LegacyTimetableAdapter(new LegacyTimetableApi());
    }

    private static BookingRequest request(EventType type, String start, String end) {
        return new BookingRequest(type, 25, DAY, LocalTime.parse(start), LocalTime.parse(end), "Test Organizer");
    }

    private static String room(BookingService service, BookingRequest request) {
        return service.book(request).room().id();
    }
}
