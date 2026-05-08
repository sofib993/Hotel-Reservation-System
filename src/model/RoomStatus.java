package model;

/**
 * Room availability status.
 */
public enum RoomStatus {
    AVAILABLE,
    OCCUPIED;

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
