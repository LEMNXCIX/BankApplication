package com.devsu.hackerearth.backend.account.service;


import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

	private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final ClientEventService clientEventService;

	public TransactionServiceImpl(TransactionRepository transactionRepository) {
		this(transactionRepository, null, null);
	}

    @Autowired
    public TransactionServiceImpl(
         TransactionRepository transactionRepository,
         AccountRepository accountRepository,
         ClientEventService clientEventService
    )
    {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.clientEventService = clientEventService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getAll() {
        // Get all transactions
		return transactionRepository.findAll()
            .stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly=true)
    public TransactionDto getById(Long id) {
        // Get transactions by id
		return transactionRepository.findById(id)
            .map(this::toDto)
            .orElse(null);
    }

    @Override
    @Transactional
    public TransactionDto create(TransactionDto transactionDto) {
        // Create transaction

        Double balanceActualizado = calcularBalance(transactionDto);

        transactionDto.setId(null);
        transactionDto.setBalance(balanceActualizado);
        transactionDto.setDate(new Date());

		return toDto(transactionRepository.save(toEntity(transactionDto)));
    }

    @Override
    @Transactional
    public TransactionDto update(TransactionDto transactionDto)
    {
        Transaction transactionActual = transactionRepository.findById(transactionDto.getId())
            .orElseThrow(()-> new IllegalArgumentException("La transaccion no existe"));

        accountRepository.findById(transactionDto.getAccountId())
            .orElseThrow(() -> new IllegalArgumentException("El numero ingresado de cuenta no existe"));


        Double balanceActualizado = calcularBalance(transactionDto);

        transactionActual.setDate(transactionDto.getDate());
        transactionActual.setType(transactionDto.getType());
        transactionActual.setAmount(transactionDto.getAmount());
        transactionActual.setBalance(balanceActualizado);
        transactionActual.setAccountId(transactionDto.getAccountId());

       return toDto(transactionRepository.save(transactionActual));
    }

    @Override
    @Transactional
    public TransactionDto partialUpdate(Long id, TransactionDto transactionDto)
    {
        transactionRepository.findById(id)
            .orElseThrow(()-> new IllegalArgumentException("La transaccion no existe"));

        return transactionRepository.findById(id)
        .map(transaccion -> {
            if(transactionDto.getDate() != null)
            {
                transaccion.setDate(transactionDto.getDate());
            }

            if(transactionDto.getType() != null)
            {
                transaccion.setType(transactionDto.getType());
            }

            if(transactionDto.getAccountId() != null)
            {
                transaccion.setAccountId(transactionDto.getAccountId());
            }

            if(!transaccion.getAccountId().equals(transactionDto.getAccountId()) ||
                Double.compare(transaccion.getAmount(), transactionDto.getAmount()) != 0)
            {
                transaccion.setBalance(calcularBalance(transactionDto));
            }

            transaccion.setAmount(transactionDto.getAmount());

            return toDto(transaccion);
        })
        .orElse(null);
    }

    @Override
    @Transactional
    public void deleteById(Long id)
    {
        Transaction transaccionActual = transactionRepository.findById(id)
            .orElseThrow(()-> new IllegalArgumentException("La transaccion no existe"));

        transactionRepository.delete(transaccionActual);
    }

    @Override
    @Transactional(readOnly=true)
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        // Report
        Calendar calendarioFin = Calendar.getInstance();
        calendarioFin.setTime(dateTransactionEnd);
        calendarioFin.set(Calendar.HOUR_OF_DAY,23);
        calendarioFin.set(Calendar.MINUTE,59);
        calendarioFin.set(Calendar.SECOND, 59);
        calendarioFin.set(Calendar.MILLISECOND,999);

        Date fechaFin = calendarioFin.getTime();
        String nombreCliente = obtenerNombreCliente(clientId);
        if(nombreCliente ==null)
        {
            throw new IllegalArgumentException("No se ha podido obtener la informacion relacionada al cliente, verifique que exista");
        }

        Map<Long, Account> mapaCuentas = accountRepository.findByClientId(clientId)
            .stream()
            .collect(Collectors.toMap(Account::getId, Function.identity()));

        List<Transaction> transacciones = transactionRepository.findByClientAndDate(clientId, dateTransactionStart, fechaFin);

        return transacciones.stream()
                .map(transaccion ->{
                    Account cuenta = mapaCuentas.get(transaccion.getAccountId());
                    if (cuenta == null)
                    {
                        throw new IllegalArgumentException("No se encontro la cuenta asociada a las transacciones");
                    }
                    return new BankStatementDto(
                        transaccion.getDate(),
                        nombreCliente,
                        cuenta.getNumber(),
                        cuenta.getType(),
                        cuenta.getInitialAmount(),
                        cuenta.isActive(),
                        transaccion.getType(),
                        transaccion.getAmount(),
                        transaccion.getBalance());
                    })
                .collect(Collectors.toList());

    }

    @Override
    public TransactionDto getLastByAccountId(Long accountId) {
        // If you need it

        accountRepository.findById(accountId)
            .orElseThrow( () -> new IllegalArgumentException("La cuenta "+accountId+" no pudo se encontrada."));

        return transactionRepository.findLastByAccountId(accountId)
            .map(this::toDto)
            .orElse(null);
    }


    private TransactionDto toDto(Transaction entity)
    {
        return new TransactionDto(
            entity.getId(),
            entity.getDate(),
            entity.getType(),
            entity.getAmount(),
            entity.getBalance(),
            entity.getAccountId());
    }

    private Transaction toEntity(TransactionDto dto)
    {
        Transaction transaction = new Transaction();

        transaction.setId(dto.getId());
        transaction.setDate(dto.getDate());
        transaction.setType(dto.getType());
        transaction.setAmount(dto.getAmount());
        transaction.setBalance(dto.getBalance());
        transaction.setAccountId(dto.getAccountId());

        return transaction;

    }

    private String obtenerNombreCliente(Long id)
    {
        return clientEventService.findClientName(id)
            .orElse(null);
    }

    private Double calcularBalance(TransactionDto transactionDto)
    {
        if(transactionDto.getAmount() == 0)
        {
            throw new IllegalStateException("El valor de la transaccion no puede ser 0");
        }

        Account cuenta = accountRepository.findById(transactionDto.getAccountId())
            .orElseThrow( () -> new IllegalArgumentException("La cuenta "+transactionDto.getAccountId()+" no pudo se encontrada."));

        if(!cuenta.isActive())
        {
            throw new IllegalStateException("La cuenta ."+cuenta.getNumber()+" no se encuentra habilitada");
        }

        Double totalTransaccionesAnteriores = transactionRepository.findByAccountId(cuenta.getId())
            .stream()
            .filter(transaccion -> transactionDto.getId() == null || !transactionDto.getId().equals(transaccion.getId()))
            .mapToDouble(Transaction::getAmount).sum();

       //TransactionDto ultimaTransaccion = this.getLastByAccountId(transactionDto.getAccountId());

        Double balanceActual = cuenta.getInitialAmount() + totalTransaccionesAnteriores;
        Double balanceActualizado = balanceActual + transactionDto.getAmount();

        if(balanceActualizado < 0)
        {
            throw new IllegalStateException("Saldo no disponible.");
        }

        return balanceActualizado;
    }
}
