package eu.weidenthaler.rtc_chat.sfu.entity;

import eu.weidenthaler.rtc_chat.sfu.event.domain.*;
import eu.weidenthaler.rtc_chat.sfu.valueobject.*;
import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import lombok.Getter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class Session {
    @Getter
    private final String id;
    private final Map<String, Endpoint> endpoints;
    private final Map<String, Publication> publications;
    private final Map<String, Consumer> consumers;
    private final AtomicLong publicationId = new AtomicLong(0);
    private final AtomicLong consumerId = new AtomicLong(0);
    private final List<DomainEvent> events;

    public Session(String id) {
        this.id = id;
        endpoints = new ConcurrentHashMap<>();
        publications = new ConcurrentHashMap<>();
        consumers = new ConcurrentHashMap<>();
        events = Collections.synchronizedList(new ArrayList<>());
        events.add(new CreatedSessionEvent(id));
    }

    public TransportId addEndpoint(String endpointId) {
        Endpoint endpoint = new Endpoint(endpointId);
        endpoints.put(endpointId, endpoint);
        raise(new AddedEndpointEvent(id, endpoint.getId()));
        return new TransportId(id, endpointId);
    }

    public void deleteEndpoint(String endpointId) {
        endpoints.remove(endpointId);
        raise(new DeletedEndpointEvent(id, endpointId));
    }

    public void addPublication(String endpointId, String type) {
        Endpoint endpoint = endpoints.get(endpointId);
        if (endpoint == null) return;
        Publication publication = Publication.builder()
                .id(String.valueOf(publicationId.getAndIncrement()))
                .publisherEndpointId(endpointId)
                .type(type)
                .state("PENDING")
                .build();
        publications.put(publication.getId(), publication);
        raise(new PublicationAddedEvent(id, endpoint.getId(), publication.getId()));
    }

    public void addConsumer(String subscriberEndpointId, String publicationId) {
        Endpoint subscriber = endpoints.get(subscriberEndpointId);
        Publication publication = publications.get(publicationId);
        if (subscriber == null || publication == null) return;
        Consumer consumer = Consumer.builder()
                .id(String.valueOf(consumerId.getAndIncrement()))
                .subscriberEndpointId(subscriber.getId())
                .publicationId(publication.getId())
                .state("PENDING")
                .build();
        consumers.put(consumer.getId(), consumer);
        raise(new ConsumerAddedEvent(id, subscriber.getId(), consumer.getId(), publication.getId()));
    }

    public void deactivatePublication(String publicationId) {
        Publication publication = publications.get(publicationId);
        if (publication == null) return;
        publication.setState("INACTIVE");
        consumers.values().stream()
                .filter(c -> c.getPublicationId().equals(publicationId))
                .forEach(co -> co.setState("INACTIVE"));
        raise(new PublicationDeactivatedEvent(id, publicationId));
    }

    public void removePublication(String publicationId) {
        Publication publication = publications.get(publicationId);
        if (publication == null) return;
        String publicationEndpointId = publication.getPublisherEndpointId();
        Map<String, String> removedEndpointConsumer = new HashMap<>();
        consumers.entrySet().removeIf(entry -> {
            if (entry.getValue().getPublicationId().equals(publicationId)) {
                removedEndpointConsumer.put(entry.getValue().getSubscriberEndpointId(), entry.getKey());
                return true;
            }
            return false;
        });
        publications.remove(publicationId);
        raise(new PublicationRemovedEvent(id, publicationEndpointId, publicationId, removedEndpointConsumer));
    }

    public void routingStarted(List<String> publicationIds, List<String> consumerIds) {
        for (String publicationId : publicationIds) {
            Publication publication = publications.get(publicationId);
            if (publication == null) continue;
            publication.setState("ACTIVE");
        }
        for (String consumerId : consumerIds) {
            Consumer consumer = consumers.get(consumerId);
            if (consumer == null) continue;
            consumer.setState("ACTIVE");
        }
    }

    public boolean alreadyConsumes(String endpointId, String publicationId) {
        return consumers.values().stream().anyMatch(
                cons -> cons.getPublicationId().equals(publicationId)
                && cons.getSubscriberEndpointId().equals(endpointId));
    }

    public List<String> getActivePublicationIds() {
        return publications.values().stream()
                .filter(pub -> pub.getState().equals("ACTIVE"))
                .map(Publication::getId)
                .toList();
    }

    public List<String> getActiveConsumerIds() {
        return consumers.values().stream()
                .filter(con -> con.getState().equals("ACTIVE"))
                .map(Consumer::getId)
                .toList();
    }

    public List<String> getEndpointIds() {
        return new ArrayList<>(endpoints.keySet());
    }

    public boolean isPublisher(String endpointId, String publicationId) {
        Publication pub = publications.get(publicationId);
        return pub != null && pub.getPublisherEndpointId().equals(endpointId);
    }

    public Optional<PublicationSpec> getPublicationSpec(String publicationId) {
        Publication publication = publications.get(publicationId);
        if (publication == null) return Optional.empty();
        return Optional.of(new PublicationSpec(
                id,
                publication.getId(),
                publication.getPublisherEndpointId(),
                publication.getType()
        ));
    }

    public Optional<ConsumerSpec> getConsumerSpec(String consumerId) {
        Consumer consumer = consumers.get(consumerId);
        if (consumer == null) return Optional.empty();
        return Optional.of(new ConsumerSpec(
                consumer.getId(),
                consumer.getSubscriberEndpointId(),
                consumer.getPublicationId(),
                consumer.getType(),
                consumer.getState()
        ));
    }

    public void raise(DomainEvent event) {
        events.add(event);
    }

    public List<DomainEvent> pullEvents() {
        List<DomainEvent> unprocessedEvents = List.copyOf(events);
        events.clear();
        return unprocessedEvents;
    }
}
