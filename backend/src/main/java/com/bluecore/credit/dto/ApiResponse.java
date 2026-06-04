package com.bluecore.credit.dto;

import java.util.List;

public record ApiResponse<T>(T body, Status status) {

    public record Status(String code) {}

    public record CuerpoError(String mensaje, List<ErrorCampo> errores) {}

    public record ErrorCampo(String campo, String mensaje) {}

    public static <T> ApiResponse<T> exito(T body) {
        return new ApiResponse<>(body, new Status("EXITO"));
    }

    public static ApiResponse<CuerpoError> error(String code, String mensaje) {
        return new ApiResponse<>(new CuerpoError(mensaje, null), new Status(code));
    }

    public static ApiResponse<CuerpoError> error(String code, String mensaje, List<ErrorCampo> errores) {
        return new ApiResponse<>(new CuerpoError(mensaje, errores), new Status(code));
    }
}
