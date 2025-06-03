package com.labpro.courier;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public class Courier {
    private String id;
    private String name;
    private Gender gender;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    public Courier() {} // Constructor untuk jackson package

    public Courier(String name, Gender gender, LocalDate birthDate, String id) {
        this.name = name;
        this.gender = gender;
        this.birthDate = birthDate;
        this.id = id;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
}