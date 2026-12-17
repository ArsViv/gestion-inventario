package com.inventario.model;

import java.time.LocalDate;

public class LotItem {
    private final String id;
    private final String codigoLote;
    private final String producto;
    private int cantidadDisponible;
    private final LocalDate fechaVencimiento;
    private LotStatus estado;

    public LotItem(String id, String codigoLote, String producto, int cantidadDisponible, LocalDate fechaVencimiento) {
        this.id = id;
        this.codigoLote = codigoLote;
        this.producto = producto;
        this.cantidadDisponible = cantidadDisponible;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = cantidadDisponible > 0 ? LotStatus.DISPONIBLE : LotStatus.AGOTADO;
    }

    public String getId() { return id; }
    public String getCodigoLote() { return codigoLote; }
    public String getProducto() { return producto; }
    public int getCantidadDisponible() { return cantidadDisponible; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public LotStatus getEstado() { return estado; }

    public void descontar(int cantidad) {
        if (cantidad <= 0 || cantidad > this.cantidadDisponible) {
            throw new IllegalArgumentException("Cantidad inválida para descontar del lote " + codigoLote);
        }
        this.cantidadDisponible -= cantidad;
        if (this.cantidadDisponible == 0) {
            this.estado = LotStatus.AGOTADO;
        }
    }

    public void marcarVencidoSiAplica(LocalDate referencia) {
        if (this.estado == LotStatus.DISPONIBLE && this.fechaVencimiento.isBefore(referencia)) {
            this.estado = LotStatus.VENCIDO;
        }
    }
}