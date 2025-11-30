package models;

public class SecurityEvent {
    private int eventId;
    private Integer userId;
    private String username;
    private String eventType;
    private String eventTime;
    private String details;

    public SecurityEvent(int eventId, Integer userId, String username,
                         String eventType, String eventTime, String details) {
        this.eventId = eventId;
        this.userId = userId;
        this.username = username;
        this.eventType = eventType;
        this.eventTime = eventTime;
        this.details = details;
    }

    public int getEventId() { return eventId; }
    public Integer getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEventType() { return eventType; }
    public String getEventTime() { return eventTime; }
    public String getDetails() { return details; }
}
