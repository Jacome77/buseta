package com.example.buseta.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad Room que representa una encomienda o paquete transportado en un turno.
 */
@Entity(
        tableName = "encomiendas",
        foreignKeys = @ForeignKey(
                entity = Turno.class,
                parentColumns = "id",
                childColumns = "turno_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index(value = {"turno_id"})
        }
)
public class Encomienda {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "turno_id")
    public long turnoId;

    @NonNull
    @ColumnInfo(name = "descripcion")
    public String descripcion;

    @NonNull
    @ColumnInfo(name = "destinatario_nombre")
    public String destinatarioNombre;

    @NonNull
    @ColumnInfo(name = "destinatario_telefono")
    public String destinatarioTelefono;

    @NonNull
    @ColumnInfo(name = "remitente_nombre")
    public String remitenteNombre;

    @NonNull
    @ColumnInfo(name = "lugar_entrega")
    public String lugarEntrega;

    @ColumnInfo(name = "valor_flete")
    public long valorFlete;

    @NonNull
    @ColumnInfo(name = "estado_pago")
    public String estadoPago;

    @NonNull
    @ColumnInfo(name = "metodo_pago")
    public String metodoPago;

    @ColumnInfo(name = "entregada")
    public boolean entregada;

    @ColumnInfo(name = "creada_en")
    public long creadaEn;

    public Encomienda(
            long id,
            long turnoId,
            @NonNull String descripcion,
            @NonNull String destinatarioNombre,
            @NonNull String destinatarioTelefono,
            @NonNull String remitenteNombre,
            @NonNull String lugarEntrega,
            long valorFlete,
            @NonNull String estadoPago,
            @NonNull String metodoPago,
            boolean entregada,
            long creadaEn
    ) {
        this.id = id;
        this.turnoId = turnoId;
        this.descripcion = descripcion;
        this.destinatarioNombre = destinatarioNombre;
        this.destinatarioTelefono = destinatarioTelefono;
        this.remitenteNombre = remitenteNombre;
        this.lugarEntrega = lugarEntrega;
        this.valorFlete = valorFlete;
        this.estadoPago = estadoPago;
        this.metodoPago = metodoPago;
        this.entregada = entregada;
        this.creadaEn = creadaEn;
    }

    @Ignore
    public Encomienda(
            long turnoId,
            @NonNull String descripcion,
            @NonNull String destinatarioNombre,
            @NonNull String destinatarioTelefono,
            @NonNull String remitenteNombre,
            @NonNull String lugarEntrega,
            long valorFlete,
            @NonNull String estadoPago,
            @NonNull String metodoPago
    ) {
        this(
                0L,
                turnoId,
                descripcion,
                destinatarioNombre,
                destinatarioTelefono,
                remitenteNombre,
                lugarEntrega,
                valorFlete,
                estadoPago,
                metodoPago,
                false,
                System.currentTimeMillis()
        );
    }

    public boolean estaPagada() {
        return EstadoPago.PAGADO.equals(estadoPago);
    }
}
