package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum SdesType {
    CNAME(1),
    NAME(2),
    EMAIL(3),
    PHONE(4),
    LOC(5),
    TOOL(6),
    NOTE(7),
    PRIV(8);

    private final int code;

    private static final Map<Integer, SdesType> LOOKUP =
            Arrays.stream(values()).collect(Collectors.toMap(SdesType::code, Function.identity()));

    SdesType(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public static Optional<SdesType> fromCode(int code) {
        return Optional.ofNullable(LOOKUP.get(code));
    }
}
