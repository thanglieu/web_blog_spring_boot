package com.example.article.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

// [MỚI] Chuyển sự kiện từ bảng outbox sang Kafka. Có thể gửi trùng, nên phía nhận phải chịu được.
/**
 * Định kỳ đẩy các sự kiện chưa gửi sang Kafka. Gửi lỗi thì dừng và thử lại lần sau,
 * nên sự kiện có thể bị gửi trùng; phía nhận phải xử lý được việc nhận trùng.
 */
@Component
class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;

    OutboxPublisher(OutboxRepository outbox, KafkaTemplate<String, String> kafka) {
        this.outbox = outbox;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishPending() {
        for (OutboxEvent event : outbox.findTop50BySentAtIsNullOrderByCreatedAtAsc()) {
            try {
                kafka.send(event.getTopic(), event.getEventKey(), event.getPayload()).get(5, TimeUnit.SECONDS);
                event.markSent();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                log.warn("Chưa gửi được sự kiện sang Kafka, sẽ thử lại: {}", e.toString());
                return;
            }
        }
    }
}
