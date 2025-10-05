package eu.weidenthaler.rtc_chat.sfu.valueobject;

import java.util.List;

public record RuntimeTransportSpec(
        List<RuntimeComponentSpec> components
) {}

