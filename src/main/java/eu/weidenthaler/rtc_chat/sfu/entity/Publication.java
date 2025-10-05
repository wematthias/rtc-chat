package eu.weidenthaler.rtc_chat.sfu.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Builder
public class Publication {
    private String id;
    private String publisherEndpointId;
    private String type;
    @Setter
    private String state;
}
