package com.bluecore.credit.dto;

import com.bluecore.credit.model.CreditStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangeStatusRequest(

        @NotNull(message = "El nuevo estado es obligatorio")
        CreditStatus estado,

        @Size(max = 500, message = "El comentario no puede superar los 500 caracteres")
        String comentario
) {
}
