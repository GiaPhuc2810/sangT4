package com.hutech.phuc.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import com.hutech.phuc.config.MomoConfig;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Formatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class MomoService {

    @Autowired
    private MomoConfig momoConfig;

    @Autowired
    private RestTemplate restTemplate;

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String CREATE_PATH = "/create";

    public String createPayment(String internalOrderId, String amount, String orderInfo, String returnUrl, String notifyUrl) {
        String momoOrderId = buildMomoOrderId(internalOrderId);
        String requestId = buildRequestId(internalOrderId);
        String requestType = "captureWallet";
        String extraData = "";

        String rawSignature = "accessKey=" + momoConfig.getAccessKey() +
                "&amount=" + amount +
                "&extraData=" + extraData +
                "&ipnUrl=" + notifyUrl +
                "&orderId=" + momoOrderId +
                "&orderInfo=" + orderInfo +
                "&partnerCode=" + momoConfig.getPartnerCode() +
                "&redirectUrl=" + returnUrl +
                "&requestId=" + requestId +
                "&requestType=" + requestType;

        String signature = hmacSha256(momoConfig.getSecretKey(), rawSignature);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("partnerCode", momoConfig.getPartnerCode());
        requestBody.put("accessKey", momoConfig.getAccessKey());
        requestBody.put("partnerName", "Test");
        requestBody.put("storeId", "MomoTestStore");
        requestBody.put("requestId", requestId);
        requestBody.put("amount", amount);
        requestBody.put("orderId", momoOrderId);
        requestBody.put("orderInfo", orderInfo);
        requestBody.put("redirectUrl", returnUrl);
        requestBody.put("ipnUrl", notifyUrl);
        requestBody.put("lang", "vi");
        requestBody.put("extraData", extraData);
        requestBody.put("requestType", requestType);
        requestBody.put("signature", signature);

        String paymentEndpoint = buildCreateEndpoint(momoConfig.getMomoEndpoint());

        @SuppressWarnings("unchecked")
        Map<String, Object> response;
        try {
            response = restTemplate.postForObject(paymentEndpoint, requestBody, Map.class);
        } catch (HttpStatusCodeException ex) {
            throw new IllegalStateException("MoMo API error (" + ex.getStatusCode() + ") at " + paymentEndpoint, ex);
        }

        if (response == null) {
            throw new IllegalStateException("MoMo khong tra ve du lieu.");
        }

        String resultCode = getAsString(response.get("resultCode"));
        String message = getAsString(response.get("message"));
        String payUrl = firstNonBlank(
                getAsString(response.get("payUrl")),
                getAsString(response.get("shortLink")),
                getAsString(response.get("deeplink"))
        );

        if (!"0".equals(resultCode)) {
            throw new IllegalStateException("MoMo tu choi giao dich (resultCode=" + resultCode + "): " + message);
        }

        if (payUrl != null) {
            return payUrl;
        }

        throw new IllegalStateException("MoMo khong tra ve link thanh toan hop le.");
    }

    public Long extractInternalOrderId(String momoOrderId) {
        if (momoOrderId == null || momoOrderId.isBlank()) {
            throw new IllegalArgumentException("Thieu orderId tra ve tu MoMo.");
        }

        String normalized = momoOrderId.startsWith("ORD-") ? momoOrderId.substring(4) : momoOrderId;
        int separatorIndex = normalized.indexOf('-');
        String internalOrderId = separatorIndex >= 0 ? normalized.substring(0, separatorIndex) : normalized;

        try {
            return Long.parseLong(internalOrderId);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Khong doc duoc ma don hang noi bo tu orderId MoMo: " + momoOrderId, ex);
        }
    }

    private String buildCreateEndpoint(String endpoint) {
        if (endpoint == null || endpoint.isBlank()) {
            throw new IllegalArgumentException("MoMo endpoint is empty");
        }
        String normalized = endpoint.trim();
        if (!normalized.endsWith(CREATE_PATH)) {
            normalized = normalized.endsWith("/") ? normalized + "create" : normalized + CREATE_PATH;
        }
        return normalized;
    }

    private String hmacSha256(String key, String data) {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(secretKeySpec);
            byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return toHexString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("Failed to calculate hmac-sha256", e);
        }
    }

    private String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        try (Formatter formatter = new Formatter(sb)) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
        }
        return sb.toString();
    }

    private String getAsString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private String buildMomoOrderId(String internalOrderId) {
        return "ORD-" + internalOrderId + "-" + System.currentTimeMillis();
    }

    private String buildRequestId(String internalOrderId) {
        return "REQ-" + internalOrderId + "-" + UUID.randomUUID().toString().replace("-", "");
    }
}
