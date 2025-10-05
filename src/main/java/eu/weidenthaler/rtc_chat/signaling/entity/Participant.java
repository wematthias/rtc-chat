package eu.weidenthaler.rtc_chat.signaling.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Participant {

    private final String id;
    @Setter
    @Getter
    private String state;
    private final String name;

    public Participant(String id, String name) {
        this.id = id;
        this.name = name;
    }
}
