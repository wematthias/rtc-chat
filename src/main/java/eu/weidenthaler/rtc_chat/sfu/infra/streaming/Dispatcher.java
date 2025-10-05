package eu.weidenthaler.rtc_chat.sfu.infra.streaming;

public interface Dispatcher {

    void dispatch(String sourceId, byte[] message, int length);
}
