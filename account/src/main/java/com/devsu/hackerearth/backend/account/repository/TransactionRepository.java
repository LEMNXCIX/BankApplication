package com.devsu.hackerearth.backend.account.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devsu.hackerearth.backend.account.model.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountId(Long accountId);

    @Query("select t from Transaction t, Account a where t.accountId = a.id and a.clientId = :clientId and t.date between :start and :end order by t.id desc")
    List<Transaction> findByClientAndDate(
      @Param("clientId") Long clientId,
      @Param("start") Date start,
      @Param("end") Date end
    );

    @Query("select t from Transaction t where t.accountId = :accountId order by t.date desc, t.id desc")
    Optional<Transaction> findLastByAccountId(@Param("accountId") Long accountId);
}
