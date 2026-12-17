package com.uteq.sgcf.dto;

import com.uteq.sgcf.model.MovimientoInventario;
import java.time.LocalDateTime;

public class MovimientoResponse {

    private Long id;
    private String codigoMovimiento;
    private String codigoProducto;
    private String nombreProducto;
    private String tipoMovimiento;
    private Integer cantidad;
    private Double costoUnitario;
    private Double valorTotal;
    private LocalDateTime fechaMovimiento;
    private String observacion;

    public MovimientoResponse() {
    }

    public MovimientoResponse(Long id, String codigoMovimiento, String codigoProducto,
                              String nombreProducto, String tipoMovimiento, Integer cantidad,
                              Double costoUnitario, Double valorTotal,
                              LocalDateTime fechaMovimiento, String observacion) {
        this.id = id;
        this.codigoMovimiento = codigoMovimiento;
        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        this.tipoMovimiento = tipoMovimiento;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
        this.valorTotal = valorTotal;
        this.fechaMovimiento = fechaMovimiento;
        this.observacion = observacion;
    }

    public static MovimientoResponse desde(MovimientoInventario m) {
        double total = (m.getCantidad() != null && m.getCostoUnitario() != null)
                ? Math.round((m.getCantidad() * m.getCostoUnitario()) * 100.0) / 100.0
                : 0.0;
        return new MovimientoResponse(
                m.getId(),
                m.getCodigoMovimiento(),
                m.getCodigoProducto(),
                m.getNombreProducto(),
                m.getTipoMovimiento(),
                m.getCantidad(),
                m.getCostoUnitario(),
                total,
                m.getFechaMovimiento(),
                m.getObservacion()
        );
    }

    public Long getId() {
        return id;
    }

    public String getCodigoMovimiento() {
        return codigoMovimiento;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public Double getCostoUnitario() {
        return costoUnitario;
    }

    public Double getValorTotal() {
        return valorTotal;
    }

    public LocalDateTime getFechaMovimiento() {
        return fechaMovimiento;
    }

    public String getObservacion() {
        return observacion;
    }
}