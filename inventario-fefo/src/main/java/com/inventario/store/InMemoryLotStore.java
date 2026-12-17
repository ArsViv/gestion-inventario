package com.inventario.store;

import com.inventario.dto.LotDtos.CreateLotRequest;
import com.inventario.dto.LotDtos.DispatchResultResponse;
import com.inventario.dto.LotDtos.FefoDispatchRequest;
import com.inventario.dto.LotDtos.LotConsumption;
import com.inventario.dto.LotDtos.LotResponse;
import com.inventario.model.LotItem;
import com.inventario.model.LotStatus;
import com.inventario.model.MovementRecord;
import com.inventario.model.MovementType;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLotStore {

    private final Map<String, LotItem> lotsById = new ConcurrentHashMap<>();
    private final List<MovementRecord> movements = new CopyOnWriteArrayList<>();
    private final Clock clock;

    public InMemoryLotStore(Clock clock) {
        this.clock = clock;
    }

    public LotResponse createLot(CreateLotRequest req) {
        LocalDate hoy = LocalDate.now(clock);
        if (req.fechaVencimiento().isBefore(hoy)) {
            throw new IllegalArgumentException("No se puede registrar un lote ya vencido (" + req.fechaVencimiento() + ")");
        }

        String id = UUID.randomUUID().toString().substring(0, 8);
        LotItem item = new LotItem(
                id,
                req.codigoLote().trim(),
                req.producto().trim(),
                req.cantidad(),
                req.fechaVencimiento()
        );
        lotsById.put(id, item);

        movements.add(new MovementRecord(
                UUID.randomUUID().toString().substring(0, 8),
                item.getCodigoLote(),
                MovementType.INGRESO,
                req.cantidad(),
                Instant.now(clock),
                "Ingreso inicial del producto " + item.getProducto()
        ));

        return toResponse(item);
    }

    public List<LotResponse> findAll(String producto) {
        LocalDate hoy = LocalDate.now(clock);
        return lotsById.values().stream()
                .peek(lot -> lot.marcarVencidoSiAplica(hoy))
                .filter(lot -> producto == null || producto.isBlank() || lot.getProducto().equalsIgnoreCase(producto.trim()))
                .sorted(Comparator.comparing(LotItem::getFechaVencimiento))
                .map(this::toResponse)
                .toList();
    }

    public Optional<LotResponse> findById(String id) {
        LocalDate hoy = LocalDate.now(clock);
        return Optional.ofNullable(lotsById.get(id))
                .map(lot -> {
                    lot.marcarVencidoSiAplica(hoy);
                    return toResponse(lot);
                });
    }

    public DispatchResultResponse dispatchFefo(FefoDispatchRequest req) {
        LocalDate hoy = LocalDate.now(clock);
        List<LotItem> candidatos = lotsById.values().stream()
                .peek(lot -> lot.marcarVencidoSiAplica(hoy))
                .filter(lot -> lot.getProducto().equalsIgnoreCase(req.producto().trim()))
                .filter(lot -> lot.getEstado() == LotStatus.DISPONIBLE && lot.getCantidadDisponible() > 0)
                .filter(lot -> !lot.getFechaVencimiento().isBefore(hoy))
                .sorted(Comparator.comparing(LotItem::getFechaVencimiento))
                .toList();

        int disponibleTotal = candidatos.stream().mapToInt(LotItem::getCantidadDisponible).sum();
        if (disponibleTotal < req.cantidadSolicitada()) {
            throw new IllegalStateException(
                    "Stock FEFO insuficiente para '" + req.producto() + "'. Solicitado: "
                            + req.cantidadSolicitada() + ", disponible vigente: " + disponibleTotal
            );
        }

        int restantePorDespachar = req.cantidadSolicitada();
        List<LotConsumption> consumos = new ArrayList<>();

        for (LotItem lote : candidatos) {
            if (restantePorDespachar == 0) break;
            int tomar = Math.min(lote.getCantidadDisponible(), restantePorDespachar);
            lote.descontar(tomar);
            restantePorDespachar -= tomar;

            consumos.add(new LotConsumption(
                    lote.getCodigoLote(),
                    lote.getFechaVencimiento(),
                    tomar,
                    lote.getCantidadDisponible()
            ));

            movements.add(new MovementRecord(
                    UUID.randomUUID().toString().substring(0, 8),
                    lote.getCodigoLote(),
                    MovementType.DESPACHO_FEFO,
                    tomar,
                    Instant.now(clock),
                    "Despacho FEFO para producto " + lote.getProducto()
            ));
        }

        int despachado = req.cantidadSolicitada() - restantePorDespachar;
        return new DispatchResultResponse(req.producto().trim(), req.cantidadSolicitada(), despachado, consumos);
    }

    public List<MovementRecord> traceByLotCode(String codigoLote) {
        return movements.stream()
                .filter(m -> m.codigoLote().equalsIgnoreCase(codigoLote.trim()))
                .toList();
    }

    private LotResponse toResponse(LotItem lot) {
        return new LotResponse(
                lot.getId(),
                lot.getCodigoLote(),
                lot.getProducto(),
                lot.getCantidadDisponible(),
                lot.getFechaVencimiento(),
                lot.getEstado()
        );
    }
}