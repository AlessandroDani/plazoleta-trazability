package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.SmsRequestDto;
import com.pragma.powerup.application.handler.ISmsHandler;
import com.pragma.powerup.application.mapper.ISmsRequestMapper;
import com.pragma.powerup.domain.api.ISmsServicesPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SmsHandler implements ISmsHandler {

    private final ISmsServicesPort smsServicesPort;
    private final ISmsRequestMapper smsMessageRequestMapper;

    @Override
    public void sendSms(SmsRequestDto smsRequest) {
        smsServicesPort.sendSMS(smsMessageRequestMapper.toSmsMessage(smsRequest));
    }
}
