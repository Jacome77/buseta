package com.example.buseta.core.util;

import androidx.annotation.NonNull;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Formatea valores monetarios en pesos colombianos sin decimales (ej. "$18.000").
 * Reutiliza {@link DecimalFormat} por hilo para evitar asignaciones repetidas al hacer scroll.
 */
public final class CurrencyFormatter {

    private static final ThreadLocal<DecimalFormat> COP_FORMATTER = ThreadLocal.withInitial(() -> {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("es-CO"));
        symbols.setGroupingSeparator('.');
        return new DecimalFormat("#,###", symbols);
    });

    private CurrencyFormatter() {
    }

    @NonNull
    public static String formatCop(long amount) {
        DecimalFormat formatter = COP_FORMATTER.get();
        if (formatter == null) {
            return "$" + amount;
        }
        if (amount < 0) {
            return "-$" + formatter.format(Math.abs(amount));
        }
        return "$" + formatter.format(amount);
    }
}
