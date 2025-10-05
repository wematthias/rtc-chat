package eu.weidenthaler.rtc_chat.sfu.utils;

import java.util.ArrayList;
import java.util.List;

public class MediaFormat {
    private final int id;
    private final String format;
    private final List<String> rctpFeedback;
    private final Integer rtxFormatId;
    private final Integer maxFr;
    private final Integer maxFs;

    public int getId() {
        return id;
    }

    public String getFormat() {
        return format;
    }

    private MediaFormat(int id, String format, List<String> rctpFeedback, Integer rtxFormatId, Integer maxFr, Integer maxFs) {
        this.id = id;
        this.format = format;
        this.rctpFeedback = rctpFeedback;
        this.rtxFormatId = rtxFormatId;
        this.maxFr = maxFr;
        this.maxFs = maxFs;
    }

    public static class Builder {
        private int id;
        private String format;
        private final List<String> rctpFeedback;
        private Integer rtxFormatId;
        private Integer maxFr;
        private Integer maxFs;

        Builder() {
            rctpFeedback = new ArrayList<>();
        }

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder format(String format) {
            this.format = format;
            return this;
        }

        public Builder addFeedback(String feedback) {
            rctpFeedback.add(feedback);
            return this;
        }

        public Builder rtxFormatId(int rtxFormatId) {
            this.rtxFormatId = rtxFormatId;
            return this;
        }

        public Builder maxFs(int maxFs) {
            this.maxFs = maxFs;
            return this;
        }

        public Builder maxFr(int maxFr) {
            this.maxFr = maxFr;
            return this;
        }

        public MediaFormat build() {
            return new MediaFormat(
                    this.id,
                    this.format,
                    this.rctpFeedback,
                    this.rtxFormatId,
                    this.maxFr,
                    this.maxFs
            );
        }
    }
}
