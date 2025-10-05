package eu.weidenthaler.rtc_chat.sfu.infra.transport;

import eu.weidenthaler.rtc_chat.sfu.valueobject.*;

public record TransportComponent(
        TransportId transportId,
        LocalComponentSpec localSpec         // how this transport advertises/uses the component
        //Optional<SourceMediaInfo> sourceInfo  // present for receive-side components (to know origin SSRCs)
) {
    public boolean isSend()  { return localSpec.direction() == ComponentDirection.SEND; }
    public boolean isRecv()  { return localSpec.direction() == ComponentDirection.RECEIVE; }

    //public TransportComponent withSourceInfo(SourceMediaInfo srcInfo) {
    //    return new TransportComponent(streamId, localSpec, Optional.of(srcInfo));
    //}

    public TransportComponent withLocalSpec(LocalComponentSpec localComponentSpec) {
        return new TransportComponent(transportId, localComponentSpec);
    }
}