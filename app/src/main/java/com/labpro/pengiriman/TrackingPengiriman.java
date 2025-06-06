package com.labpro.pengiriman;

import java.time.LocalDateTime;

public class TrackingPengiriman {
    private String idLog;
    private String idPengiriman;
    private LocalDateTime timestamp;
    private String deskripsiStatus;
    private String lokasi;

    // Default constructor for Jackson deserialization
    public TrackingPengiriman() { }

    // Constructor
    public TrackingPengiriman(String idLog, String idPengiriman, LocalDateTime timestamp, String deskripsiStatus, String lokasi) {
        this.idLog = idLog;
        this.idPengiriman = idPengiriman;
        this.timestamp = timestamp;
        this.deskripsiStatus = deskripsiStatus;
        this.lokasi = lokasi;
    }

    // Getters dan Setters
    public String getLokasi() { return lokasi; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }
    public String getIdLog() { return idLog; }
    public void setIdLog(String idLog) { this.idLog = idLog; }

    public String getIdPengiriman() { return idPengiriman; }
    public void setIdPengiriman(String idPengiriman) { this.idPengiriman = idPengiriman; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getDeskripsiStatus() { return deskripsiStatus; }
    public void setDeskripsiStatus(String deskripsiStatus) { this.deskripsiStatus = deskripsiStatus; }
}