package com.devsu.hackerearth.backend.account.controller;

import java.util.Date;
import java.util.List;

import javax.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

	public TransactionController(TransactionService transactionService) {
		this.transactionService = transactionService;
	}
		@GetMapping
    public ResponseEntity<List<TransactionDto>> getAll(){
		// api/transactions
		// Get all transactions
		return ResponseEntity.ok(transactionService.getAll());
	}

	@GetMapping("/{id}")
    public ResponseEntity<TransactionDto> get(@PathVariable Long id){
		// api/transactions/{id}
		// Get transactions by id
		TransactionDto transaccion = transactionService.getById(id);
		return transaccion == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(transaccion);
	}

	@PostMapping
	public ResponseEntity<TransactionDto> create(@Valid @RequestBody TransactionDto transactionDto){
		// api/transactions
		// Create transactions
		return ResponseEntity.status(201).body(transactionService.create(transactionDto));
	}

	@PutMapping("/{id}")
	public ResponseEntity<TransactionDto> update(@PathVariable Long id, @Valid @RequestBody TransactionDto transaccionDto)
	{
		transaccionDto.setId(id);
		TransactionDto transaccion = transactionService.update(transaccionDto);
		return transaccion == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(transaccion);
	}

	@PatchMapping("/{id}")
	public ResponseEntity<TransactionDto> partialUpdate(@PathVariable Long id, @Valid @RequestBody TransactionDto transaccionDto)
	{
		return ResponseEntity.ok(transactionService.partialUpdate(id, transaccionDto));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<TransactionDto> delete(@PathVariable Long id)
	{
		transactionService.deleteById(id);
		return ResponseEntity.ok().build();
	}

	@GetMapping("/clients/{clientId}/report")
    public ResponseEntity<List<BankStatementDto>> report(@PathVariable Long clientId, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateTransactionStart, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateTransactionEnd) {
		// api/transactions/clients/{clientId}/report
        // Get report
        return ResponseEntity.ok(transactionService.getAllByAccountClientIdAndDateBetween(clientId,dateTransactionStart,dateTransactionEnd));
	}
}
