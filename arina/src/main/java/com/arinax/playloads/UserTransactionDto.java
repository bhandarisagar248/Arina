package com.arinax.playloads;
import java.time.LocalDateTime;
import lombok.Data;
@Data
public class UserTransactionDto {


	    private int transactionId;

	    private Integer userId;
	    private String title;
	    private Double amount; // Positive for credit, Negative for debit
	    private String type;   // "CREDIT" or "DEBIT"
	    private String reason; // e.g. "Ride Deduction", "Top-up"
	    private LocalDateTime dateTime;
}
