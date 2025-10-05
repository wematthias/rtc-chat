package eu.weidenthaler.rtc_chat.sfu.utils;

import java.util.*;

public class SessionDescriptionProtocol {
    private final List<MediaStream> streams;
    private final Set<List<String>> groups;
    private final String fingerprint;
    private final String direction;
    private final List<String> iceOptions;
    private final String iceUfrag;
    private final String icePwd;
    private final String setup;
    private final String username;
    private final int sessionId;
    private final int sessionVersion;
    private final String networkType;
    private final String addressFamily;
    private final String hostAddress;

    private SessionDescriptionProtocol(List<MediaStream> streams, Set<List<String>> groups, String fingerprint, String direction, List<String> iceOptions, String iceUfrag, String icePwd, String setup, String username, int sessionId, int sessionVersion, String networkType, String addressFamily, String hostAddress) {
        this.streams = streams;
        this.groups = groups;
        this.fingerprint = fingerprint;
        this.direction = direction;
        this.iceOptions = iceOptions;
        this.iceUfrag = iceUfrag;
        this.icePwd = icePwd;
        this.setup = setup;
        this.username = username;
        this.sessionId = sessionId;
        this.sessionVersion = sessionVersion;
        this.networkType = networkType;
        this.addressFamily = addressFamily;
        this.hostAddress = hostAddress;
    }

    public List<MediaStream> getStreams() {
        return Collections.unmodifiableList(streams);
    }

    public String getFingerprint() {
        return fingerprint;
    }

    public String getDirection() {
        return direction;
    }

    public Set<List<String>> getGroups() {
        return Collections.unmodifiableSet(groups);
    }

    public Optional<MediaStream> getStreamById(String id) {
        for (MediaStream stream : getStreams()) {
            if (stream.getMediaId().equals(id)) return Optional.of(stream);
        }
        return Optional.empty();
    }

    public String getIceUfrag() {
        return iceUfrag;
    }

    public String getIcePwd() {
        return icePwd;
    }

    public static class Builder {
        private List<MediaStream> streams;
        private Set<List<String>> groups;
        private String fingerprint;
        private String direction;
        private final List<String> iceOptions;
        private String iceUfrag;
        private String icePwd;
        private String setup;
        private String username;
        private int sessionId;
        private int sessionVersion;
        private String networkType;
        private String addressFamily;
        private String hostAddress;

        public Builder() {
            this.streams = new ArrayList<>();
            this.groups = new HashSet<>();
            this.iceOptions = new ArrayList<>();
        }

        public Builder addSteam(MediaStream steam) {
            this.streams.add(steam);
            return this;
        }

        public Builder addGroup(List<String> group) {
            this.groups.add(Collections.unmodifiableList(group));
            return this;
        }

        public Builder fingerprint(String fingerprint) {
            this.fingerprint = fingerprint;
            return this;
        }

        public Builder direction(String direction) {
            this.direction = direction;
            return this;
        }

        public Builder addIceOption(String iceOption) {
            this.iceOptions.add(iceOption);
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

        public Builder setup(String setup) {
            this.setup = setup;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder sessionId(int sessionId) {
            this.sessionId = sessionId;
            return this;
        }

        public Builder sessionVersion(int sessionVersion) {
            this.sessionVersion = sessionVersion;
            return this;
        }

        public Builder networkType(String networkType) {
            this.networkType = networkType;
            return this;
        }

        public Builder addressFamily(String addressFamily) {
            this.addressFamily = addressFamily;
            return this;
        }

        public Builder hostAddress(String hostAddress) {
            this.hostAddress = hostAddress;
            return this;
        }

        public SessionDescriptionProtocol build() {
            return new SessionDescriptionProtocol(
                    this.streams,
                    this.groups,
                    this.fingerprint,
                    this.direction,
                    this.iceOptions,
                    this.iceUfrag,
                    this.icePwd,
                    this.setup,
                    this.username,
                    this.sessionId,
                    this.sessionVersion,
                    this.networkType,
                    this.addressFamily,
                    this.hostAddress
            );
        }
    }
}
