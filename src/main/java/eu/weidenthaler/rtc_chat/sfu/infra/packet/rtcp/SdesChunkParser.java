package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import java.util.ArrayList;
import java.util.List;

public class SdesChunkParser {

    public ParseResult parse(byte[] message, int offset) {
        int ssrc = (message[offset] & 0xff) << 24 | (message[offset + 1] & 0xff) << 16 | (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        int position = offset + 4;
        List<SdesItem> itemList = new ArrayList<>();
        while (message[position] != 0) {
            int length = message[position + 1];
            itemList.add(new SdesItemParser().parse(message, position));
            position += 2 + length;
        }
        position = (position + 4) & ~3;
        SdesChunk chunk = new SdesChunk.Builder()
                .ssrc(ssrc)
                .item(itemList)
                .build();
        return new ParseResult(chunk, position);
    }

    public static record ParseResult(SdesChunk chunk, int nextOffset) {}
}
