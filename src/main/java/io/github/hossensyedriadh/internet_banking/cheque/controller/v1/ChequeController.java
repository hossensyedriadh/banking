package io.github.hossensyedriadh.internet_banking.cheque.controller.v1;

import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeCancelRequest;
import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeModel;
import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeStopRequest;
import io.github.hossensyedriadh.internet_banking.cheque.service.ChequeService;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/api/v1/cheques", produces = {MediaType.APPLICATION_JSON_VALUE})
public class ChequeController {
    private final ChequeService chequeService;

    @Autowired
    public ChequeController(ChequeService chequeService) {
        this.chequeService = chequeService;
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<ChequeModel>> fetchCheques(@PathVariable("bookId") Long bookId, @RequestParam(value = "status", required = false) ChequeStatus status) {
        List<ChequeModel> cheques = this.chequeService.getCheques(bookId, status);

        return ResponseEntity.ok(cheques);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChequeModel> fetchCheque(@PathVariable("id") Long id) {
        Optional<ChequeModel> cheque = this.chequeService.getCheque(id);

        return cheque.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{no}")
    public ResponseEntity<ChequeModel> fetchChequeByNumber(@PathVariable("no") Long no) {
        Optional<ChequeModel> cheque = this.chequeService.getChequeByNumber(no);

        return cheque.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(value = "/{id}/stop", consumes = {MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<Void> stopCheque(@PathVariable("id") Long id, @RequestBody ChequeStopRequest chequeStopRequest) {
        this.chequeService.stopCheque(id, chequeStopRequest);

        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/cancellation", consumes = {MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<Void> cancelCheque(@PathVariable("id") Long id, @RequestBody ChequeCancelRequest chequeCancelRequest) {
        this.chequeService.cancelCheque(id, chequeCancelRequest);

        return ResponseEntity.noContent().build();
    }
}
