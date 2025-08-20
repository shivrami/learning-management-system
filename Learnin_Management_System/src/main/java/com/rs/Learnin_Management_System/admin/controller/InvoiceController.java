package com.rs.Learnin_Management_System.admin.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rs.Learnin_Management_System.admin.dto.InvoiceDTO;
import com.rs.Learnin_Management_System.admin.service.InvoiceService;

@RestController
@RequestMapping("/api/admin/invoices")
public class InvoiceController {

//    @Autowired
//    private InvoiceService invoiceService;

//    @GetMapping
//    public ResponseEntity<List<InvoiceDTO>> getAllInvoices() {
//        return ResponseEntity.ok(invoiceService.getAllInvoices());
//    }
}
