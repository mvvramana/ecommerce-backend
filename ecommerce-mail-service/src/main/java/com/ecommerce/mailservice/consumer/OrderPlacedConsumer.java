package com.ecommerce.mailservice.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.ecommerce.mailservice.event.OrderPlacedEvent;
import com.ecommerce.mailservice.service.MailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderPlacedConsumer {

    private final MailService mailService;

    @KafkaListener(
    	    topics = "order-placed",
    	    containerFactory = "orderKafkaListenerContainerFactory"
    	)
    public void consume(OrderPlacedEvent event) {

        log.info("Received OrderPlacedEvent : {}", event);

        String subject = "Order Placed Successfully";

        String body = """
                Dear Customer,

                Your order has been placed successfully.

                Order ID : %d

                Total Amount : ₹%.2f

                Payment Method : %s

                Delivery Address :

                %s

                Thank you for shopping with us.

                Regards,

                E-Commerce Team
                """
                .formatted(
                        event.getOrderId(),
                        event.getTotalPrice(),
                        event.getPaymentMethod(),
                        event.getAddress());

        mailService.sendEmail(
                event.getUserEmail(),
                subject,
                body);

        log.info("Order confirmation email sent successfully.");

    }

}