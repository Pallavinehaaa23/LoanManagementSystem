package com.pallavi.LoanManagementSystem.controllers;

import com.pallavi.LoanManagementSystem.EmailService;
import com.pallavi.LoanManagementSystem.DTO.LoanForm;
import com.pallavi.LoanManagementSystem.entity.Document;
import com.pallavi.LoanManagementSystem.entity.Loan;
import com.pallavi.LoanManagementSystem.entity.User;
import com.pallavi.LoanManagementSystem.repositories.LoanRepo;
import com.pallavi.LoanManagementSystem.repositories.UserRepo;
import com.pallavi.LoanManagementSystem.security.jwt.AESUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;



@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanRepo loanRepo;

    @Autowired
    private UserRepo userRepo;
    @Autowired
    private EmailService emailService;
    // Create a new loan for a user
    @PostMapping(value = "/user/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Loan> createLoan(
        @PathVariable Long userId,
        @ModelAttribute LoanForm loanForm
    ) {
        Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setLoanPurpose(loanForm.getLoanPurpose());
        loan.setAmount(loanForm.getAmount());
        loan.setRepaymentTerm(loanForm.getRepaymentTerm());
        loan.setInterestRate(loanForm.getInterestRate());
        loan.setMonthlyPayment(loanForm.getMonthlyPayment());
        loan.setStatus(loanForm.getStatus() != null ? loanForm.getStatus() : "PENDING");
        loan.setCreatedAt(LocalDate.now());
        loan.setUpdatedAt(LocalDate.now());

        List<MultipartFile> files = loanForm.getDocuments();
        List<String> types = loanForm.getDocumentTypes();

        List<Document> docs = new ArrayList<>();
        if (files != null && types != null && files.size() == types.size()) {
            for (int i = 0; i < files.size(); i++) {
                MultipartFile file = files.get(i);
                String type = types.get(i);

                if (!file.isEmpty()) {
                    try {
                        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                        Path filePath = Paths.get("uploads", fileName);
                        Files.createDirectories(filePath.getParent());
                        Files.write(filePath, file.getBytes());

                        Document doc = new Document();
                        doc.setDocumentType(type); // ✅ use provided type
                        doc.setFilePath(filePath.toString());
                        doc.setStatus("PENDING");
                        doc.setLoan(loan);
                        docs.add(doc);
                    } catch (IOException e) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                    }
                }
            }
        }

        loan.setDocuments(docs);
        Loan savedLoan = loanRepo.save(loan);

        // emailService.sendLoanConfirmationEmail(user.getEmail(), user.getName());

        return ResponseEntity.ok(savedLoan);
    }


    // Get all loans
    @GetMapping
    public ResponseEntity<List<Loan>> getAllLoans() {
        return ResponseEntity.ok(loanRepo.findAll());
    }

    // Get loan by ID
    @GetMapping("/{id}")
    public ResponseEntity<Loan> getLoanById(@PathVariable Long id) {
        return loanRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update loan
    @PutMapping("/{id}")
    public ResponseEntity<Loan> updateLoan(@PathVariable Long id, @RequestBody Loan updatedLoan) {
        return loanRepo.findById(id).map(loan -> {
            loan.setAmount(updatedLoan.getAmount());
            loan.setInterestRate(updatedLoan.getInterestRate());
            loan.setRepaymentTerm(updatedLoan.getRepaymentTerm());
            loan.setMonthlyPayment(updatedLoan.getMonthlyPayment());
            loan.setLoanPurpose(updatedLoan.getLoanPurpose());
            loan.setStatus(updatedLoan.getStatus());
            loan.setUpdatedAt(LocalDate.now());
            return ResponseEntity.ok(loanRepo.save(loan));
        }).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/approve/{id}")
    public ResponseEntity<Loan> updateStatusLoan(@PathVariable Long id,@RequestBody Map<String, String> request) {

   	 String officerEmail = request.get("officeremail");
   	    String encryptedEmailPassword = 
   	    		AESUtil.decrypt(request.get("officeremailPassword"));
        return loanRepo.findById(id).map(loan -> {
            loan.setStatus("APPROVED");
            Loan updatedLoan = loanRepo.save(loan);
            emailService.sendEmail(
                    officerEmail,
                   encryptedEmailPassword,
                    loan.getUser().getEmail(),
                    "Loan APPROVED ",
                    "Dear " + loan.getUser().getName() + ",\n\nYour loan has been approved ."
                );
            return ResponseEntity.ok(updatedLoan);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/reject/{id}")
    public ResponseEntity<Loan> rejectStatusLoan(@PathVariable Long id,@RequestBody Map<String, String> request) {

    	 String officerEmail = request.get("officeremail");
    	    String encryptedEmailPassword = 
    	    		AESUtil.decrypt(request.get("officeremailPassword"));

        return loanRepo.findById(id).map(loan -> {
            loan.setStatus("REJECTED");
            Loan updatedLoan = loanRepo.save(loan);

emailService.sendEmail(
            officerEmail,
           encryptedEmailPassword,
            loan.getUser().getEmail(),
            "Loan REJECTED ",
            "Dear " + loan.getUser().getName() + ",\n\nYour loan has been rejected ."
        );

            return ResponseEntity.ok(updatedLoan);
        }).orElse(ResponseEntity.notFound().build());
    }

    // Delete loan
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLoan(@PathVariable Long id) {
    	
        if (loanRepo.existsById(id)) {
            loanRepo.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
