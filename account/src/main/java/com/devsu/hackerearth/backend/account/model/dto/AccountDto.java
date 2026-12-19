package com.devsu.hackerearth.backend.account.model.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountDto {

	private Long id;

	@NotNull(message = "El numero de cuenta es requerido.")
	private String number;
	@NotNull(message = "El tipo de cuenta es requerido")
	private String type;
	@NotNull(message = "El monto inicial es requerido")
	@PositiveOrZero
	private Double initialAmount;
	private boolean isActive;
	@NotNull(message = "La cuenta debe estar asociada a un cliente")
	private Long clientId;
}
