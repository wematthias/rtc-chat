package eu.weidenthaler.rtc_chat.signaling.entity;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import eu.weidenthaler.rtc_chat.signaling.event.domain.*;
import eu.weidenthaler.rtc_chat.signaling.valueobject.ParticipantSummary;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Room {
    private final String id;
    private final Map<String, Participant> participants;
    private final List<DomainEvent> events;
    private final AtomicInteger participantId;

    public Room(String id) {
        this.id = id;
        this.participants = new HashMap<>();
        this.events = new ArrayList<>();
        participantId = new AtomicInteger(0);
        events.add(new RoomCreatedEvent(id));
    }

    public boolean isEmpty() {
        return participants.isEmpty();
    }

    public String join() {
        String newParticipantId = String.valueOf(participantId.getAndIncrement());
        Participant participant = new Participant(newParticipantId, getNewName());
        participant.setState("idle");
        participants.put(participant.getId(), participant);
        raiseEvent(new JoinedEvent(id, participant.getId(), new ArrayList<>(participants.keySet())));
        return participant.getId();
    }

    private String getNewName() {
        while (true) {
            String name = generateName();
            boolean isDuplicate = false;
            for (Participant participant : participants.values()) {
                if (participant.getName().equals(name)) {
                    isDuplicate = true;
                    break;
                }
            }
            if (!isDuplicate) return name;
        }
    }

    private String generateName() {
        String[] adjectives = {"Adaptable", "Affectionate", "Agreeable", "Attentive", "Authentic", "Brave", "Calm", "Candid", "Caring", "Cheerful", "Compassionate", "Creative", "Curious", "Daring", "Earnest", "Easygoing", "Empathetic", "Energetic", "Faithful", "Fearless", "Generous", "Gracious", "Honest", "Humorous", "Intuitive", "Joyful", "Just", "Kind", "Loyal", "Magnanimous", "Open-minded", "Optimistic", "Passionate", "Philosophical", "Sincere", "Sociable", "Thoughtful"};
        String[] animals = {"Aardvark", "Alligator", "Antelope", "Armadillo", "Baboon", "Badger", "Bat", "Bear", "Beaver", "Bison", "Boar", "Bobcat", "Bulbul", "Bull", "Camel", "Caracal", "Chameleon", "Cheetah", "Chihuahua", "Chimpanzee", "Chinchillas", "Chipmunk", "Cobra", "Coyote", "Crocodile", "Deer", "Dinosaur", "Eagle", "Eel", "Elephant", "Elk", "Emu", "Falcon", "Giraffe", "Goat", "Goose", "Gorilla", "Hare", "Hawk", "Hedgehog", "Hippopotamus", "Hyena", "Ibex", "Ibis", "Iguana", "Jackal", "Jaguar", "Jellyfish", "Kangaroo", "Koala", "Leopard", "Lion", "Markhor", "Marten", "Meerkat", "Mole", "Mongoose", "Monitor Lizard", "Monkey", "Moose", "Okapi", "Orangutan", "Oryx", "Otter", "Owl", "Panda", "Panda", "Pangolin", "Panther", "Penguin", "Pig", "Porcupine", "Possum", "Puma", "Rabbit", "Raccoon", "Reindeer", "Rhinoceros", "Seal", "Shark", "Skink", "Squirrel", "Tiger", "Tiger", "Walrus", "Wolf", "Yak", "Zebra"};
        String randomAdjective = adjectives[getRandomInt(0, adjectives.length)];
        String randomAnimal = animals[getRandomInt(0, animals.length)];
        return randomAdjective + randomAnimal;
    }

    private static int getRandomInt(int min, int max) {
        Random random = new Random();
        return random.nextInt(max - min) + min;
    }

    public void leave(String participantId) {
        if (!participants.containsKey(participantId)) return;
        participants.remove(participantId);
        raiseEvent(new LeftEvent(id, participantId, new ArrayList<>(participants.keySet())));
        if (isEmpty()) {
            raiseEvent(new RoomEmptiedEvent(id));
        }
    }

    public void receiveAnswer(String participantId) {
        if (!participants.containsKey(participantId)) return;
        raiseEvent(new AnswerReceivedEvent(id, participantId, new ArrayList<>(participants.keySet())));
    }

    public void receiveOffer(String participantId) {
        Participant participant = participants.get(participantId);
        if (participant == null) return;
        participant.setState("offerReceived");
        raiseEvent(new OfferReceivedEvent(id, participant.getId()));
    }

    public void addStream(String participantId) {
        Participant participant = participants.get(participantId);
        if (participant == null) return;
        if (participant.getState().equals("addStream")) {
            return;
        }
        participant.setState("addStream");
        raiseEvent(new AddStreamEvent(id, participant.getId(), new ArrayList<>(participants.keySet())));
    }

    public List<ParticipantSummary> getParticipantsSummary() {
        return participants.values().stream().map(
                p -> new ParticipantSummary(p.getId(), p.getName(), p.getState())).toList();
    }

    private void raiseEvent(DomainEvent event) {
        events.add(event);
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> eventsToPublish = new ArrayList<>(events);
        events.clear();
        return eventsToPublish;
    }
}
