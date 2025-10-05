package eu.weidenthaler.rtc_chat.signaling.messages;

public class RenegotiateMessage implements SignalingMessage {

    public final static String type = "renegotiate";
    public String data;

    public RenegotiateMessage(String data) {
        this.data = data;
    }

    @Override
    public String getType() {
        return type;
    }
}
