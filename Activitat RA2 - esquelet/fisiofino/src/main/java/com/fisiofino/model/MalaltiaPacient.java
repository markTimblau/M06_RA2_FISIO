package com.fisiofino.model;

public class MalaltiaPacient {

    private int id_diagnosis;
    private int id_patient;
    private String snomed_code;
    private String status;
    private String treatment;
    private String dniPacient;
    private Disease disease;
    private Pacient pacient;

    public MalaltiaPacient(){ 
    }

    public MalaltiaPacient(int id_diagnosis, int id_patient, String snomed_code, String status, String treatment){ 
        this.id_diagnosis = id_diagnosis;
        this.id_patient = id_patient;
        this.snomed_code = snomed_code;
        this.status = status;
        this.treatment = treatment;
    }

    public int getId_diagnosis() {
        return id_diagnosis;
    }

    public void setId_diagnosis(int id_diagnosis) {
        this.id_diagnosis = id_diagnosis;
    }

    public int getId_patient() {
        return id_patient;
    }

    public void setId_patient(int id_patient) {
        this.id_patient = id_patient;
    }

    public String getSnomed_code() {
        return snomed_code;
    }

    public void setSnomed_code(String snomed_code) {
        this.snomed_code = snomed_code;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }

    public String getDniPacient() {
        return dniPacient;
    }

    public void setDniPacient(String dniPacient) {
        this.dniPacient = dniPacient;
    }

    public Disease getDisease() {
        return disease;
    }

    public void setDisease(Disease disease) {
        this.disease = disease;
    }

    public Pacient getPacient() {
        return pacient;
    }

    public void setPacient(Pacient pacient) {
        this.pacient = pacient;
    }

    @Override
    public String toString() {
        return "MalaltiaPacient [id_diagnosis=" + id_diagnosis + ", id_patient=" + id_patient + ", snomed_code="
                + snomed_code + ", status=" + status + ", treatment=" + treatment
                + ", disease=" + disease + ", pacient=" + pacient + "]";
    }
}
