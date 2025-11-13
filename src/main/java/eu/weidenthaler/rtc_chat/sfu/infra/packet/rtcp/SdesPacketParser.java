package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import java.util.ArrayList;
import java.util.List;

public class SdesPacketParser {

    public SdesPacket parse(byte[] message, int offset) {
        int sourceCount = message[offset] & 0b0001_1111;
        List<SdesChunk> chunkList = new ArrayList<>();
        int position = offset + 4;
        while (chunkList.size() < sourceCount) {
            SdesChunkParser.ParseResult chunkParsingResult = new SdesChunkParser().parse(message, position);
            chunkList.add(chunkParsingResult.chunk());
            position = chunkParsingResult.nextOffset();
        }
        return new SdesPacket.Builder()
                .chunk(chunkList)
                .build();
    }
}
