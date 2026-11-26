package hei.school;

import org.springframework.stereotype.Service;

@Service
public class LogSmsService implements SmsService {

    @Override
    public void sendSms(String phoneNumber, String message) {
        System.out.println("[SMS] " + phoneNumber + " : " + message);
    }
}
