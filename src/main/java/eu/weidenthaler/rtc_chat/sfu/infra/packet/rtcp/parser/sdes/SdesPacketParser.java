package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes.SdesChunk;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes.SdesPacket;

import java.util.ArrayList;
import java.util.List;

public class SdesPacketParser implements RtcpParser {

    private final SdesChunkParser chunkParser;

    public SdesPacketParser() {
        chunkParser = new SdesChunkParser();
    }

    @Override
    public SdesPacket parse(byte[] message, int offset) {
        int sourceCount = message[offset] & 0b0001_1111;
        List<SdesChunk> chunkList = new ArrayList<>();
        int position = offset + 4;
        while (chunkList.size() < sourceCount) {
            SdesChunkParser.ParseResult chunkParsingResult = chunkParser.parse(message, position);
            chunkList.add(chunkParsingResult.chunk());
            position = chunkParsingResult.nextOffset();
        }
        return new SdesPacket.Builder()
                .chunk(chunkList)
                .build();
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        int pt = message[offset + 1] & 0xff;
        return pt == SdesPacket.PT;
    }
}
