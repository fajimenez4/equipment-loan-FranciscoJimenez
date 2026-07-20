package com.example.equipment_loan_FranciscoJimenez.service;
import com.example.equipment_loan_FranciscoJimenez.dto.LoanResponse;
import com.example.equipment_loan_FranciscoJimenez.exception.BorrowerBlockedException;
import com.example.equipment_loan_FranciscoJimenez.exception.EquipmentAlreadyLoanedException;
import com.example.equipment_loan_FranciscoJimenez.exception.InvalidLoanRequestException;
import com.example.equipment_loan_FranciscoJimenez.model.EquipmentLoan;
import com.example.equipment_loan_FranciscoJimenez.repository.LoanRepository;
import com.example.equipment_loan_FranciscoJimenez.service.external.EquipmentPolicyClient;

import java.util.UUID;
import java.util.regex.Pattern;
public class LoanService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private final LoanRepository loanRepository;
    private final EquipmentPolicyClient equipmentPolicyClient;

    public LoanService(LoanRepository loanRepository, EquipmentPolicyClient equipmentPolicyClient) {
        this.loanRepository = loanRepository;
        this.equipmentPolicyClient = equipmentPolicyClient;
    }

    public LoanResponse createLoan(String equipmentCode, String borrowerEmail, int loanDays) {
        if (equipmentCode == null || equipmentCode.isBlank()) {
            throw new InvalidLoanRequestException("Equipment code must not be null or empty");
        }

        if (borrowerEmail == null || !EMAIL_PATTERN.matcher(borrowerEmail).matches()) {
            throw new InvalidLoanRequestException("Invalid email format");
        }

        if (loanDays < 1 || loanDays > 15) {
            throw new InvalidLoanRequestException("Loan days must be between 1 and 15");
        }

        if (equipmentPolicyClient.isBorrowerBlocked(borrowerEmail)) {
            throw new BorrowerBlockedException("Borrower is blocked by institutional policy");
        }

        if (loanRepository.existsActiveLoanByEquipmentCode(equipmentCode)) {
            throw new EquipmentAlreadyLoanedException("Equipment is already loaned");
        }

        EquipmentLoan loan = new EquipmentLoan(equipmentCode, borrowerEmail, loanDays);
        loan.setStatus("APPROVED");
        EquipmentLoan saved = loanRepository.save(loan);

        String approvalCode = "APR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        return new LoanResponse(saved.getId(), approvalCode);
    }
}

// commit: feat: equipment loan Francisco Jimenez
