package com.arinax.services.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.arinax.exceptions.ApiException;
import com.arinax.playloads.VerificationDto;
import com.arinax.repositories.UserRepo;
@Service
public class VerificationService {

	@Autowired
	UserRepo userRepo;
	@Autowired
    private JavaMailSender mailSender;
	 private Map<String, VerificationDto> otpStore = new HashMap<>(100, 0.75f);

	 public void getEmail(String email) {
		 
		 if (userRepo.findByEmail(email).isPresent()) {
		        throw new ApiException("User already registered with this email.");
		    }
		    String otp = generateOtp();
		    Instant timestamp = Instant.now();

		    VerificationDto dto = new VerificationDto();
		    dto.setEmail(email);
		    dto.setOtp(otp);
		    dto.setTimestamp(timestamp);

		    // HashMap मा save गर्ने
		    otpStore.put(email, dto);
		    sendOtpToApi(email,  otp);
		    // Email पठाउने
		    //sendOtpEmail(email, "OTP Verification", "Your OTP is: " + otp);
		}

	 
	 
	 
	 private void sendOtpToApi(String email, String otp) {
		    try {
		        // Prepare JSON payload
		        String jsonInputString = String.format(
		            "{\"to\": \"%s\", \"subject\": \"OTP Verification\", \"message\": \"Your OTP is: %s\"}",
		            email, otp
		        );

		        URL url = new URL("http://185.193.19.5:8000/send");
		        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		        conn.setRequestMethod("POST");
		        conn.setRequestProperty("Content-Type", "application/json");
		        conn.setDoOutput(true);

		        // Send request body
		        try (OutputStream os = conn.getOutputStream()) {
		            byte[] input = jsonInputString.getBytes("utf-8");
		            os.write(input, 0, input.length);
		        }

		        // Read and validate response
		        int responseCode = conn.getResponseCode();
		        if (responseCode != 200) {
		            throw new RuntimeException("Failed to send OTP email. HTTP error code: " + responseCode);
		        }

		        conn.disconnect();

		    } catch (IOException e) {
		        throw new RuntimeException("Error sending OTP via external API: " + e.getMessage(), e);
		    }
		}
	 
//	 curl -X POST http://185.193.19.5:8000:8000/send \
//		  -H "Content-Type: application/json" \
//		  -d '{"to":"email","subject":"OTP Verification","message":"Your OTP is"+otp}'

	 

	  private void sendOtpEmail(String to, String subject, String message) {
	        SimpleMailMessage mailMessage = new SimpleMailMessage();
	        mailMessage.setTo(to);
	        mailMessage.setSubject(subject);
	        mailMessage.setText(message);
	        mailMessage.setFrom("aoneitinnovation@gmail.com");
	        mailSender.send(mailMessage);
	    }
	    
	  private String generateOtp() {
	        Random random = new Random();
	        int otp = 100000 + random.nextInt(900000);
	        return String.valueOf(otp);
	    }
	  public VerificationDto getOtpDetails(String email) {
		    return otpStore.get(email);
		}
	  public void removeOtp(String email) {
		    otpStore.remove(email);
		}



	  @Scheduled(cron = "0 0 0 * * *") // every day at 12:00 AM
	  public void removeExpiredOtpsAtMidnight() {
	      otpStore.clear();
	      System.out.println("OTP Store cleared at midnight");
	  }

}
