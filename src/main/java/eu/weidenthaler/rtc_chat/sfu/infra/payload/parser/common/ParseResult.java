package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common;

public record ParseResult<T>(T packet, int nextOffset) {}
