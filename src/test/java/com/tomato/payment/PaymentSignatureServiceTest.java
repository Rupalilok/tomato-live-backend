package com.tomato.payment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

class PaymentSignatureServiceTest {

    private PaymentSignatureService signatureService;

    private final String secret = "whsec_aiopen_r2_test";

    @BeforeEach
    void setUp() {
        signatureService = new PaymentSignatureService();

        ReflectionTestUtils.setField(
                signatureService, "webhookSecret", secret);
    }

    @Test
    void shouldAcceptValidSignature() throws Exception {

        String rawBody = """
                {"id":"evt_101","type":"payment.succeeded","data":{"order_id":1,"amount":100}}
                """;

        String timestamp = String.valueOf(Instant.now().getEpochSecond());

        String signature = generateSignature(timestamp + "." + rawBody);

        String header = "t=" + timestamp + ",v1=" + signature;

        assertDoesNotThrow(
                () -> signatureService.verifySignature(header, rawBody));
    }

    @Test
    void shouldRejectInvalidSignature() {

        String rawBody = "{\"id\":\"evt_101\"}";

        String timestamp = String.valueOf(Instant.now().getEpochSecond());

        String header = "t=" + timestamp + ",v1=" + "a".repeat(64);

        assertThrows(
                ResponseStatusException.class,
                () -> signatureService.verifySignature(header, rawBody));
    }

    @Test
    void shouldRejectMissingSignature() {

        String rawBody = "{\"id\":\"evt_101\"}";

        assertThrows(
                ResponseStatusException.class,
                () -> signatureService.verifySignature(null, rawBody));
    }

    @Test
    void shouldRejectInvalidTimestamp() {

        String rawBody = "{\"id\":\"evt_101\"}";

        String header = "t=invalid,v1=" + "a".repeat(64);

        assertThrows(
                ResponseStatusException.class,
                () -> signatureService.verifySignature(header, rawBody));
    }

    @Test
    void shouldRejectExpiredTimestamp() throws Exception {

        String rawBody = "{\"id\":\"evt_101\"}";

        String oldTimestamp = String.valueOf(
                Instant.now().getEpochSecond() - 600);

        String signature = generateSignature(
                oldTimestamp + "." + rawBody);

        String header = "t=" + oldTimestamp + ",v1=" + signature;

        assertThrows(
                ResponseStatusException.class,
                () -> signatureService.verifySignature(header, rawBody));
    }

    @Test
    void shouldRejectFutureTimestamp() throws Exception {

        String rawBody = "{\"id\":\"evt_101\"}";

        String futureTimestamp = String.valueOf(
                Instant.now().getEpochSecond() + 600);

        String signature = generateSignature(
                futureTimestamp + "." + rawBody);

        String header = "t=" + futureTimestamp + ",v1=" + signature;

        assertThrows(
                ResponseStatusException.class,
                () -> signatureService.verifySignature(header, rawBody));
    }

    private String generateSignature(String payload) throws Exception {

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec key = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");

        mac.init(key);

        byte[] hash = mac.doFinal(
                payload.getBytes(StandardCharsets.UTF_8));

        return HexFormat.of().formatHex(hash);
    }
}