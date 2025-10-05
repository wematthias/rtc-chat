package eu.weidenthaler.rtc_chat.sfu.valueobject;

import java.util.Set;

public record BundleGroup(
        Set<String> mids
) {
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("BUNDLE");
        for (String mid : mids) {
            sb.append(" ").append(mid);
        }
        return sb.toString();
    }
}
