package com.nishikatakagi.ProductDigital.service_impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.nishikatakagi.ProductDigital.config.VonageConfig;
import com.nishikatakagi.ProductDigital.service.SmsService;
import com.vonage.client.VonageClient;
import com.vonage.client.sms.MessageStatus;
import com.vonage.client.sms.SmsSubmissionResponse;
import com.vonage.client.sms.messages.TextMessage;

@Service
public class SmsServiceImpl implements SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsServiceImpl.class);

    private final VonageClient client;

    public SmsServiceImpl(VonageConfig config) { // Inject VonageConfig
        client = VonageClient.builder()
                .apiKey(config.getApiKey())
                .apiSecret(config.getApiSecret())
                .build();
    }

    @Override
    public void sendSms(String phoneNumber, String message) {
        String normalizedPhoneNumber = phoneNumber.replaceAll("^0", "+84"); // Remove leading '0' and add '+84'
        TextMessage textMessage = new TextMessage(
                "Your Company",
                normalizedPhoneNumber,
                message);

                try {
                    SmsSubmissionResponse response = client.getSmsClient().submitMessage(textMessage);
                
                    // Corrected error handling:
                    if (response.getMessages() != null && !response.getMessages().isEmpty() &&
                        !response.getMessages().get(0).getStatus().equals(MessageStatus.OK)) {
                
                        String errorText = "Error sending SMS: " + response.getMessages().get(0).getErrorText();
                        logger.error(errorText); 
                    } 
                
                } catch (Exception e) {
                    logger.error("Exception occurred while sending SMS:", e); 
                }
    }
}
