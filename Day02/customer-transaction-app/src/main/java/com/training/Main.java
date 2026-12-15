package com.training;

import com.training.console.ConsoleApp;
import com.training.repository.CustomerRepository;
import com.training.repository.TransactionRepository;
import com.training.service.CustomerService;
import com.training.service.ReportService;
import com.training.service.TransactionService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        CustomerService customers = new CustomerService(new CustomerRepository());
        TransactionService transactions = new TransactionService(new TransactionRepository(), customers);
        ReportService reports = new ReportService(transactions);

        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleApp(scanner, System.out, customers, transactions, reports).run();
        }
    }
}
