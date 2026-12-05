package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.policy.RoomPolicies;
import ru.edu.campus.schedule.LegacyTimetableAdapter;
import ru.edu.campus.schedule.ModernTimetableAdapter;
import ru.edu.campus.schedule.Timetable;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.ReceiptFormatter;

import java.time.LocalDate;
import java.time.LocalTime;

public final class App {
    private static final LocalDate DEMO_DAY = LocalDate.of(2026, 12, 1);

    public static void main(String[] args) {
        String source = args.length > 0 ? args[0] : "legacy";
        String scenario = args.length > 1 ? args[1] : "classic";
        if (args.length > 2 || !(source.equals("legacy") || source.equals("modern"))
                || !(scenario.equals("classic") || scenario.equals("hybrid"))) {
            System.err.println("Usage: App [legacy|modern] [classic|hybrid]");
            System.exit(2);
        }

        Timetable timetable = source.equals("modern")
            ? new ModernTimetableAdapter(new ModernTimetableApi())
            : new LegacyTimetableAdapter(new LegacyTimetableApi());
        BookingService service = new BookingService(DemoData.rooms(), timetable, RoomPolicies.standard());
        ReceiptFormatter formatter = new ReceiptFormatter();

        if (scenario.equals("hybrid")) {
            System.out.println("HYBRID | source=" + source + " | " + DEMO_DAY);
            var free = service.book(request(EventType.HYBRID, 25, "11:00", "12:00", "Dr. Ivanova"));
            var busy = service.book(request(EventType.HYBRID, 25, "09:30", "10:00", "Dr. Ivanova"));
            System.out.println(formatter.format(free));
            System.out.println(formatter.format(busy));
        } else {
            var lecture = service.book(request(EventType.LECTURE, 25, "11:00", "12:00", "Dr. Ivanova"));
            var exam = service.book(request(EventType.EXAM, 21, "11:00", "12:00", "Prof. Petrov"));
            var lab = service.book(request(EventType.LAB, 16, "12:00", "13:00", "Assistant Kim"));
            System.out.println(formatter.format(lecture));
            System.out.println(formatter.format(exam));
            System.out.println(formatter.format(lab));
        }
    }

    private static BookingRequest request(EventType type, int attendees, String start, String end, String organizer) {
        return new BookingRequest(type, attendees, DEMO_DAY, LocalTime.parse(start), LocalTime.parse(end), organizer);
    }
}
