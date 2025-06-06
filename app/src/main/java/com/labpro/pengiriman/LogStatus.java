package com.labpro.pengiriman;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects; 

public final class LogStatus { 
    private final LocalDateTime timestamp;
    private final Pengiriman.StatusPengiriman status;
    private final String message;
    
    @JsonCreator
    public LogStatus(
            @JsonProperty("timestamp") LocalDateTime timestamp, 
            @JsonProperty("status") Pengiriman.StatusPengiriman status, 
            @JsonProperty("message") String message) {
        this.timestamp = timestamp;
        this.status = status;
        this.message = message;
    }

    // Getter publik diperlukan Jackson jika field private
    public LocalDateTime getTimestamp() { return timestamp; }
    public Pengiriman.StatusPengiriman getStatus() { return status; }
    public String getMessage() { return message; }

    // ... equals, hashCode, toString ...
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LogStatus logStatus = (LogStatus) obj;
        return Objects.equals(timestamp, logStatus.timestamp) && status == logStatus.status && Objects.equals(message, logStatus.message);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(timestamp, status, message);
    }

    @Override
    public String toString() {
        return "LogStatus{" + "timestamp=" + timestamp + ", status=" + status + ", message='" + message + '\'' + '}';
    }
}