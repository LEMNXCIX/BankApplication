package com.devsu.hackerearth.backend.client.model.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClientDto {

	private Long id;
	@NotNull(message = "El DNI es requerido")
	private String dni;
	@NotNull(message =  "El nombre es requerido")
	private String name;
	@NotNull(message = "La contrasena es requerida")
	private String password;
	private String gender;
	@Positive
	private int age;
	private String address;
	private String phone;
	private boolean isActive;
}
