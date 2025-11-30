package models;

public class Reservation {
    private int reservationId;
    private int customerId;
    private int roomId;
    private String checkInDate;
    private String checkOutDate;
    private String status;
    private Integer createdBy; // can be null

    public Reservation(int reservationId, int customerId, int roomId,
                       String checkInDate, String checkOutDate,
                       String status, Integer createdBy) {
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.roomId = roomId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = status;
        this.createdBy = createdBy;
    }

    public int getReservationId() { return reservationId; }
    public int getCustomerId() { return customerId; }
    public int getRoomId() { return roomId; }
    public String getCheckInDate() { return checkInDate; }
    public String getCheckOutDate() { return checkOutDate; }
    public String getStatus() { return status; }
    public Integer getCreatedBy() { return createdBy; }

    @Override
    public String toString() {
        return "Reservation #" + reservationId +
               " | customer_id=" + customerId +
               " | room_id=" + roomId +
               " | " + checkInDate + " → " + checkOutDate +
               " | status=" + status +
               (createdBy != null ? " | created_by=" + createdBy : " | created_by=NULL");
    }
}
