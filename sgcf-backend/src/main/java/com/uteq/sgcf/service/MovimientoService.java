package com.uteq.sgcf.service;

import com.uteq.sgcf.dto.MovimientoRequest;
import com.uteq.sgcf.dto.MovimientoResponse;

import java.util.List;

public interface MovimientoService {

    List<MovimientoResponse> listar();

    MovimientoResponse obtenerPorId(Long id);

    MovimientoResponse registrar(MovimientoRequest request);

    MovimientoResponse actualizar(Long id, MovimientoRequest request);

    void eliminar(Long id);
}