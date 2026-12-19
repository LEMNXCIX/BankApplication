package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

@Service
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;

	public ClientServiceImpl(ClientRepository clientRepository) {
		this.clientRepository = clientRepository;
	}

	@Override
	@Transactional(readOnly=true)
	public List<ClientDto> getAll() {
		// Get all clients
		return clientRepository.findAll()
			.stream()
			.map(this::toDto)
			.collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly=true)
	public ClientDto getById(Long id) {
		// Get clients by id
		return clientRepository.findById(id)
			.map(this::toDto)
			.orElse(null);
	}

	@Override
	@Transactional
	public ClientDto create(ClientDto clientDto) {
		// Create client

		if(clientRepository.findByDni(clientDto.getDni()).isPresent())
		{
				throw new IllegalArgumentException("Ya existe un cliente con el DNI: "+clientDto.getDni());
		}
		clientDto.setId(null);
		clientDto.setActive(false);
		clientDto.setPassword(codificarPassword(clientDto.getPassword()));

		return toDto(clientRepository.save(toEntity(clientDto)));
	}

	@Override
	@Transactional
	public ClientDto update(ClientDto clientDto) {
		// Update client
		Client clienteActual = clientRepository.findById(clientDto.getId())
			.orElseThrow(()-> new IllegalArgumentException("El cliente no existe"));

		clienteActual.setName(clientDto.getName());
		clienteActual.setPassword(codificarPassword(clientDto.getPassword()));
		clienteActual.setGender(clientDto.getGender());
		clienteActual.setAge(clientDto.getAge());
		clienteActual.setActive(clientDto.isActive());
		clienteActual.setAddress(clientDto.getAddress());
		clienteActual.setPhone(clientDto.getPhone());

		return toDto(clientRepository.save(clienteActual));
	}

	@Override
	@Transactional
    public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
        // Partial update account
				return clientRepository.findById(id)
					.map(cliente->
						{
							cliente.setActive(partialClientDto.isActive());
							return toDto(cliente);
						})
					.orElseThrow(()-> new IllegalArgumentException("El cliente no existe"));
    }

	@Override
	@Transactional
	public void deleteById(Long id) {
		// Delete client
		Client clienteActual = clientRepository.findById(id)
			.orElseThrow(()-> new IllegalArgumentException("El cliente no existe"));

		clientRepository.delete(clienteActual);
	}

	private ClientDto toDto(Client client)
	{
		return new ClientDto(
			client.getId(),
			client.getDni(),
			client.getName(),
			client.getPassword(),
			client.getGender(),
			client.getAge(),
			client.getAddress(),
			client.getPhone(),
			client.isActive()

		);
	}

	private Client toEntity(ClientDto clientDto)
	{
		Client client = new Client();

		client.setId(clientDto.getId());
		client.setDni(clientDto.getDni());
		client.setName(clientDto.getName());
		client.setPassword(clientDto.getPassword());
		client.setGender(clientDto.getGender());
		client.setAge(clientDto.getAge());
		client.setPhone(clientDto.getPhone());
		client.setActive(clientDto.isActive());
		client.setAddress(clientDto.getAddress());

		return client;
	}

	private String codificarPassword(String password)
	{
		PasswordEncoder encoder = new BCryptPasswordEncoder(10);
		return encoder.encode(password);
	}
}
