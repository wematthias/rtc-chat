package eu.weidenthaler.rtc_chat.signaling.messages;

public class JoinMessage implements SignalingMessage {
    public final static String type = "join";

    public String data;

    public JoinMessage(String data) {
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
