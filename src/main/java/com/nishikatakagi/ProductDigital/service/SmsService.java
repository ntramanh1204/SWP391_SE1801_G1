package com.nishikatakagi.ProductDigital.service;

import org.springframework.stereotype.Service;

@Service
public interface SmsService {
    void sendSms(String toNumber, String message);
}
