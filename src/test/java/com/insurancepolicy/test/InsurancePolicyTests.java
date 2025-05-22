package com.insurancepolicy.test;

import com.insurancepolicy.controller.InsurancePolicyController;
import com.insurancepolicy.dto.InsurancePolicyDTO;
import com.insurancepolicy.entity.InsurancePolicy;
import com.insurancepolicy.exception.NotFoundException;
import com.insurancepolicy.repo.InsurancePolicyRepository;
import com.insurancepolicy.service.InsurancePolicyService;
import com.insurancepolicy.service.impl.InsurancePolicyServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class InsurancePolicyTests {

    // Controller Layer
    @Mock
    private InsurancePolicyService insurancePolicyService;

    @InjectMocks
    private InsurancePolicyController insurancePolicyController;

    // Service Layer
    @Mock
    private InsurancePolicyRepository insurancePolicyRepository;

    @InjectMocks
    private InsurancePolicyServiceImpl insurancePolicyServiceImpl;

    private InsurancePolicyDTO policyDTO;
    private InsurancePolicy policy;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // DTO
        policyDTO = new InsurancePolicyDTO();
        policyDTO.setPolicyId(1L);
        policyDTO.setPolicyNumber("POL123");
        policyDTO.setPolicyType("Life");
        policyDTO.setPremiumAmount(BigDecimal.valueOf(1000.0));
        policyDTO.setStartDate(new Date());
        policyDTO.setEndDate(new Date(System.currentTimeMillis() + 86400000L));
        policyDTO.setActive(true);
        policyDTO.setCustomerId(101);

        // Entity
        policy = new InsurancePolicy();
        policy.setPolicyId(1L);
        policy.setPolicyNumber("POL123");
        policy.setPolicyType("Life");
        policy.setPremiumAmount(BigDecimal.valueOf(1000.0));
        policy.setStartDate(policyDTO.getStartDate());
        policy.setEndDate(policyDTO.getEndDate());
        policy.setActive(true);
        policy.setCustomerId(101);
    }

    // -------------------- Controller Tests --------------------

    @Test
    void testGetAllPoliciesController() {
        when(insurancePolicyService.getAllPolicies()).thenReturn(List.of(policyDTO));
        ResponseEntity<List<InsurancePolicyDTO>> response = insurancePolicyController.getAllPolicies();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testGetPolicyByIdController() {
        when(insurancePolicyService.getInsurancePolicyById(1L)).thenReturn(policyDTO);
        ResponseEntity<InsurancePolicyDTO> response = insurancePolicyController.getPolicyById(1L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("POL123", response.getBody().getPolicyNumber());
    }

    @Test
    void testCreatePolicyController() {
        when(insurancePolicyService.createInsurancePolicy(any())).thenReturn(policyDTO);
        ResponseEntity<InsurancePolicyDTO> response = insurancePolicyController.createPolicy(policyDTO);
        assertEquals(201, response.getStatusCodeValue());
        assertEquals("POL123", response.getBody().getPolicyNumber());
    }

    @Test
    void testUpdatePolicyController() {
        when(insurancePolicyService.updateInsurancePolicy(eq(1L), any())).thenReturn(policyDTO);
        ResponseEntity<InsurancePolicyDTO> response = insurancePolicyController.updatePolicy(1L, policyDTO);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testDeletePolicyController() {
        when(insurancePolicyService.deleteInsurancePolicy(1L)).thenReturn(true); // ✅ FIXED
        ResponseEntity<Void> response = insurancePolicyController.deletePolicy(1L);
        assertEquals(204, response.getStatusCodeValue());
    }

    // -------------------- Service Tests --------------------

    @Test
    void testGetAllPoliciesService() {
        when(insurancePolicyRepository.findAll()).thenReturn(List.of(policy));
        List<InsurancePolicyDTO> result = insurancePolicyServiceImpl.getAllPolicies();
        assertEquals(1, result.size());
        assertEquals("POL123", result.get(0).getPolicyNumber());
    }

    @Test
    void testGetInsurancePolicyByIdSuccess() {
        when(insurancePolicyRepository.findById(1L)).thenReturn(Optional.of(policy));
        InsurancePolicyDTO result = insurancePolicyServiceImpl.getInsurancePolicyById(1L);
        assertEquals("POL123", result.getPolicyNumber());
    }

    @Test
    void testGetInsurancePolicyByIdNotFound() {
        when(insurancePolicyRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> insurancePolicyServiceImpl.getInsurancePolicyById(1L));
    }

    @Test
    void testCreateInsurancePolicy() {
        when(insurancePolicyRepository.save(any())).thenReturn(policy);
        InsurancePolicyDTO result = insurancePolicyServiceImpl.createInsurancePolicy(policyDTO);
        assertEquals("POL123", result.getPolicyNumber());
    }

    @Test
    void testUpdateInsurancePolicySuccess() {
        when(insurancePolicyRepository.findById(1L)).thenReturn(Optional.of(policy));
        InsurancePolicyDTO result = insurancePolicyServiceImpl.updateInsurancePolicy(1L, policyDTO);
        assertEquals("POL123", result.getPolicyNumber());
    }

    @Test
    void testUpdateInsurancePolicyNotFound() {
        when(insurancePolicyRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> insurancePolicyServiceImpl.updateInsurancePolicy(1L, policyDTO));
    }

    @Test
    void testDeleteInsurancePolicySuccess() {
        when(insurancePolicyRepository.findById(1L)).thenReturn(Optional.of(policy));
        boolean result = insurancePolicyServiceImpl.deleteInsurancePolicy(1L);
        assertTrue(result);
        verify(insurancePolicyRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteInsurancePolicyNotFound() {
        when(insurancePolicyRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> insurancePolicyServiceImpl.deleteInsurancePolicy(1L));
    }
}
