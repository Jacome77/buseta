package com.example.buseta.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad Room que representa un asiento específico de la buseta dentro de un turno.
 */
@Entity(
        tableName = "puestos",
        foreignKeys = @ForeignKey(
                entity = Turno.class,
                parentColumns = "id",
                childColumns = "turno_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index(value = {"turno_id", "numero_puesto"}, unique = true)
        }
)
public class Puesto {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "turno_id")
    public long turnoId;

    @ColumnInfo(name = "numero_puesto")
    public int numeroPuesto;

    @ColumnInfo(name = "ocupado")
    public boolean ocupado;

    @NonNull
    @ColumnInfo(name = "nombre_pasajero")
    public String nombrePasajero;

    @NonNull
    @ColumnInfo(name = "telefono_pasajero")
    public String telefonoPasajero;

    @NonNull
    @ColumnInfo(name = "punto_recogida")
    public String puntoRecogida;

    @ColumnInfo(name = "cantidad_maletas")
    public int cantidadMaletas;

    @NonNull
    @ColumnInfo(name = "estado_pago")
    public String estadoPago;

    @NonNull
    @ColumnInfo(name = "metodo_pago")
    public String metodoPago;

    @ColumnInfo(name = "valor_pasaje")
    public long valorPasaje;

    @ColumnInfo(name = "actualizado_en")
    public long actualizadoEn;

    public Puesto(
            long id,
            long turnoId,
            int numeroPuesto,
            boolean ocupado,
            @NonNull String nombrePasajero,
            @NonNull String telefonoPasajero,
            @NonNull String puntoRecogida,
            int cantidadMaletas,
            @NonNull String estadoPago,
            @NonNull String metodoPago,
            long valorPasaje,
            long actualizadoEn
    ) {
        this.id = id;
        this.turnoId = turnoId;
        this.numeroPuesto = numeroPuesto;
        this.ocupado = ocupado;
        this.nombrePasajero = nombrePasajero;
        this.telefonoPasajero = telefonoPasajero;
        this.puntoRecogida = puntoRecogida;
        this.cantidadMaletas = cantidadMaletas;
        this.estadoPago = estadoPago;
        this.metodoPago = metodoPago;
        this.valorPasaje = valorPasaje;
        this.actualizadoEn = actualizadoEn;
    }

    @Ignore
    @NonNull
    public static Puesto crearLibre(long turnoId, int numeroPuesto) {
        return new Puesto(
                0L,
                turnoId,
                numeroPuesto,
                false,
                "",
                "",
                "",
                0,
                EstadoPago.PENDIENTE,
                MetodoPago.NINGUNO,
                0L,
                System.currentTimeMillis()
        );
    }

    public boolean estaPagado() {
        return ocupado && EstadoPago.PAGADO.equals(estadoPago);
    }

    public boolean estaPorPagar() {
        return ocupado && EstadoPago.PENDIENTE.equals(estadoPago);
    }

    public boolean tieneMaleta() {
        return ocupado && cantidadMaletas > 0;
    }
}
