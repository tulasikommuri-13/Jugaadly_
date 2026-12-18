package com.jugaadly.market.config;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.core.type.AnnotatedTypeMetadata;

import com.cloudinary.Cloudinary;

@Configuration
public class CloudinaryConfig {

    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @Value("${cloudinary.api-key}")
    private String apiKey;

    @Value("${cloudinary.api-secret}")
    private String apiSecret;

    @Bean
    @Conditional(CloudinaryCredentialsPresent.class)
    public Cloudinary cloudinary() {

        return new Cloudinary(Map.of(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    public static class CloudinaryCredentialsPresent implements Condition {
        @Override
        public boolean matches(ConditionContext context,
                AnnotatedTypeMetadata metadata) {
            return hasValue(context, "cloudinary.cloud-name")
                    && hasValue(context, "cloudinary.api-key")
                    && hasValue(context, "cloudinary.api-secret");
        }

        private boolean hasValue(ConditionContext context, String key) {
            String value = context.getEnvironment().getProperty(key);
            return value != null && !value.isBlank();
        }
    }
}
