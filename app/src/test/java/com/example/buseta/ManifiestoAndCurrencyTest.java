package com.example.buseta;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.buseta.core.util.CurrencyFormatter;
import com.example.buseta.core.util.ManifiestoFormatter;
import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.EstadoPago;
import com.example.buseta.data.local.entity.MetodoPago;
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.data.local.entity.Turno;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class ManifiestoAndCurrencyTest {

    @Test
    public void currencyFormatter_formateaPesosColombianos() {
        assertEquals("$0", CurrencyFormatter.formatCop(0L));
        assertEquals("$18.000", CurrencyFormatter.formatCop(18000L));
        assertEquals("$1.250.000", CurrencyFormatter.formatCop(1250000L));
    }

    @Test
    public void manifiestoFormatter_calculaTotalesYListaCompleta() {
        Turno turno = new Turno(1L, "Ocaña - El Carmen", "2:00 PM", 15, 18000L, 0L);

        Puesto p1 = new Puesto(
                1L, 1L, 1, true, "Carlos Mendoza", "3001112222", "Terminal", 2,
                EstadoPago.PAGADO, MetodoPago.EFECTIVO, 18000L, 0L
        );
        Puesto p2 = new Puesto(
                2L, 1L, 2, true, "Ana Ruiz", "", "La Y", 0,
                EstadoPago.PENDIENTE, MetodoPago.NINGUNO, 18000L, 0L
        );
        Puesto p3 = Puesto.crearLibre(1L, 3);

        Encomienda e1 = new Encomienda(
                1L, 1L, "Caja repuestos", "María Pérez", "3109998888", "Taller",
                "El Parque", 12000L, EstadoPago.PAGADO, MetodoPago.TRANSFERENCIA, false, 0L
        );
        Encomienda e2 = new Encomienda(
                2L, 1L, "Sobre documentos", "Luis Gómez", "", "",
                "Hospital", 8000L, EstadoPago.PENDIENTE, MetodoPago.NINGUNO, true, 0L
        );

        List<Puesto> puestos = Arrays.asList(p1, p2, p3);
        List<Encomienda> encomiendas = Arrays.asList(e1, e2);

        String manifiesto = ManifiestoFormatter.construirManifiesto(turno, puestos, encomiendas);

        assertTrue(manifiesto.contains("Ocaña - El Carmen • 2:00 PM"));
        assertTrue(manifiesto.contains("Ocupación: 2/15 puestos | Maletas en bodega: 2"));
        assertTrue(manifiesto.contains("#1 Carlos Mendoza | Terminal | 2 maletas | PAGADO (Efectivo) $18.000"));
        assertTrue(manifiesto.contains("#2 Ana Ruiz | La Y | POR COBRAR $18.000"));
        assertTrue(manifiesto.contains("1. Caja repuestos -> Para: María Pérez (3109998888) | Entrega: El Parque | PAGADO (Transf.) $12.000"));
        assertTrue(manifiesto.contains("2. Sobre documentos -> Para: Luis Gómez | Entrega: Hospital | COBRAR $8.000 [ENTREGADA]"));
        assertTrue(manifiesto.contains("Efectivo: $18.000"));
        assertTrue(manifiesto.contains("Transferencia: $12.000"));
        assertTrue(manifiesto.contains("Total recaudado: $30.000"));
        assertTrue(manifiesto.contains("Pendiente por cobrar en ruta: $26.000"));
    }
}
