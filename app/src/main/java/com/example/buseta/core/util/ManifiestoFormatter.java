package com.example.buseta.core.util;

import androidx.annotation.NonNull;

import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.MetodoPago;
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.data.local.entity.Turno;

import java.util.List;

/**
 * Construye el manifiesto de viaje en texto plano listo para compartir por WhatsApp
 * mediante {@code Intent.ACTION_SEND}.
 */
public final class ManifiestoFormatter {

    private ManifiestoFormatter() {
    }

    @NonNull
    public static String construirManifiesto(
            @NonNull Turno turno,
            @NonNull List<Puesto> puestos,
            @NonNull List<Encomienda> encomiendas
    ) {
        int ocupados = 0;
        int pasajerosPagados = 0;
        int pasajerosPendientes = 0;
        int totalMaletas = 0;

        long efectivo = 0L;
        long transferencia = 0L;
        long pendiente = 0L;

        StringBuilder sbPasajeros = new StringBuilder();
        for (Puesto p : puestos) {
            if (!p.ocupado) {
                continue;
            }
            ocupados++;
            totalMaletas += Math.max(0, p.cantidadMaletas);

            String estadoTexto;
            if (p.estaPagado()) {
                pasajerosPagados++;
                if (MetodoPago.TRANSFERENCIA.equals(p.metodoPago)) {
                    transferencia += p.valorPasaje;
                    estadoTexto = "PAGADO (Transf.)";
                } else {
                    efectivo += p.valorPasaje;
                    estadoTexto = "PAGADO (Efectivo)";
                }
            } else {
                pasajerosPendientes++;
                pendiente += p.valorPasaje;
                estadoTexto = "POR COBRAR";
            }

            sbPasajeros.append("- #").append(p.numeroPuesto)
                    .append(" ").append(p.nombrePasajero);

            if (!p.puntoRecogida.trim().isEmpty()) {
                sbPasajeros.append(" | ").append(p.puntoRecogida.trim());
            }
            if (p.cantidadMaletas > 0) {
                sbPasajeros.append(" | ").append(p.cantidadMaletas)
                        .append(p.cantidadMaletas == 1 ? " maleta" : " maletas");
            }
            sbPasajeros.append(" | ").append(estadoTexto)
                    .append(" ").append(CurrencyFormatter.formatCop(p.valorPasaje))
                    .append("\n");
        }

        int encPagadas = 0;
        int encPendientes = 0;
        StringBuilder sbEncomiendas = new StringBuilder();
        for (int i = 0; i < encomiendas.size(); i++) {
            Encomienda e = encomiendas.get(i);
            String estadoTexto;
            if (e.estaPagada()) {
                encPagadas++;
                if (MetodoPago.TRANSFERENCIA.equals(e.metodoPago)) {
                    transferencia += e.valorFlete;
                    estadoTexto = "PAGADO (Transf.)";
                } else {
                    efectivo += e.valorFlete;
                    estadoTexto = "PAGADO (Efectivo)";
                }
            } else {
                encPendientes++;
                pendiente += e.valorFlete;
                estadoTexto = "COBRAR";
            }

            sbEncomiendas.append(i + 1).append(". ")
                    .append(e.descripcion)
                    .append(" -> Para: ").append(e.destinatarioNombre);
            if (!e.destinatarioTelefono.trim().isEmpty()) {
                sbEncomiendas.append(" (").append(e.destinatarioTelefono.trim()).append(")");
            }
            if (!e.lugarEntrega.trim().isEmpty()) {
                sbEncomiendas.append(" | Entrega: ").append(e.lugarEntrega.trim());
            }
            sbEncomiendas.append(" | ").append(estadoTexto)
                    .append(" ").append(CurrencyFormatter.formatCop(e.valorFlete));
            if (e.entregada) {
                sbEncomiendas.append(" [ENTREGADA]");
            }
            sbEncomiendas.append("\n");
        }

        long totalRecaudado = efectivo + transferencia;

        StringBuilder out = new StringBuilder();
        out.append("MANIFIESTO DE VIAJE - BUSETA\n");
        out.append("Turno: ").append(turno.getEtiquetaCompleta()).append("\n");
        out.append("Ocupación: ").append(ocupados).append("/").append(turno.totalPuestos)
                .append(" puestos | Maletas en bodega: ").append(totalMaletas).append("\n");
        out.append("------------------------------\n");

        out.append("PASAJEROS (").append(ocupados)
                .append(": ").append(pasajerosPagados).append(" pagados, ")
                .append(pasajerosPendientes).append(" por cobrar)\n");
        if (ocupados == 0) {
            out.append("(Sin pasajeros registrados)\n");
        } else {
            out.append(sbPasajeros);
        }

        out.append("\nENCOMIENDAS (").append(encomiendas.size())
                .append(": ").append(encPagadas).append(" pagadas, ")
                .append(encPendientes).append(" contra entrega)\n");
        if (encomiendas.isEmpty()) {
            out.append("(Sin encomiendas registradas)\n");
        } else {
            out.append(sbEncomiendas);
        }

        out.append("\n------------------------------\n");
        out.append("RESUMEN DE CAJA\n");
        out.append("Efectivo: ").append(CurrencyFormatter.formatCop(efectivo)).append("\n");
        out.append("Transferencia: ").append(CurrencyFormatter.formatCop(transferencia)).append("\n");
        out.append("Total recaudado: ").append(CurrencyFormatter.formatCop(totalRecaudado)).append("\n");
        out.append("Pendiente por cobrar en ruta: ").append(CurrencyFormatter.formatCop(pendiente));

        return out.toString();
    }
}
