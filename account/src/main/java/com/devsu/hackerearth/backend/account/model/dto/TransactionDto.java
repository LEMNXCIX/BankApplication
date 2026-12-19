package com.devsu.hackerearth.backend.account.model.dto;

import java.util.Date;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TransactionDto {

	private Long id;

	@PastOrPresent(message = "La fecha no puede ser futura")
    private Date date;

		@NotBlank(message = "El tipo de transaccion es requerido")
	private String type;

	@NotNull(message = "El monto es requerido")
	private Double amount;

	private Double balance;
	
	@NotNull(message = "La transferencia debe estar asociada a una cuenta")
	private Long accountId;
}
