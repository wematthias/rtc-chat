package eu.weidenthaler.rtc_chat.sfu.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
public class Consumer {
    private String id;
    private String subscriberEndpointId;
    private String publicationId;
    private String type;
    @Setter
    private String state;
}
