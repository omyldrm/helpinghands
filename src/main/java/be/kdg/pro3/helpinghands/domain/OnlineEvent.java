package be.kdg.pro3.helpinghands.domain;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class OnlineEvent extends Event{
    private String platform;
    private String meetingUrl;


    protected OnlineEvent() {

    }

    public OnlineEvent(String title, EventCategory category, String meetingUrl) {
        super(title, category);
        this.meetingUrl = meetingUrl;
    }

}
