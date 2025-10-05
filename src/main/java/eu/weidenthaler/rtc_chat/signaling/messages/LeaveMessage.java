package eu.weidenthaler.rtc_chat.signaling.messages;

public class LeaveMessage implements SignalingMessage {
    public final static String type = "leave";

    public String data;

    public LeaveMessage(String data) {
        this.data = data;
    }

    @Override
    public String getType() {
        return type;
    }

    public String getData() {
        return data;
    }

}
