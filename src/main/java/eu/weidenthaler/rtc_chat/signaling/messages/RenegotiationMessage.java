package eu.weidenthaler.rtc_chat.signaling.messages;

public class RenegotiationMessage implements SignalingMessage {

    public final static String type = "renegotiation";
    public final String data;

    public RenegotiationMessage(String data) {
        this.data = data;
    }

    @Override
    public String getType() {
        return type;
    }
}
