package eu.weidenthaler.rtc_chat.signaling.messages;

public class AnswerMessage implements SignalingMessage {

    public final static String type = "answer";
    public String data;

    public AnswerMessage(String data) {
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
