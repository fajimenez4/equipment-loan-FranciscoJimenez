package com.example.equipment_loan_FranciscoJimenez.repository;

import com.example.equipment_loan_FranciscoJimenez.model.EquipmentLoan;

public interface LoanRepository {
    EquipmentLoan save(EquipmentLoan equipmentLoan);
    boolean existsActiveLoanByEquipmentCode(String equipmentCode);
}

// commit: feat: interfaz LoanRepository Francisco Jimenez
