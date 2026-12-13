package com.example.buseta.data.local.entity;

/**
 * Estados de pago persistidos en Room como cadenas constantes
 * para mantener legibilidad en SQL y evitar fragilidad de ordinales.
 */
public final class EstadoPago {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String PAGADO = "PAGADO";

    private EstadoPago() {
    }
}
