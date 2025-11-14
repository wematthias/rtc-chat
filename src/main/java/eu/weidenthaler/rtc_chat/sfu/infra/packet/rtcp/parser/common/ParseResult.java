package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common;

public record ParseResult<T>(T packet, int nextOffset) {}
