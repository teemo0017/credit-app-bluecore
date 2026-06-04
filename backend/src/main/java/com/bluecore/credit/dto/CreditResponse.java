package com.bluecore.credit.dto;

import com.bluecore.credit.model.CreditApplication;
import com.bluecore.credit.model.CreditStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record CreditResponse(
        Long id,
        String clienteNombre,
        String clienteIdentificacion,
        BigDecimal monto,
        Integer plazoMeses,
        BigDecimal tasaInteres,
        BigDecimal cuotaMensual,
        BigDecimal ingresoMensual,
        String proposito,
        CreditStatus estado,
        String comentario,
        Instant fechaCreacion,
        Instant fechaActualizacion
) {
    public static CreditResponse from(CreditApplication e) {
        return new CreditResponse(
                e.getId(),
                e.getCliente().getNombre(),
                e.getCliente().getIdentificacion(),
                e.getMonto(),
                e.getPlazoMeses(),
                e.getTasaInteres(),
                e.getCuotaMensual(),
                e.getIngresoMensual(),
                e.getProposito(),
                e.getEstado(),
                e.getComentario(),
                e.getFechaCreacion(),
                e.getFechaActualizacion()
        );
    }
}
