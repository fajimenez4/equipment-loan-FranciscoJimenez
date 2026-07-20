package com.example.equipment_loan_FranciscoJimenez.service;

import com.example.equipment_loan_FranciscoJimenez.dto.LoanResponse;
import com.example.equipment_loan_FranciscoJimenez.exception.BorrowerBlockedException;
import com.example.equipment_loan_FranciscoJimenez.exception.EquipmentAlreadyLoanedException;
import com.example.equipment_loan_FranciscoJimenez.exception.InvalidLoanRequestException;
import com.example.equipment_loan_FranciscoJimenez.model.EquipmentLoan;
import com.example.equipment_loan_FranciscoJimenez.repository.LoanRepository;
import com.example.equipment_loan_FranciscoJimenez.service.external.EquipmentPolicyClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

public class LoanServiceTest {

    // Datos personalizados del estudiante
    private static final String BORROWER_EMAIL = "jimenez.francisco@espe.ec";
    private static final String EQUIPMENT_CODE = "LAPTOP-JIMENEZ";

    private LoanRepository loanRepository;
    private EquipmentPolicyClient equipmentPolicyClient;
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        // ARRANGE comun para todos los tests
        loanRepository = Mockito.mock(LoanRepository.class);
        equipmentPolicyClient = Mockito.mock(EquipmentPolicyClient.class);
        loanService = new LoanService(loanRepository, equipmentPolicyClient);
    }

    // Caso 1: Creacion exitosa de un prestamo
    @Test
    void createLoan_validData_shouldReturnResponseAndSaveLoan() {
        // ARRANGE
        Mockito.when(equipmentPolicyClient.isBorrowerBlocked(BORROWER_EMAIL)).thenReturn(false);
        Mockito.when(loanRepository.existsActiveLoanByEquipmentCode(EQUIPMENT_CODE)).thenReturn(false);
        Mockito.when(loanRepository.save(ArgumentMatchers.any(EquipmentLoan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        LoanResponse response = loanService.createLoan(EQUIPMENT_CODE, BORROWER_EMAIL, 5);

        // ASSERT respuesta y codigo de aprobacion
        Assertions.assertNotNull(response.getLoanId(), "El loanId no debe ser null");
        Assertions.assertNotNull(response.getApprovalCode(), "El approvalCode no debe ser null");
        Assertions.assertTrue(response.getApprovalCode().startsWith("APR-"), "El codigo debe iniciar con APR-");

        // ASSERT almacenamiento del prestamo
        Mockito.verify(loanRepository).save(ArgumentMatchers.any(EquipmentLoan.class));
    }

    // Caso 2: Correo electrónico inválido
    @Test
    void createLoan_invalidEmail_shouldThrowException_andNotCallDependencies() {
        // ARRANGE
        String invalidEmail = "jimenez.francisco-espe.edu.ec";

        // ACT + ASSERT
        InvalidLoanRequestException exception = Assertions.assertThrows(
                InvalidLoanRequestException.class,
                () -> loanService.createLoan(EQUIPMENT_CODE, invalidEmail, 5),
                "Debe lanzar InvalidLoanRequestException por correo invalido"
        );
        Assertions.assertEquals("Invalid email format", exception.getMessage());

        // ASSERT no interacciones
        Mockito.verifyNoInteractions(loanRepository, equipmentPolicyClient);
    }

    // Caso 3: Cantidad de días fuera del rango permitido
    @Test
    void createLoan_loanDaysOutOfRange_shouldThrowException_andNotCallDependencies() {
        // ARRANGE
        int invalidDays = 20;

        // ACT + ASSERT
        InvalidLoanRequestException exception = Assertions.assertThrows(
                InvalidLoanRequestException.class,
                () -> loanService.createLoan(EQUIPMENT_CODE, BORROWER_EMAIL, invalidDays),
                "Debe lanzar InvalidLoanRequestException por días fuera de rango"
        );
        Assertions.assertEquals("Loan days must be between 1 and 15", exception.getMessage());

        // ASSERT no interacciones
        Mockito.verifyNoInteractions(loanRepository, equipmentPolicyClient);
    }

    // Caso 4: Equipo ya prestado
    @Test
    void createLoan_equipmentAlreadyLoaned_shouldThrowException_andNeverSave() {
        // ARRANGE
        Mockito.when(equipmentPolicyClient.isBorrowerBlocked(BORROWER_EMAIL)).thenReturn(false);
        Mockito.when(loanRepository.existsActiveLoanByEquipmentCode(EQUIPMENT_CODE)).thenReturn(true);

        // ACT + ASSERT
        EquipmentAlreadyLoanedException exception = Assertions.assertThrows(
                EquipmentAlreadyLoanedException.class,
                () -> loanService.createLoan(EQUIPMENT_CODE, BORROWER_EMAIL, 5),
                "Debe lanzar EquipmentAlreadyLoanedException si el equipo ya esta prestado"
        );
        Assertions.assertEquals("Equipment is already loaned", exception.getMessage());

        // ASSERT verify de la consulta realizada
        Mockito.verify(loanRepository).existsActiveLoanByEquipmentCode(EQUIPMENT_CODE);

        // ASSERT never() -> nunca se guarda el prestamo
        Mockito.verify(loanRepository, Mockito.never()).save(ArgumentMatchers.any(EquipmentLoan.class));
    }

}

// commit: test: pruebas unitarias LoanService Francisco Jimenez
