package com.labpro.pengiriman;

import java.time.LocalDateTime;
import java.util.Objects; 

public final class LogStatus { 
    private final LocalDateTime timestamp;
    private final Pengiriman.StatusPengiriman status;
    private final String message;

    public LogStatus(LocalDateTime timestamp, Pengiriman.StatusPengiriman status, String message) {
        this.timestamp = timestamp;
        this.status = status;
        this.message = message;
    }

    public LocalDateTime timestamp() {
        return timestamp;
    }

    public Pengiriman.StatusPengiriman status() {
        return status;
    }

    public String message() {
        return message;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
            LogStatus that = (LogStatus) obj;
            return Objects.equals(this.timestamp, that.timestamp) &&
            Objects.equals(this.status, that.status) &&
            Objects.equals(this.message, that.message);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(timestamp, status, message);
    }

    @Override
    public String toString() {
        return "LogStatus[" +
               "timestamp=" + timestamp + ", " +
               "status=" + status + ", " +
               "message=" + message + ']';
    }
}