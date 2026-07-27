package com.ecommerce.mailservice.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.ecommerce.mailservice.event.OrderStatusUpdatedEvent;
import com.ecommerce.mailservice.service.MailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderStatusUpdatedConsumer {

    private final MailService mailService;

    @KafkaListener(
            topics = "order-status-updated",
            groupId = "mail-group",
            containerFactory = "orderStatusKafkaListenerContainerFactory"
    )
    public void consume(OrderStatusUpdatedEvent event) {

        log.info("Received Status Update Event : {}", event);

        String subject = "Order Status Updated";

        String body =
                "Dear Customer,\n\n"
                + "Your Order #" + event.getOrderId()
                + " status has been updated to: "
                + event.getStatus()
                + ".\n\n"
                + "You can log in to your account to view the latest order details.\n\n"
                + "Thank you for shopping with us.\n\n"
                + "Regards,\n"
                + "Ecommerce Team";

        mailService.sendEmail(
                event.getUserEmail(),
                subject,
                body
        );

        log.info("Status update email sent.");

    }

}