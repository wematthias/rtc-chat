package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.bye;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpPacket;
import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class ByePacket extends RtcpPacket {
    private static final int PADDING = 0;
    public static final int PT = 203;
    private static final int BITS_IN_BYTE = 8;

    private final List<Integer> ssrc;
    private final String reason;

    public static class Builder {
        private List<Integer> ssrc;
        private String reason;

        public Builder ssrc(List<Integer> ssrc) {
            this.ssrc = ssrc;
            return this;
        }

        public Builder reason(String reason) {
            this.reason = reason;
            return this;
        }

        public ByePacket build() {
            return new ByePacket(this);
        }
    }

    private ByePacket(Builder builder) {
        ssrc = builder.ssrc;
        reason = builder.reason;
    }

    @Override
    public byte[] getMessage() {
        int reasonSectionLengthBytes = 0;
        byte[] reasonBytes = null;
        if (reason != null) {
            reasonBytes = reason.getBytes(StandardCharsets.UTF_8);
            int reasonPaddingBytes = (reasonBytes.length + 1) % 4 == 0 ? 0 : 4 - (reasonBytes.length + 1) % 4;
            reasonSectionLengthBytes = 1 + reasonBytes.length + reasonPaddingBytes;
        }
        ByteBuilder bb = new ByteBuilder(4 + ssrc.size() * 4 + reasonSectionLengthBytes);
        bb.setInt(0, 2, VERSION);
        bb.setInt(2, 3, PADDING);
        bb.setInt(3, 8, ssrc.size());
        bb.setInt(8, 16, PT);
        bb.setInt(16, 32, ssrc.size() + reasonSectionLengthBytes / 4);
        for (int i = 0; i < ssrc.size(); i++) {
            bb.setInt(32 + 32 * i, 64 + 32 * i, ssrc.get(i));
        }
        if (reason != null) {
            bb.setInt(32 + 32 * ssrc.size(), 40 + 32 * ssrc.size(), reasonBytes.length);
            bb.setBytes(40 + 32 * ssrc.size(), 40 + 32 * ssrc.size() + 8 * reasonBytes.length, reasonBytes);
        }
        return bb.get();
    }

    public List<Integer> getSsrc() {
        return ssrc;
    }

    public String getReason() {
        return reason;
    }
}
