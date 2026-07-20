package com.example.equipment_loan_FranciscoJimenez.dto;

public class LoanResponse {
    private final String loanId;
    private final String approvalCode;

    public LoanResponse(String loanId, String approvalCode) {
        this.loanId = loanId;
        this.approvalCode = approvalCode;
    }

    public String getLoanId() {
        return loanId;
    }

    public String getApprovalCode() {
        return approvalCode;
    }
}

// commit: feat: dto LoanResponse Francisco Jimenez
