package com.ecommerce.mailservice.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.ecommerce.mailservice.event.UserRegistrationEvent;
import com.ecommerce.mailservice.service.MailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserRegistrationConsumer {

    private final MailService mailService;

    @KafkaListener(
    	    topics = "user-registration",
    	    containerFactory = "userKafkaListenerContainerFactory"
    	)
    public void consume(UserRegistrationEvent event) {

        log.info("Received Registration Event : {}", event);

        String subject = "Registration Successful!";

        String body = """
                Hi %s,

                Welcome to our E-Commerce Application.

                Your registration has been completed successfully.

                Thank you for choosing us.

                Happy Shopping!

                Regards,
                E-Commerce Team
                """.formatted(event.getName());

        mailService.sendEmail(
                event.getEmail(),
                subject,
                body
        );

        log.info("Registration Email Sent Successfully.");
    }
}