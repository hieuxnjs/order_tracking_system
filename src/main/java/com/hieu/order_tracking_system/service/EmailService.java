package com.hieu.order_tracking_system.service;

public interface EmailService {
    void sendEmail(String to, String subject, String content);
}
