package edu.campus.rooms.room;

public record RoomView(Long id, String name, RoomCategory category, int capacity, boolean active) {

    public static RoomView from(Room room) {
        return new RoomView(room.getId(), room.getName(), room.getCategory(), room.getCapacity(), room.isActive());
    }
}
