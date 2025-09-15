package com.smartlogtrack.entrepot.service.kafka;

import com.smartlogtrack.entrepot.dto.kafka.EtatColisEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = false)
public class EtatColisPublisher {

    private static final String TOPIC = "etat-colis-topic";

    private final KafkaTemplate<String, EtatColisEvent> kafkaTemplate;

    public EtatColisPublisher(KafkaTemplate<String, EtatColisEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publierEtatColis(EtatColisEvent event) {
        kafkaTemplate.send(TOPIC, event.getColisId(), event);
    }
}