package com.pragma.powerup.domain.spi;

public interface ISmsGatewayPort {
    void sendSMS(String phoneNumber, String message);
}
