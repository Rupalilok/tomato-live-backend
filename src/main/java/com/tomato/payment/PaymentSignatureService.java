package com.tomato.payment;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentSignatureService {

    private static final long TIMESTAMP_TOLERANCE_SECONDS = 300;

    @Value("${payment.webhook.secret}")
    private String webhookSecret;

    public void verifySignature(String signatureHeader, String rawBody) {

        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Missing payment signature");
        }

        if (rawBody == null || rawBody.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request body is missing");
        }

        if (webhookSecret == null || webhookSecret.isBlank()) {
            throw new IllegalStateException(
                    "Payment webhook secret is not configured");
        }

        String timestamp = null;
        String receivedSignature = null;

        String[] parts = signatureHeader.split(",");

        for (String part : parts) {

            String[] pair = part.trim().split("=", 2);

            if (pair.length != 2) {
                continue;
            }

            if ("t".equals(pair[0])) {
                timestamp = pair[1];
            } else if ("v1".equals(pair[0])) {
                receivedSignature = pair[1];
            }
        }

        if (timestamp == null || receivedSignature == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid signature format");
        }

        if (!timestamp.matches("[0-9]+")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid signature timestamp");
        }

        if (!receivedSignature.matches("[0-9a-fA-F]{64}")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid signature value");
        }

        try {

            long timestampSeconds = Long.parseLong(timestamp);
            long currentTime = Instant.now().getEpochSecond();

            if (timestampSeconds < currentTime - TIMESTAMP_TOLERANCE_SECONDS
                    || timestampSeconds > currentTime + TIMESTAMP_TOLERANCE_SECONDS) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Webhook timestamp expired or invalid");
            }

            String signedPayload = timestamp + "." + rawBody;

            String expectedSignature =
                    generateSignature(signedPayload);

            boolean valid = MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    receivedSignature.toLowerCase()
                            .getBytes(StandardCharsets.UTF_8));

            if (!valid) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid payment signature");
            }

        } catch (NumberFormatException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid signature timestamp");

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Signature generation failed", e);
        }
    }

    private String generateSignature(String payload)
            throws GeneralSecurityException {

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec secretKey = new SecretKeySpec(
                webhookSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");

        mac.init(secretKey);

        byte[] hash = mac.doFinal(
                payload.getBytes(StandardCharsets.UTF_8));

        return HexFormat.of().formatHex(hash);
    }
}