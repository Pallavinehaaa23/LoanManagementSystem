package com.pallavi.LoanManagementSystem.DTO;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public class LoanForm {

	 private String loanPurpose;
	    private Double amount;
	    private Integer repaymentTerm;
	    private Double interestRate;
	    private Double monthlyPayment;
	    private String status;
	    private List<String> documentTypes;

	 

		private List<MultipartFile> documents;
	 public String getLoanPurpose() {
		return loanPurpose;
	}

	public void setLoanPurpose(String loanPurpose) {
		this.loanPurpose = loanPurpose;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public Integer getRepaymentTerm() {
		return repaymentTerm;
	}

	public void setRepaymentTerm(Integer repaymentTerm) {
		this.repaymentTerm = repaymentTerm;
	}

	public Double getInterestRate() {
		return interestRate;
	}

	public void setInterestRate(Double interestRate) {
		this.interestRate = interestRate;
	}

	public Double getMonthlyPayment() {
		return monthlyPayment;
	}

	public void setMonthlyPayment(Double monthlyPayment) {
		this.monthlyPayment = monthlyPayment;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public List<MultipartFile> getDocuments() {
		return documents;
	}

	public void setDocuments(List<MultipartFile> documents) {
		this.documents = documents;
	}

	   public List<String> getDocumentTypes() {
				return documentTypes;
			}

			public void setDocumentTypes(List<String> documentTypes) {
				this.documentTypes = documentTypes;
			}

}
