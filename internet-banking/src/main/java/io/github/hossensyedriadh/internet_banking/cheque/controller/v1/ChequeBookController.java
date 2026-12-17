package io.github.hossensyedriadh.internet_banking.cheque.controller.v1;

import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeBookModel;
import io.github.hossensyedriadh.internet_banking.cheque.service.ChequeBookService;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeBookStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/api/v1/cheque-books", produces = {MediaType.APPLICATION_JSON_VALUE})
public class ChequeBookController {
    private final ChequeBookService chequeBookService;

    @Autowired
    public ChequeBookController(ChequeBookService chequeBookService) {
        this.chequeBookService = chequeBookService;
    }

    @GetMapping
    public ResponseEntity<List<ChequeBookModel>> fetchChequeBooks(@RequestParam(value = "accountId", required = false) Long accountId, @RequestParam(value = "status", required = false) ChequeBookStatus status) {
        List<ChequeBookModel> books = this.chequeBookService.getChequeBooks(accountId, status);

        return ResponseEntity.ok(books);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChequeBookModel> fetchChequeBook(@PathVariable("id") Long id) {
        Optional<ChequeBookModel> chequeBook = this.chequeBookService.getChequeBook(id);

        return chequeBook.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
