package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes.SdesChunk;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes.SdesPacket;

import java.util.ArrayList;
import java.util.List;

public class SdesParser implements RtcpParser<SdesPacket> {

    private final SdesChunkParser chunkParser;

    public SdesParser() {
        chunkParser = new SdesChunkParser();
    }

    @Override
    public ParseResult<SdesPacket> parse(byte[] message, int offset) {
        int packetLength = (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        int sourceCount = message[offset] & 0b0001_1111;
        List<SdesChunk> chunkList = new ArrayList<>();
        int position = offset + 4;
        while (chunkList.size() < sourceCount) {
            ParseResult<SdesChunk> chunkParsingResult = chunkParser.parse(message, position);
            chunkList.add(chunkParsingResult.packet());
            position = chunkParsingResult.nextOffset();
        }
        return new ParseResult<>(new SdesPacket.Builder()
                .chunk(chunkList)
                .build(), 4 * (1 + packetLength));
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        int pt = message[offset + 1] & 0xff;
        return pt == SdesPacket.PT;
    }
}
