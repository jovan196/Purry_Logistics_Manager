// CustomsInformation.java
package com.labpro.pengiriman;

public class CustomsInformation {
    private String kodePajak;
    private String pathDokumenPdf;

    public CustomsInformation(String kodePajak, String pathDokumenPdf) {
        this.kodePajak = kodePajak;
        this.pathDokumenPdf = pathDokumenPdf;
    }
    
    public CustomsInformation() {
    }

    public String getKodePajak() {
        return kodePajak;
    }
    public void setKodePajak(String kodePajak) {
        this.kodePajak = kodePajak;
    }
    public String getPathDokumenPdf() {
        return pathDokumenPdf;
    }
    public void setPathDokumenPdf(String pathDokumenPdf) {
        this.pathDokumenPdf = pathDokumenPdf;
    }
}
