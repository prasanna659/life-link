package com.lifelink.listener;

import com.lifelink.annotation.EncryptedField;
import com.lifelink.config.SpringContext;
import com.lifelink.crypto.AesEncryptionService;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.lang.reflect.Field;

public class EncryptionEntityListener {

    @PrePersist
    @PreUpdate
    public void encryptFields(Object entity) {
        processFields(entity, true);
    }

    @PostLoad
    public void decryptFields(Object entity) {
        processFields(entity, false);
    }

    private void processFields(Object entity, boolean encrypt) {
        AesEncryptionService aes = SpringContext.getBean(AesEncryptionService.class);
        for (Field field : entity.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(EncryptedField.class) && field.getType() == String.class) {
                field.setAccessible(true);
                try {
                    String value = (String) field.get(entity);
                    if (value != null && !value.isBlank()) {
                        if (encrypt && !looksEncrypted(value)) {
                            field.set(entity, aes.encrypt(value));
                        } else if (!encrypt) {
                            field.set(entity, aes.decrypt(value));
                        }
                    }
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Failed to process encrypted field", e);
                }
            }
        }
    }

    private boolean looksEncrypted(String value) {
        try {
            java.util.Base64.getDecoder().decode(value);
            return value.length() > 20;
        } catch (Exception e) {
            return false;
        }
    }
}
