package com.example.digitaltokensystem;

public class TokenModel {
    private String tokenNo;
    private String patientName;
    private String status;

    public TokenModel(String tokenNo, String patientName, String status){
        this.tokenNo = tokenNo;
        this.patientName = patientName;
        this.status = status;
    }

    public String getTokenNo(){ return tokenNo; }
    public String getPatientName(){ return patientName; }
    public String getStatus(){ return status; }
}
//finishes