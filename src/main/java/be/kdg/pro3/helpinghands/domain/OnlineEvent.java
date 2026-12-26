package be.kdg.pro3.helpinghands.domain;

import jakarta.persistence.Entity;

@Entity
public class OnlineEvent extends Event{
    private String meetingUrl;


    protected OnlineEvent() {

    }

    public OnlineEvent(String title, EventCategory category, String meetingUrl) {
        super(title, category);
        this.meetingUrl = meetingUrl;
    }

    public String getMeetingUrl() {
        return meetingUrl;
    }

    public void setMeetingUrl(String meetingUrl) {
        this.meetingUrl = meetingUrl;
    }
}
