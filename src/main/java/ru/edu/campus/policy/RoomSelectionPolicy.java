package ru.edu.campus.policy;

import ru.edu.campus.model.Room;

@FunctionalInterface
public interface RoomSelectionPolicy {
    boolean isSuitable(Room room, int attendees);
}
