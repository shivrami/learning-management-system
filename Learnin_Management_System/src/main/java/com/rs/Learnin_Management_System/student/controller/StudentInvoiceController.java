package com.rs.Learnin_Management_System.student.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rs.Learnin_Management_System.admin.dto.InvoiceDTO;
import com.rs.Learnin_Management_System.student.service.StudentInvoiceService;

@RestController
@RequestMapping("/api/student/invoices")
public class StudentInvoiceController {
//
//    @Autowired
//    private StudentInvoiceService invoiceService;
//
//    @GetMapping
//    public ResponseEntity<List<InvoiceDTO>> getInvoices(Principal principal) {
//        Long studentId = getUserIdFromPrincipal(principal);
//        return ResponseEntity.ok(invoiceService.getMyInvoices(studentId));
//    }
//
//    private Long getUserIdFromPrincipal(Principal principal) {
//        return 3L; // mocked
//    }
}
