package com.example.buseta.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Representa un turno o despacho de viaje (ej. "Ocaña - El Carmen • 2:00 PM").
 * Permite configurar el número de puestos y aislar pasajeros, encomiendas y caja por viaje.
 */
@Entity(tableName = "turnos")
public class Turno {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "ruta")
    public String ruta;

    @NonNull
    @ColumnInfo(name = "hora_salida")
    public String horaSalida;

    @ColumnInfo(name = "total_puestos")
    public int totalPuestos;

    @ColumnInfo(name = "tarifa_base_pasaje")
    public long tarifaBasePasaje;

    @ColumnInfo(name = "creado_en")
    public long creadoEn;

    public Turno(
            long id,
            @NonNull String ruta,
            @NonNull String horaSalida,
            int totalPuestos,
            long tarifaBasePasaje,
            long creadoEn
    ) {
        this.id = id;
        this.ruta = ruta;
        this.horaSalida = horaSalida;
        this.totalPuestos = totalPuestos;
        this.tarifaBasePasaje = tarifaBasePasaje;
        this.creadoEn = creadoEn;
    }

    @Ignore
    public Turno(
            @NonNull String ruta,
            @NonNull String horaSalida,
            int totalPuestos,
            long tarifaBasePasaje
    ) {
        this(0L, ruta, horaSalida, totalPuestos, tarifaBasePasaje, System.currentTimeMillis());
    }

    @NonNull
    public String getEtiquetaCompleta() {
        return ruta + " • " + horaSalida;
    }
}
