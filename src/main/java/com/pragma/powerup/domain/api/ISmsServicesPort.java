package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.SmsMessage;

public interface ISmsServicesPort {
    void sendSMS(SmsMessage smsMessage);
}
