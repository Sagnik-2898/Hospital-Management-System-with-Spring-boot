package com.hospital.service;

import com.hospital.dto.BillingRequest;
import com.hospital.dto.BillingResponse;

import java.util.List;

public interface BillingService {
    BillingResponse addBill(BillingRequest request);
    List<BillingResponse> getBillsForPatient(String username);
    List<BillingResponse> getAllBills();
    void deleteBill(Long id);
    BillingResponse updateStatus(Long id, String status);
    List<BillingResponse> getByStatus(String status); 
}
