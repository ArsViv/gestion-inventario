package com.inventario.model;

import java.time.Instant;

public record MovementRecord(
        String id,
        String codigoLote,
        MovementType tipo,
        int cantidad,
        Instant fechaHora,
        String detalle
) {}