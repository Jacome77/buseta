package com.example.buseta.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.buseta.data.local.entity.EstadoPago;
import com.example.buseta.data.local.entity.MetodoPago;
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.data.local.model.ResumenPuestos;

import java.util.List;

@Dao
public interface PuestoDao {

    @Query("SELECT * FROM puestos WHERE turno_id = :turnoId ORDER BY numero_puesto ASC")
    LiveData<List<Puesto>> observarPorTurno(long turnoId);

    @Query("SELECT * FROM puestos WHERE turno_id = :turnoId ORDER BY numero_puesto ASC")
    List<Puesto> obtenerPorTurnoSync(long turnoId);

    @Query("SELECT "
            + "COUNT(*) AS totalPuestos, "
            + "COALESCE(SUM(CASE WHEN ocupado = 1 THEN 1 ELSE 0 END), 0) AS ocupados, "
            + "COALESCE(SUM(CASE WHEN ocupado = 1 AND estado_pago = '" + EstadoPago.PAGADO + "' THEN 1 ELSE 0 END), 0) AS pagados, "
            + "COALESCE(SUM(CASE WHEN ocupado = 1 AND estado_pago = '" + EstadoPago.PENDIENTE + "' THEN 1 ELSE 0 END), 0) AS porCobrar, "
            + "COALESCE(SUM(CASE WHEN ocupado = 1 THEN cantidad_maletas ELSE 0 END), 0) AS totalMaletas, "
            + "COALESCE(SUM(CASE WHEN ocupado = 1 AND estado_pago = '" + EstadoPago.PAGADO + "' AND metodo_pago = '" + MetodoPago.EFECTIVO + "' THEN valor_pasaje ELSE 0 END), 0) AS recaudadoEfectivo, "
            + "COALESCE(SUM(CASE WHEN ocupado = 1 AND estado_pago = '" + EstadoPago.PAGADO + "' AND metodo_pago = '" + MetodoPago.TRANSFERENCIA + "' THEN valor_pasaje ELSE 0 END), 0) AS recaudadoTransferencia, "
            + "COALESCE(SUM(CASE WHEN ocupado = 1 AND estado_pago = '" + EstadoPago.PENDIENTE + "' THEN valor_pasaje ELSE 0 END), 0) AS pendienteCobro "
            + "FROM puestos WHERE turno_id = :turnoId")
    LiveData<ResumenPuestos> observarResumenPorTurno(long turnoId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertarTodos(List<Puesto> puestos);

    @Update
    void actualizar(Puesto puesto);

    @Query("UPDATE puestos SET "
            + "estado_pago = '" + EstadoPago.PAGADO + "', "
            + "metodo_pago = :metodoPago, "
            + "actualizado_en = :timestamp "
            + "WHERE id = :puestoId AND ocupado = 1")
    void marcarComoPagado(long puestoId, String metodoPago, long timestamp);

    @Query("UPDATE puestos SET "
            + "ocupado = 0, "
            + "nombre_pasajero = '', "
            + "telefono_pasajero = '', "
            + "punto_recogida = '', "
            + "cantidad_maletas = 0, "
            + "estado_pago = '" + EstadoPago.PENDIENTE + "', "
            + "metodo_pago = '" + MetodoPago.NINGUNO + "', "
            + "valor_pasaje = 0, "
            + "actualizado_en = :timestamp "
            + "WHERE id = :puestoId")
    void liberarPuesto(long puestoId, long timestamp);
}
