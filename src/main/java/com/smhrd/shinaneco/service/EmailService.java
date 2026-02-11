package com.smhrd.shinaneco.service;

import java.io.UnsupportedEncodingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;


@Service
public class EmailService {

	private final JavaMailSender javaMailSender;
    private final SpringTemplateEngine templateEngine;
    
    // 💡 Alias 주소를 주입받습니다. (예: application.properties의 'mail.sender.alias')
    @Value("${mail.sender.alias}") // 이 속성을 설정 파일에 추가해야 합니다.
    private String aliasFromAddress; 
    
    // 사용자에게 보일 발신자 이름
    private static final String SENDER_PERSONAL_NAME = "신안 에코 고객센터"; 

    @Autowired
    public EmailService(JavaMailSender javaMailSender, SpringTemplateEngine templateEngine) {
        this.javaMailSender = javaMailSender;
        this.templateEngine = templateEngine;
    }

    public boolean sendTempPassword(String toEmail, String tempPassword, String userName) {
        
        // 1. MIME Message 객체 생성
        MimeMessage message = javaMailSender.createMimeMessage();
        
        try {
            // true: 멀티파트 메시지 생성 가능 (HTML, 첨부 파일 등), 인코딩 명시
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8"); 

            // 2. 💡 메일 정보 설정: Alias 주소와 발신자 표시 이름을 함께 설정
            // Gmail에 등록된 Alias 주소(aliasFromAddress)를 발신 주소로 사용합니다.
            // UnsupportedEncodingException과 MessagingException을 모두 던지므로 try 블록 내에서 처리합니다.
            helper.setFrom(aliasFromAddress, SENDER_PERSONAL_NAME); 
            
            helper.setTo(toEmail);
            helper.setSubject("[신안 에코] 임시 비밀번호 발급 안내");
            
            // 3. Thymeleaf 컨텍스트 설정
            Context context = new Context();
            context.setVariable("tempPassword", tempPassword);
            context.setVariable("userName", userName);

            // 4. 템플릿 처리 (HTML 내용 생성)
            String htmlContent = templateEngine.process("email/tempPassword", context);

            // 5. 메일 내용 설정 (HTML 형식임을 명시)
            helper.setText(htmlContent, true); 

            // 6. 이메일 전송
            javaMailSender.send(message);
            return true;
            
        } catch (MessagingException | UnsupportedEncodingException e) { // 💡 예외 통합
            System.err.println("메시지 구성/전송 실패 (발신자/인코딩/주소 문제): " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (MailException e) {
            // SMTP 서버 연결, 인증 오류 등 (Gmail 설정 확인 필요)
            System.err.println("HTML 이메일 전송 실패 (SMTP 오류): " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}