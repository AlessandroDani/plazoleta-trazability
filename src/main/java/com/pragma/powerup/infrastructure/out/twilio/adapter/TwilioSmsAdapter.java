package com.pragma.powerup.infrastructure.out.twilio.adapter;

import com.pragma.powerup.domain.spi.ISmsGatewayPort;
import com.pragma.powerup.infrastructure.exception.NotificationFailedException;
import com.pragma.powerup.infrastructure.out.twilio.configuration.TwilioConfiguration;
import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
@RequiredArgsConstructor
public class TwilioSmsAdapter implements ISmsGatewayPort {

    private final TwilioConfiguration twilioConfiguration;

    @PostConstruct
    public void init() {
        Twilio.init(twilioConfiguration.getAccountSid(), twilioConfiguration.getAuthToken());
    }

    @Override
    public void sendSMS(String phoneNumber, String message) {
        try{
            Message.creator(
                    new com.twilio.type.PhoneNumber(phoneNumber),
                    twilioConfiguration.getFromNumber(),
                    message
            ).create();
        }catch(ApiException e){
            throw new NotificationFailedException();

        }
    }
}
