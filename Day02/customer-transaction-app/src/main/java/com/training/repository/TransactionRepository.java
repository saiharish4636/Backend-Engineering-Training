package com.training.repository;

import com.training.exception.DuplicateTransactionException;
import com.training.model.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionRepository implements Repository<Transaction, Integer> {
    private final ArrayList<Transaction> transactions = new ArrayList<>();

    @Override
    public void save(Transaction transaction) {
        if (existsById(transaction.id())) {
            throw new DuplicateTransactionException(transaction.id());
        }
        transactions.add(transaction);
    }

    @Override
    public Optional<Transaction> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return transactions.stream().filter(t -> t.id() == id).findFirst();
    }

    @Override
    public List<Transaction> findAll() {
        return List.copyOf(transactions);
    }

    @Override
    public boolean existsById(Integer id) {
        return findById(id).isPresent();
    }
}
