package com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(name = "RegisterCustomerRequest", description = "Datos para registrar un cliente (RF-01)")
public record RegisterCustomerRequest(
        @Schema(description = "Tipo de documento", example = "CC", allowableValues = {"CC", "CE", "PA"})
        @NotBlank(message = "El tipo de documento es obligatorio")
        String documentType,

        @Schema(description = "Número de documento; se aceptan puntos y guiones", example = "1020304750")
        @NotBlank(message = "El número de documento es obligatorio")
        @Size(max = 20, message = "El número de documento no debe superar {max} caracteres")
        String documentNumber,

        @Schema(description = "Nombres", example = "Laura Marcela")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 60, message = "El nombre debe tener entre {min} y {max} caracteres")
        String firstName,

        @Schema(description = "Apellidos", example = "Gómez Rincón")
        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 60, message = "El apellido debe tener entre {min} y {max} caracteres")
        String lastName,

        @Schema(description = "Correo electrónico", example = "laura.gomez@example.com", format = "email")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El formato del correo no es válido")
        @Size(max = 254, message = "El correo no debe superar {max} caracteres")
        String email,

        @Schema(description = "Celular (3XX) o fijo (60X) de Colombia, con o sin +57", example = "+57 300 123 4567")
        @NotBlank(message = "El teléfono es obligatorio")
        String phone,

        @Schema(description = "Ingreso mensual en COP", example = "5000000")
        @NotNull(message = "El ingreso mensual es obligatorio")
        @Positive(message = "El ingreso mensual debe ser mayor que cero")
        BigDecimal monthlyIncome) {
}
