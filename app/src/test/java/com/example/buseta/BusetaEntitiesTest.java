package com.example.buseta;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.buseta.data.local.BusetaDatabase;
import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.EstadoPago;
import com.example.buseta.data.local.entity.MetodoPago;
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.data.local.entity.Turno;
import com.example.buseta.ui.buseta.SeatMapCell;

import org.junit.Test;

import java.util.List;

public class BusetaEntitiesTest {

    @Test
    public void crearPuestosIniciales_creaAsientosSecuencialesLibres() {
        List<Puesto> puestos = BusetaDatabase.crearPuestosIniciales(1L, 15);
        assertEquals(15, puestos.size());
        assertEquals(1, puestos.get(0).numeroPuesto);
        assertEquals(15, puestos.get(14).numeroPuesto);

        for (Puesto puesto : puestos) {
            assertFalse(puesto.ocupado);
            assertFalse(puesto.estaPagado());
            assertFalse(puesto.estaPorPagar());
            assertFalse(puesto.tieneMaleta());
        }
    }

    @Test
    public void turno_etiquetaCompletaFormateaRutaYHora() {
        Turno turno = new Turno("Ocaña - El Carmen", "2:00 PM", 15, 18000L);
        assertEquals("Ocaña - El Carmen • 2:00 PM", turno.getEtiquetaCompleta());
    }

    @Test
    public void encomienda_detectaEstadoPagado() {
        Encomienda pagada = new Encomienda(
                1L,
                "Caja pequeña",
                "María Pérez",
                "3001234567",
                "Carlos",
                "El Parque",
                10000L,
                EstadoPago.PAGADO,
                MetodoPago.EFECTIVO
        );
        Encomienda contraEntrega = new Encomienda(
                1L,
                "Sobre",
                "Luis Gómez",
                "3007654321",
                "",
                "La Y",
                8000L,
                EstadoPago.PENDIENTE,
                MetodoPago.NINGUNO
        );

        assertTrue(pagada.estaPagada());
        assertFalse(contraEntrega.estaPagada());
        assertFalse(pagada.entregada);
    }

    @Test
    public void seatMapCell_buildGridMantieneFilasDe7SpansPara15Puestos() {
        List<Puesto> puestos = BusetaDatabase.crearPuestosIniciales(1L, 15);
        List<SeatMapCell> cells = SeatMapCell.buildGrid(puestos);

        // Cabina (3 celdas) + 5 filas x 4 celdas (2 izq + pasillo + 1 der) = 23 celdas
        assertEquals(23, cells.size());

        int totalSpans = 0;
        int seatCount = 0;
        for (SeatMapCell cell : cells) {
            totalSpans += cell.getSpanSize();
            if (cell.getType() == SeatMapCell.TYPE_SEAT) {
                seatCount++;
            }
        }
        assertEquals(15, seatCount);
        assertEquals(0, totalSpans % SeatMapCell.TOTAL_GRID_SPANS);
    }

    @Test
    public void seatMapCell_acortarNombreFormateaCorrectamente() {
        assertEquals("Carlos M.", SeatMapCell.acortarNombre("Carlos Alberto Mendoza"));
        assertEquals("Ana", SeatMapCell.acortarNombre("  Ana  "));
        assertEquals("", SeatMapCell.acortarNombre("   "));
    }
}
