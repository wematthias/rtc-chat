package eu.weidenthaler.rtc_chat.signaling.messages;

public class RemoveStreamMessage implements SignalingMessage {

    public final static String type = "removeStream";
    public String room;

    public RemoveStreamMessage(String room) {
        this.room = room;
    }

    @Override
    public String getType() {
        return type;
    }

    public String getRoom() {
        return room;
    }
}
