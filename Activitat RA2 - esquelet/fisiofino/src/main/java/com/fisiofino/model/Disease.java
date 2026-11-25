package com.fisiofino.model;

public class Disease {

    private String snomedCode;
    private String nameDisease;

    public Disease() {
    }

    public Disease(String snomedCode, String nameDisease) {
        this.snomedCode = snomedCode;
        this.nameDisease = nameDisease;
    }

    public String getSnomedCode() {
        return snomedCode;
    }

    public void setSnomedCode(String snomedCode) {
        this.snomedCode = snomedCode;
    }

    public String getNameDisease() {
        return nameDisease;
    }

    public void setNameDisease(String nameDisease) {
        this.nameDisease = nameDisease;
    }

    @Override
    public String toString() {
        return "Disease{" +
                "snomedCode='" + snomedCode + '\'' +
                ", nameDisease='" + nameDisease + '\'' +
                '}';
    }
}