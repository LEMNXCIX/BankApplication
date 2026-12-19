package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

@Service
@Transactional
public class AccountServiceImpl implements AccountService {

	private final AccountRepository accountRepository;
    private final ClientEventService clientEventService;

	public AccountServiceImpl(
        AccountRepository accountRepository,
        ClientEventService clientEventService
    )
    {
		this.accountRepository = accountRepository;
        this.clientEventService = clientEventService;
	}

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> getAll() {

		return accountRepository.findAll()
            .stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountDto getById(Long id) {
        // Get accounts by id
		return accountRepository.findById(id)
            .map(this::toDto)
            .orElse(null);
    }

    @Override
    @Transactional
    public AccountDto create(AccountDto accountDto) {
        // Create account
        if (accountDto == null)
        {
            throw new IllegalArgumentException("Por favor ingrese los datos correspondientes");
        }

        if(accountRepository.findByNumber(accountDto.getNumber()).isPresent())
        {
            throw new IllegalArgumentException("El numero de cuenta "+accountDto.getNumber()+" ya se encuentra registrado, por favor revisar.");
        }

        if(!(clientEventService.findClientName(accountDto.getClientId()).isPresent()))
        {
            throw new IllegalArgumentException("El cliente ingresado no existe");
        }

		return toDto(accountRepository.save(toEntity(accountDto)));
    }

    @Override
    @Transactional
    public AccountDto update(AccountDto accountDto) {
        // Update account
        if (accountDto == null)
        {
            throw new IllegalArgumentException("Por favor ingrese los datos correspondientes");
        }

        Account cuentaActual = accountRepository.findById(accountDto.getId())
            .orElseThrow(()-> new IllegalArgumentException("La cuenta no existe"));

        accountRepository.findByNumber(accountDto.getNumber())
            .filter( cuenta -> !cuenta.getId().equals(cuentaActual.getId()))
            .ifPresent( cuenta ->
                {
                    throw new IllegalArgumentException("El numero de cuenta ta se encuentra registrado");
                });

        if(!accountDto.getClientId().equals(cuentaActual.getClientId())
            && !(clientEventService.findClientName(accountDto.getClientId()).isPresent()))
        {
            throw new IllegalArgumentException("El cliente ingresado no existe");
        }

        cuentaActual.setNumber(accountDto.getNumber());
        cuentaActual.setType(accountDto.getType());
        cuentaActual.setClientId(accountDto.getClientId());
        cuentaActual.setActive(accountDto.isActive());
        cuentaActual.setInitialAmount(accountDto.getInitialAmount());

		return toDto(accountRepository.save(cuentaActual));
    }

    @Override
    @Transactional
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        // Partial update account

        if(partialAccountDto == null)
        {
            throw new IllegalArgumentException("Los datos son requeridos");
        }

		return accountRepository.findById(id)
            .map( account  ->
                {
                    account.setActive(partialAccountDto.isActive());
                    return toDto(accountRepository.save(account));
                })
            .orElse(null);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        // Delete account
        Account cuentaActual = accountRepository.findById(id)
            .orElseThrow(()-> new IllegalArgumentException("La cuenta no existe"));
        accountRepository.delete(cuentaActual);
    }

    private AccountDto toDto(Account entity)
    {
       return new AccountDto(
        entity.getId(),
        entity.getNumber(),
        entity.getType(),
        entity.getInitialAmount(),
        entity.isActive(),
        entity.getClientId());
    }

    private Account toEntity(AccountDto dto)
    {
        Account account = new Account();

        account.setId(dto.getId());
        account.setNumber(dto.getNumber());
        account.setType(dto.getType());
        account.setInitialAmount(dto.getInitialAmount());
        account.setActive(dto.isActive());
        account.setClientId(dto.getClientId());
        return account;
    }

}
