package com.uteq.sgcf.service;

import com.uteq.sgcf.dto.MovimientoRequest;
import com.uteq.sgcf.dto.MovimientoResponse;
import com.uteq.sgcf.exception.RecursoDuplicadoException;
import com.uteq.sgcf.exception.RecursoNoEncontradoException;
import com.uteq.sgcf.exception.ReglaNegocioException;
import com.uteq.sgcf.model.MovimientoInventario;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service // Spring administra una instancia compartida (singleton por defecto).
public class MovimientoServiceImpl implements MovimientoService {

    // LinkedHashMap es una variante de HashMap con orden de inserción.
    // Los registros y el contador desaparecen al reiniciar la aplicación.
    private final Map<Long, MovimientoInventario> movimientos = new LinkedHashMap<>();
    private long siguienteId = 1L;

    public MovimientoServiceImpl() {
        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        MovimientoInventario m1 = new MovimientoInventario(
                siguienteId++,
                "MOV-2026-001",
                "PROD-101",
                "Laptop Dell Inspiron 15",
                "ENTRADA",
                25,
                650.00,
                LocalDateTime.now().minusHours(2),
                "Compra inicial a proveedor tecnológico"
        );
        MovimientoInventario m2 = new MovimientoInventario(
                siguienteId++,
                "MOV-2026-002",
                "PROD-102",
                "Monitor LG UltraGear 24\"",
                "SALIDA",
                4,
                210.50,
                LocalDateTime.now().minusHours(1),
                "Despacho por Factura #001-0045"
        );
        movimientos.put(m1.getId(), m1);
        movimientos.put(m2.getId(), m2);
    }

    @Override
    public synchronized List<MovimientoResponse> listar() {
        return movimientos.values()
                .stream()
                .map(MovimientoResponse::desde)
                .toList();
    }

    @Override
    public synchronized MovimientoResponse obtenerPorId(Long id) {
        MovimientoInventario movimiento = movimientos.get(id);
        if (movimiento == null) {
            throw new RecursoNoEncontradoException("No existe un movimiento de inventario con ID: " + id);
        }
        return MovimientoResponse.desde(movimiento);
    }

    @Override
    public synchronized MovimientoResponse registrar(MovimientoRequest request) {
        validarDatosNegocio(request);

        String codigoNormalizado = request.getCodigoMovimiento().trim().toUpperCase();
        boolean existeCodigo = movimientos.values().stream()
                .anyMatch(m -> m.getCodigoMovimiento().equalsIgnoreCase(codigoNormalizado));

        if (existeCodigo) {
            throw new RecursoDuplicadoException(
                    "Ya existe un movimiento registrado con el código: " + codigoNormalizado);
        }

        MovimientoInventario nuevo = new MovimientoInventario(
                siguienteId++,
                codigoNormalizado,
                request.getCodigoProducto().trim().toUpperCase(),
                request.getNombreProducto().trim(),
                request.getTipoMovimiento().trim().toUpperCase(),
                request.getCantidad(),
                request.getCostoUnitario(),
                LocalDateTime.now(),
                request.getObservacion() != null ? request.getObservacion().trim() : "Sin observación"
        );

        movimientos.put(nuevo.getId(), nuevo);
        return MovimientoResponse.desde(nuevo);
    }

    @Override
    public synchronized MovimientoResponse actualizar(Long id, MovimientoRequest request) {
        MovimientoInventario existente = movimientos.get(id);
        if (existente == null) {
            throw new RecursoNoEncontradoException("No se puede actualizar; no existe movimiento con ID: " + id);
        }

        validarDatosNegocio(request);

        String codigoNormalizado = request.getCodigoMovimiento().trim().toUpperCase();
        boolean duplicadoEnOtro = movimientos.values().stream()
                .anyMatch(m -> !m.getId().equals(id)
                        && m.getCodigoMovimiento().equalsIgnoreCase(codigoNormalizado));

        if (duplicadoEnOtro) {
            throw new RecursoDuplicadoException(
                    "Otro registro ya utiliza el código de movimiento: " + codigoNormalizado);
        }

        existente.setCodigoMovimiento(codigoNormalizado);
        existente.setCodigoProducto(request.getCodigoProducto().trim().toUpperCase());
        existente.setNombreProducto(request.getNombreProducto().trim());
        existente.setTipoMovimiento(request.getTipoMovimiento().trim().toUpperCase());
        existente.setCantidad(request.getCantidad());
        existente.setCostoUnitario(request.getCostoUnitario());
        existente.setObservacion(request.getObservacion() != null ? request.getObservacion().trim() : "Sin observación");

        return MovimientoResponse.desde(existente);
    }

    @Override
    public synchronized void eliminar(Long id) {
        if (!movimientos.containsKey(id)) {
            throw new RecursoNoEncontradoException("No se puede eliminar; no existe movimiento con ID: " + id);
        }
        movimientos.remove(id);
    }

    private void validarDatosNegocio(MovimientoRequest req) {
        if (req == null) {
            throw new ReglaNegocioException("El cuerpo de la solicitud no puede estar vacío.");
        }
        if (req.getCodigoMovimiento() == null || req.getCodigoMovimiento().isBlank()) {
            throw new ReglaNegocioException("El código de movimiento es obligatorio.");
        }
        if (req.getCodigoProducto() == null || req.getCodigoProducto().isBlank()) {
            throw new ReglaNegocioException("El código del producto es obligatorio.");
        }
        if (req.getNombreProducto() == null || req.getNombreProducto().isBlank()) {
            throw new ReglaNegocioException("El nombre del producto es obligatorio.");
        }
        if (req.getTipoMovimiento() == null ||
                (!req.getTipoMovimiento().trim().equalsIgnoreCase("ENTRADA")
                        && !req.getTipoMovimiento().trim().equalsIgnoreCase("SALIDA"))) {
            throw new ReglaNegocioException("El tipo de movimiento debe ser 'ENTRADA' o 'SALIDA'.");
        }
        if (req.getCantidad() == null || req.getCantidad() <= 0) {
            throw new ReglaNegocioException("La cantidad del movimiento debe ser mayor a 0.");
        }
        if (req.getTipoMovimiento().trim().equalsIgnoreCase("SALIDA") && req.getCantidad() > 500) {
            throw new ReglaNegocioException("Regla de negocio: una salida individual de inventario no puede superar las 500 unidades.");
        }
        if (req.getCostoUnitario() == null || req.getCostoUnitario() <= 0) {
            throw new ReglaNegocioException("El costo unitario debe ser mayor a 0.");
        }
    }
}