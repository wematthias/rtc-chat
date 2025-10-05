package eu.weidenthaler.rtc_chat.sfu.entity;

import lombok.Getter;

@Getter
public class Endpoint {
    private final String id;

    public Endpoint(String id) {
        this.id = id;
    }
}
