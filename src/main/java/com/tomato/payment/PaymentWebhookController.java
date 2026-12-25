package com.tomato.payment;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tomato.service.PaymentWebhookService;

@RestController
@RequestMapping("/api/payments")
public class PaymentWebhookController {

    private final PaymentSignatureService signatureService;
    private final PaymentWebhookService webhookService;
    private final ObjectMapper objectMapper;

    public PaymentWebhookController(
            PaymentSignatureService signatureService,
            PaymentWebhookService webhookService,
            ObjectMapper objectMapper) {

        this.signatureService = signatureService;
        this.webhookService = webhookService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> receiveWebhook(
            @RequestHeader(value = "X-Signature", required = false)
            String signature,
            @RequestBody(required = false) String rawBody) {

        // Step 1: Validate request body
        if (rawBody == null || rawBody.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(response("error", "Request body is empty"));
        }

        // Step 2: Verify HMAC signature
        signatureService.verifySignature(signature, rawBody);

        try {

            // Step 3: Parse JSON
            JsonNode root = objectMapper.readTree(rawBody);

            if (root == null || !root.isObject()) {
                return ResponseEntity.badRequest()
                        .body(response("error", "Invalid webhook payload"));
            }

            JsonNode idNode = root.get("id");
            JsonNode typeNode = root.get("type");
            JsonNode dataNode = root.get("data");

            if (idNode == null || !idNode.isTextual()
                    || idNode.asText().isBlank()
                    || typeNode == null || !typeNode.isTextual()
                    || typeNode.asText().isBlank()
                    || dataNode == null || !dataNode.isObject()) {

                return ResponseEntity.badRequest()
                        .body(response("error", "Invalid webhook payload"));
            }

            // Step 4: Validate payment data
            JsonNode orderIdNode = dataNode.get("order_id");
            JsonNode amountNode = dataNode.get("amount");

            if (orderIdNode == null
                    || !orderIdNode.canConvertToLong()
                    || orderIdNode.asLong() <= 0
                    || amountNode == null
                    || !amountNode.isNumber()) {

                return ResponseEntity.badRequest()
                        .body(response("error", "Invalid payment data"));
            }

            String eventId = idNode.asText();
            String eventType = typeNode.asText();

            Long orderId = orderIdNode.asLong();
            BigDecimal amount = amountNode.decimalValue();

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest()
                        .body(response("error", "Payment amount must be positive"));
            }

            // Step 5: Process payment idempotently
            boolean processed = webhookService.processPayment(
                    eventId,
                    eventType,
                    orderId,
                    amount);

            if (!processed) {
                return ResponseEntity.ok(
                        response("duplicate", "Event already processed"));
            }

            return ResponseEntity.ok(
                    response("success", "Payment processed successfully"));

        } catch (JsonProcessingException e) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response("error", "Invalid JSON payload"));
        }
    }

    private Map<String, Object> response(
            String status, String message) {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("status", status);
        result.put("message", message);

        return result;
    }
}