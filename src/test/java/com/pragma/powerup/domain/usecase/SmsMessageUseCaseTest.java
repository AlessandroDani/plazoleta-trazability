package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.model.SmsMessage;
import com.pragma.powerup.domain.spi.ISmsGatewayPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class SmsMessageUseCaseTest {
    @Mock
    private ISmsGatewayPort smsGatewayPort;

    @InjectMocks
    private SmsUseCase smsUseCase;

    @Test
    void sendSMS_ShouldCallGatewayPortWithCorrectParameters() {

        String expectedPhoneNumber = "+573001234567";
        String expectedMessage = "Tu pedido está listo para recoger. ¡Gracias!";


        SmsMessage inputSmsMessage = new SmsMessage(expectedPhoneNumber, expectedMessage);
        smsUseCase.sendSMS(inputSmsMessage);

        verify(smsGatewayPort, times(1)).sendSMS(expectedPhoneNumber, expectedMessage);
    }

    @Test
    void sendSMS_ShouldHandleDifferentParametersCorrectly() {
        String expectedPhoneNumber = "+18005550199";
        String expectedMessage = "Recordatorio: Pedido #99 pendiente.";
        SmsMessage inputSmsMessage = new SmsMessage(expectedPhoneNumber, expectedMessage);

        smsUseCase.sendSMS(inputSmsMessage);

        verify(smsGatewayPort, times(1)).sendSMS(expectedPhoneNumber, expectedMessage);
    }
}
