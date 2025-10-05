package eu.weidenthaler.rtc_chat.sfu.valueobject;

import java.util.List;

public record TransportSpec(
        TransportMetadata transportMetadata,
        BundleGroup bundleGroup,
        List<LocalComponentSpec> components
){}
