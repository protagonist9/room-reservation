package edu.campus.rooms.room;

public enum RoomCategory {
    STUDY_ROOM(false),
    LABORATORY(true);

    private final boolean approvalRequired;

    RoomCategory(boolean approvalRequired) {
        this.approvalRequired = approvalRequired;
    }

    public boolean isApprovalRequired() {
        return approvalRequired;
    }
}
