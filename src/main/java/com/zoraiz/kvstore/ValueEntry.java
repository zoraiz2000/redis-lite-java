package com.zoraiz.kvstore;

public final class ValueEntry {
    private final String value;
    // Epoch millis when this entry expires. Null means "never expires".
    private final Long expiresAtMs;

    public ValueEntry(String value, Long expiresAtMs) {
        this.value = value;
        this.expiresAtMs = expiresAtMs;
    }

    public String getValue() {
        return value;
    }

    public Long getExpiresAtMs() {
        return expiresAtMs;
    }

    public boolean isExpired(long nowMs) {
        return expiresAtMs != null && nowMs >= expiresAtMs;
    }
}
