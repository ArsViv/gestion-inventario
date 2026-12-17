package com.inventario.controller;

import com.inventario.dto.LotDtos.CreateLotRequest;
import com.inventario.dto.LotDtos.DispatchResultResponse;
import com.inventario.dto.LotDtos.FefoDispatchRequest;
import com.inventario.dto.LotDtos.LotResponse;
import com.inventario.dto.LotDtos.TraceabilityResponse;
import com.inventario.store.InMemoryLotStore;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/lotes")
public class LotController {

    private final InMemoryLotStore store;

    public LotController(InMemoryLotStore store) {
        this.store = store;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LotResponse create(@Valid @RequestBody CreateLotRequest request) {
        return store.createLot(request);
    }

    @GetMapping
    public List<LotResponse> list(@RequestParam(required = false) String producto) {
        return store.findAll(producto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LotResponse> getById(@PathVariable String id) {
        return store.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/despacho-fefo")
    public DispatchResultResponse dispatchFefo(@Valid @RequestBody FefoDispatchRequest request) {
        return store.dispatchFefo(request);
    }

    @GetMapping("/trazabilidad/{codigoLote}")
    public TraceabilityResponse traceability(@PathVariable String codigoLote) {
        return new TraceabilityResponse(codigoLote, store.traceByLotCode(codigoLote));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleBadRequest(IllegalArgumentException ex) {
        return Map.of("error", ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleConflict(IllegalStateException ex) {
        return Map.of("error", ex.getMessage());
    }
}