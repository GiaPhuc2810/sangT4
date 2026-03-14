package com.hutech.phuc.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MomoConfig {

    @Value("${DEV_MOMO_ENDPOINT}")
    private String momoEndpoint;

    @Value("${DEV_PARTNER_CODE}")
    private String partnerCode;

    @Value("${DEV_ACCESS_KEY}")
    private String accessKey;

    @Value("${DEV_SECRET_KEY}")
    private String secretKey;

    public String getMomoEndpoint() {
        return momoEndpoint;
    }

    public String getPartnerCode() {
        return partnerCode;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }
}
