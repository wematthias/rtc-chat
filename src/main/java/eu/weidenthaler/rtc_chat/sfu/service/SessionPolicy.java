package eu.weidenthaler.rtc_chat.sfu.service;

import eu.weidenthaler.rtc_chat.sfu.entity.Session;
import org.springframework.stereotype.Service;

@Service
public class SessionPolicy {
    public void ensureAllEndpointsConsume(Session session) {
        for (String publicationId : session.getActivePublicationIds()) {
            for (String endpointId : session.getEndpointIds()) {
                if (session.isPublisher(endpointId, publicationId)) continue;

                if (!session.alreadyConsumes(endpointId, publicationId)) {
                    session.addConsumer(endpointId, publicationId);
                }
            }
        }
    }
}
