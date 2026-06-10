package com.example.accountservice.web;

import com.example.accountservice.service.TransactionService;
import com.example.accountservice.web.dto.TransactionResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/search")
    public List<TransactionResponse> search(@RequestParam String merchant) {
        return transactionService.searchByMerchant(merchant).stream()
                .map(TransactionResponse::from)
                .toList();
    }
}
