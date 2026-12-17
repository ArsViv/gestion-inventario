package com.inventario.dto;

import com.inventario.model.LotStatus;
import com.inventario.model.MovementRecord;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class LotDtos {

    public record CreateLotRequest(
            @NotBlank String codigoLote,
            @NotBlank String producto,
            @Min(1) int cantidad,
            @NotNull LocalDate fechaVencimiento
    ) {}

    public record FefoDispatchRequest(
            @NotBlank String producto,
            @Min(1) int cantidadSolicitada
    ) {}

    public record LotResponse(
            String id,
            String codigoLote,
            String producto,
            int cantidadDisponible,
            LocalDate fechaVencimiento,
            LotStatus estado
    ) {}

    public record DispatchResultResponse(
            String producto,
            int cantidadSolicitada,
            int cantidadDespachada,
            List<LotConsumption> consumos
    ) {}

    public record LotConsumption(
            String codigoLote,
            LocalDate fechaVencimiento,
            int cantidadTomada,
            int restanteEnLote
    ) {}

    public record TraceabilityResponse(
            String codigoLote,
            List<MovementRecord> movimientos
    ) {}
}