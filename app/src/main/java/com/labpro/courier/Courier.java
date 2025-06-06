package com.labpro.courier;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javafx.scene.image.Image;

import java.time.LocalDate;

public class Courier {
    private String id;
    private String name;
    private Gender gender;

    // tambahan ~lukass 
    private String fotoProfilPath = "assets/DefaultProfile.png";
    @JsonIgnore
    private transient Image fotoProfil;

    private LocalDate birthDate;

    public Courier() {
        this.fotoProfilPath = "/assets/DefaultProfile.png";
        this.fotoProfil = loadImageFromPath(this.fotoProfilPath);
    }

    public Courier(String fotoProfilPath, String name, Gender gender, LocalDate birthDate, String id) {
        this.fotoProfilPath = (fotoProfilPath == null || fotoProfilPath.isEmpty()) ? "/assets/DefaultProfile.png" : fotoProfilPath;
        this.fotoProfil = loadImageFromPath(this.fotoProfilPath);
        this.name = name;
        this.gender = gender;
        this.birthDate = birthDate;
        this.id = id;
    }
    
    public Courier(String name, Gender gender, LocalDate birthDate, String id) {
        this("/assets/DefaultProfile.png", name, gender, birthDate, id);
    }
    
    public String getFotoProfilPath() { return fotoProfilPath; }
    public void setFotoProfilPath(String fotoProfilPath) {
        this.fotoProfilPath = (fotoProfilPath == null || fotoProfilPath.isEmpty()) ? "/assets/DefaultProfile.png" : fotoProfilPath;
        this.fotoProfil = loadImageFromPath(this.fotoProfilPath); // 
    }
    @JsonIgnore
    public Image getFotoProfil() {
        if (fotoProfil == null && fotoProfilPath != null && !fotoProfilPath.isEmpty()) {
            fotoProfil = loadImageFromPath(fotoProfilPath);
        }
        return fotoProfil;
    }
    public void setFotoProfil(Image fotoProfil) { this.fotoProfil = fotoProfil; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    private Image loadImageFromPath(String path) {
        if (path != null && !path.isEmpty()) {
            if (path.matches("^[a-zA-Z]:\\\\.*") || path.matches("^[a-zA-Z]:/.*") || path.startsWith("./") || path.startsWith("../")) {
                java.io.File file = new java.io.File(path);
                if (file.exists() && file.isFile()) {
                    try {
                        return new Image(new java.io.FileInputStream(file));
                    } catch (Exception e) {}
                }
            } else if (path.startsWith("/assets/") || path.startsWith("assets/")) {
                java.io.InputStream is = getClass().getResourceAsStream(path.startsWith("/") ? path : "/" + path);
                if (is != null) {
                    return new Image(is);
                }
            } else {
                java.io.File file = new java.io.File(path);
                if (file.exists() && file.isFile()) {
                    try {
                        return new Image(new java.io.FileInputStream(file));
                    } catch (Exception e) {}
                }
            }
        }
        java.io.InputStream is = getClass().getResourceAsStream("/assets/DefaultProfile.png");
        if (is != null) {
            return new Image(is);
        }
        return null;
    }
}