package com.example.buseta.ui.buseta;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.buseta.data.local.entity.Puesto;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Representa una celda inmutable en la cuadrícula de 7 columnas del mapa visual de la buseta:
 * [Izq 1 (2)] [Izq 2 (2)] [Pasillo (1)] [Der (2)] = 7 spans por fila.
 */
public final class SeatMapCell {

    public static final int TYPE_DRIVER = 0;
    public static final int TYPE_DOOR = 1;
    public static final int TYPE_AISLE = 2;
    public static final int TYPE_SEAT = 3;
    public static final int TYPE_EMPTY = 4;

    public static final int TOTAL_GRID_SPANS = 7;

    private final long stableId;
    private final int type;
    private final int spanSize;
    @Nullable
    private final Puesto puesto;

    private SeatMapCell(long stableId, int type, int spanSize, @Nullable Puesto puesto) {
        this.stableId = stableId;
        this.type = type;
        this.spanSize = spanSize;
        this.puesto = puesto;
    }

    public long getStableId() {
        return stableId;
    }

    public int getType() {
        return type;
    }

    public int getSpanSize() {
        return spanSize;
    }

    @Nullable
    public Puesto getPuesto() {
        return puesto;
    }

    public boolean hasSameContent(@NonNull SeatMapCell other) {
        if (this.type != other.type || this.spanSize != other.spanSize) {
            return false;
        }
        if (this.puesto == null || other.puesto == null) {
            return this.puesto == other.puesto;
        }
        Puesto a = this.puesto;
        Puesto b = other.puesto;
        return a.id == b.id
                && a.turnoId == b.turnoId
                && a.numeroPuesto == b.numeroPuesto
                && a.ocupado == b.ocupado
                && a.cantidadMaletas == b.cantidadMaletas
                && a.valorPasaje == b.valorPasaje
                && Objects.equals(a.nombrePasajero, b.nombrePasajero)
                && Objects.equals(a.telefonoPasajero, b.telefonoPasajero)
                && Objects.equals(a.puntoRecogida, b.puntoRecogida)
                && Objects.equals(a.estadoPago, b.estadoPago)
                && Objects.equals(a.metodoPago, b.metodoPago);
    }

    /**
     * Construye las filas del mapa (cabina de conductor + pasillo + filas de 3 puestos).
     * Funciona para cualquier cantidad configurable de puestos (ej. 12, 15, 19).
     */
    @NonNull
    public static List<SeatMapCell> buildGrid(@NonNull List<Puesto> puestos) {
        int rowCount = (puestos.size() + 2) / 3;
        List<SeatMapCell> cells = new ArrayList<>(3 + (rowCount * 4));

        // Fila superior: cabina (Conductor | Pasillo | Puerta)
        cells.add(new SeatMapCell(-1L, TYPE_DRIVER, 4, null));
        cells.add(new SeatMapCell(-2L, TYPE_AISLE, 1, null));
        cells.add(new SeatMapCell(-3L, TYPE_DOOR, 2, null));

        // Filas de pasajeros: 2 asientos izquierda + pasillo + 1 asiento derecha
        for (int i = 0, row = 0; i < puestos.size(); i += 3, row++) {
            Puesto left1 = puestos.get(i);
            cells.add(new SeatMapCell(seatId(left1), TYPE_SEAT, 2, left1));

            if (i + 1 < puestos.size()) {
                Puesto left2 = puestos.get(i + 1);
                cells.add(new SeatMapCell(seatId(left2), TYPE_SEAT, 2, left2));
            } else {
                cells.add(new SeatMapCell(-1000L - i, TYPE_EMPTY, 2, null));
            }

            cells.add(new SeatMapCell(-100L - row, TYPE_AISLE, 1, null));

            if (i + 2 < puestos.size()) {
                Puesto right = puestos.get(i + 2);
                cells.add(new SeatMapCell(seatId(right), TYPE_SEAT, 2, right));
            } else {
                cells.add(new SeatMapCell(-2000L - i, TYPE_EMPTY, 2, null));
            }
        }

        return cells;
    }

    private static long seatId(@NonNull Puesto puesto) {
        return puesto.id > 0 ? puesto.id : (100000L + puesto.numeroPuesto);
    }

    /**
     * Formatea el nombre para que quepa claramente dentro de la tarjeta del asiento.
     * Ej: "Carlos Alberto Mendoza" -> "Carlos M."
     */
    @NonNull
    public static String acortarNombre(@NonNull String nombreCompleto) {
        String limpio = nombreCompleto.trim();
        if (limpio.isEmpty()) {
            return "";
        }
        int primerEspacio = limpio.indexOf(' ');
        if (primerEspacio < 0) {
            return limpio;
        }
        int ultimoEspacio = limpio.lastIndexOf(' ');
        String primerNombre = limpio.substring(0, primerEspacio);
        char inicialApellido = Character.toUpperCase(limpio.charAt(ultimoEspacio + 1));
        return primerNombre + " " + inicialApellido + ".";
    }
}
