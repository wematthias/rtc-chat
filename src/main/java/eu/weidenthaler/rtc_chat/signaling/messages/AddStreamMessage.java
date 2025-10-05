package eu.weidenthaler.rtc_chat.signaling.messages;

public class AddStreamMessage implements SignalingMessage {

    public final static String type = "addStream";
    public String room;

    public AddStreamMessage(String room) {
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
