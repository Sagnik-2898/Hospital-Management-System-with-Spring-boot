// src/test/java/com/hospital/controller/BillingControllerTest.java
package com.hospital.controller;

import com.hospital.dto.BillingRequest;
import com.hospital.dto.BillingResponse;
import com.hospital.service.BillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BillingControllerTest {

    @Mock BillingService billingService;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        // wire the controller directly
        mvc = MockMvcBuilders.standaloneSetup(new BillingController(billingService)).build();
    }

    @Test
    void getAllBills_asAdmin_ok() throws Exception {
        BillingResponse r = new BillingResponse();
        r.setBillId(1L);
        r.setPatientUsername("alice");
        r.setAmount(500.0);
        r.setDescription("X-Ray");
        r.setStatus("UNPAID");
        r.setCreatedAt(LocalDateTime.now());

        when(billingService.getAllBills()).thenReturn(List.of(r));

        mvc.perform(get("/api/billing/all").accept(MediaType.APPLICATION_JSON))
           .andExpect(status().isOk())
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
           .andExpect(jsonPath("$[0].patientUsername").value("alice"))
           .andExpect(jsonPath("$[0].status").value("UNPAID"));
    }

    @Test
    void addBill_asAdmin_ok() throws Exception {
        BillingResponse resp = new BillingResponse();
        resp.setBillId(10L);
        resp.setPatientUsername("alice");
        resp.setAmount(200.0);
        resp.setDescription("Blood test");
        resp.setStatus("UNPAID");
        resp.setCreatedAt(LocalDateTime.now());

        when(billingService.addBill(any(BillingRequest.class))).thenReturn(resp);

        mvc.perform(post("/api/billing")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"patientUsername":"alice","amount":200.0,"description":"Blood test","status":"UNPAID"}
                        """))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.billId").value(10))
           .andExpect(jsonPath("$.patientUsername").value("alice"))
           .andExpect(jsonPath("$.status").value("UNPAID"));
    }
}
