package eu.weidenthaler.rtc_chat.sfu.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MediaStream {
    private final String type;
    private final int port;
    private final String protocol;
    private final List<MediaFormat> formats;
    private final String mediaId;
    private final String fingerprint;
    private final String setup;
    private final String direction;
    private final boolean rtcpMux;
    private final boolean rtcpRsize;
    private final String msid;
    private final String iceUfrag;
    private final String icePwd;
    private final List<String> iceOptions;
    private final String connectionType;
    private final String connectionProtocol;
    private final String connectionAddress;
    private final Integer rtcpPort;
    private final String rtcpType;
    private final String rtcpProtocol;
    private final String rtcpAddress;
    private final List<String> candidates;
    private final String ssrc;

    public String getType() {
        return type;
    }

    public String getMediaId() {
        return mediaId;
    }

    public String getFingerprint() {
        return fingerprint;
    }

    public String getIceUfrag() {
        return iceUfrag;
    }

    public String getIcePwd() {
        return icePwd;
    }

    public List<String> getCandidates() {
        return Collections.unmodifiableList(candidates);
    }

    public int getPort() {
        return port;
    }

    public String getConnectionAddress() {
        return connectionAddress;
    }

    public boolean isRtcpMux() {
        return rtcpMux;
    }

    public Integer getRtcpPort() {
        return rtcpPort;
    }

    public String getRtcpAddress() {
        return rtcpAddress;
    }

    public List<MediaFormat> getFormats() {
        return Collections.unmodifiableList(formats);
    }

    public String getDirection() {
        return direction;
    }

    public String getSsrc() {
        return ssrc;
    }

    public String getMsid() {
        return msid;
    }

    private MediaStream(String type, int port, String protocol, List<MediaFormat> formats, String mediaId, String fingerprint, String setup, String direction, boolean rtcpMux, boolean rtcpRsize, String msid, String iceUfrag, String icePwd, List<String> iceOptions, String connectionType, String connectionProtocol, String connectionAddress, Integer rtcpPort, String rtcpType, String rtcpProtocol, String rtcpAddress, List<String> candidates, String ssrc) {
        this.type = type;
        this.port = port;
        this.protocol = protocol;
        this.formats = formats;
        this.mediaId = mediaId;
        this.fingerprint = fingerprint;
        this.setup = setup;
        this.direction = direction;
        this.rtcpMux = rtcpMux;
        this.rtcpRsize = rtcpRsize;
        this.msid = msid;
        this.iceUfrag = iceUfrag;
        this.icePwd = icePwd;
        this.iceOptions = iceOptions;
        this.connectionType = connectionType;
        this.connectionProtocol = connectionProtocol;
        this.connectionAddress = connectionAddress;
        this.rtcpPort = rtcpPort;
        this.rtcpType = rtcpType;
        this.rtcpProtocol = rtcpProtocol;
        this.rtcpAddress = rtcpAddress;
        this.candidates = candidates;
        this.ssrc = ssrc;
    }

    public static class Builder {
        private String type;
        private int port;
        private String protocol;
        private final List<MediaFormat> formats;
        private String mediaId;
        private String fingerprint;
        private String setup;
        private String direction;
        private boolean rtcpMux;
        private boolean rtcpRsize;
        private String msid;
        private String iceUfrag;
        private String icePwd;
        private final List<String> iceOptions;
        private String connectionType;
        private String connectionProtocol;
        private String connectionAddress;
        private Integer rtcpPort;
        private String rtcpType;
        private String rtcpProtocol;
        private String rtcpAddress;
        private final List<String> candidates;
        private String ssrc;

        public Builder() {
            formats = new ArrayList<>();
            iceOptions = new ArrayList<>();
            candidates = new ArrayList<>();
        }

        public Builder type(String type) {
            this.type = type;
            return this;
        }

        public Builder port(int port) {
            this.port = port;
            return this;
        }

        public Builder protocol(String protocol) {
            this.protocol = protocol;
            return this;
        }

        public Builder addFormat(MediaFormat format) {
            formats.add(format);
            return this;
        }

        public Builder mediaId(String mediaId) {
            this.mediaId = mediaId;
            return this;
        }

        public Builder fingerprint(String fingerprint) {
            this.fingerprint = fingerprint;
            return this;
        }

        public Builder setup(String setup) {
            this.setup = setup;
            return this;
        }

        public Builder direction(String direction) {
            this.direction = direction;
            return this;
        }

        public Builder rtcpMux(boolean rtcpMux) {
            this.rtcpMux = rtcpMux;
            return this;
        }

        public Builder rtcpSize(boolean rtcpRsize) {
            this.rtcpRsize = rtcpRsize;
            return this;
        }

        public Builder msid(String msid) {
            this.msid = msid;
            return this;
        }

        public Builder iceUfrag(String iceUfrag) {
            this.iceUfrag = iceUfrag;
            return this;
        }

        public Builder icePwd(String icePwd) {
            this.icePwd = icePwd;
            return this;
        }

        public Builder addIceOption(String iceOption) {
            this.iceOptions.add(iceOption);
            return this;
        }

        public Builder connectionType(String connectionType) {
            this.connectionType = connectionType;
            return this;
        }

        public Builder connectionProtocol(String connectionProtocol) {
            this.connectionProtocol = connectionProtocol;
            return this;
        }

        public Builder connectionAddress(String connectionAddress) {
            this.connectionAddress = connectionAddress;
            return this;
        }

        public Builder rtcpPort(int rtcpPort) {
            this.rtcpPort = rtcpPort;
            return this;
        }

        public Builder rtcpType(String rtcpType) {
            this.rtcpType = rtcpType;
            return this;
        }

        public Builder rtcpProtocol(String rtcpProtocol) {
            this.rtcpProtocol = rtcpProtocol;
            return this;
        }

        public Builder rtcpAddress(String rtcpAddress) {
            this.rtcpAddress = rtcpAddress;
            return this;
        }

        public Builder addCandidate(String candidate) {
            this.candidates.add(candidate);
            return this;
        }

        public Builder ssrc(String ssrc) {
            this.ssrc = ssrc;
            return this;
        }

        public MediaStream build() {
            return new MediaStream(
                    this.type,
                    this.port,
                    this.protocol,
                    this.formats,
                    this.mediaId,
                    this.fingerprint,
                    this.setup,
                    this.direction,
                    this.rtcpMux,
                    this.rtcpRsize,
                    this.msid,
                    this.iceUfrag,
                    this.icePwd,
                    this.iceOptions,
                    this.connectionType,
                    this.connectionProtocol,
                    this.connectionAddress,
                    this.rtcpPort,
                    this.rtcpType,
                    this.rtcpProtocol,
                    this.rtcpAddress,
                    this.candidates,
                    this.ssrc
            );
        }
    }
}
