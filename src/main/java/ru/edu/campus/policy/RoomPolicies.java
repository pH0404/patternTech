package ru.edu.campus.policy;

import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

import java.util.Map;

public final class RoomPolicies {
    private RoomPolicies() { }

    public static Map<EventType, RoomSelectionPolicy> standard() {
        return Map.of(
            EventType.LECTURE, RoomPolicies::lecture,
            EventType.EXAM, RoomPolicies::exam,
            EventType.LAB, RoomPolicies::lab,
            EventType.HYBRID, RoomPolicies::hybrid
        );
    }

    private static boolean lecture(Room room, int attendees) {
        return room.type() == RoomType.LECTURE_HALL
            && room.projector() && room.capacity() >= attendees;
    }

    private static boolean exam(Room room, int attendees) {
        return room.type() == RoomType.LECTURE_HALL && room.capacity() >= attendees * 2L;
    }

    private static boolean lab(Room room, int attendees) {
        return room.type() == RoomType.COMPUTER_LAB && room.capacity() >= attendees;
    }

    private static boolean hybrid(Room room, int attendees) {
        return room.type() != RoomType.COMPUTER_LAB
            && room.projector() && room.videoSystem() && room.capacity() >= attendees;
    }
}
