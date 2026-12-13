package com.example.buseta.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.EstadoPago;
import com.example.buseta.data.local.entity.MetodoPago;
import com.example.buseta.data.local.model.ResumenEncomiendas;

import java.util.List;

@Dao
public interface EncomiendaDao {

    @Query("SELECT * FROM encomiendas WHERE turno_id = :turnoId ORDER BY entregada ASC, creada_en DESC")
    LiveData<List<Encomienda>> observarPorTurno(long turnoId);

    @Query("SELECT * FROM encomiendas WHERE turno_id = :turnoId AND estado_pago = :estadoPago "
            + "ORDER BY entregada ASC, creada_en DESC")
    LiveData<List<Encomienda>> observarPorTurnoYEstadoPago(long turnoId, String estadoPago);

    @Query("SELECT * FROM encomiendas WHERE turno_id = :turnoId ORDER BY creada_en ASC")
    List<Encomienda> obtenerPorTurnoSync(long turnoId);

    @Query("SELECT "
            + "COUNT(*) AS totalEncomiendas, "
            + "COALESCE(SUM(CASE WHEN estado_pago = '" + EstadoPago.PAGADO + "' THEN 1 ELSE 0 END), 0) AS pagadas, "
            + "COALESCE(SUM(CASE WHEN estado_pago = '" + EstadoPago.PENDIENTE + "' THEN 1 ELSE 0 END), 0) AS porCobrar, "
            + "COALESCE(SUM(CASE WHEN entregada = 1 THEN 1 ELSE 0 END), 0) AS entregadas, "
            + "COALESCE(SUM(CASE WHEN estado_pago = '" + EstadoPago.PAGADO + "' AND metodo_pago = '" + MetodoPago.EFECTIVO + "' THEN valor_flete ELSE 0 END), 0) AS recaudadoEfectivo, "
            + "COALESCE(SUM(CASE WHEN estado_pago = '" + EstadoPago.PAGADO + "' AND metodo_pago = '" + MetodoPago.TRANSFERENCIA + "' THEN valor_flete ELSE 0 END), 0) AS recaudadoTransferencia, "
            + "COALESCE(SUM(CASE WHEN estado_pago = '" + EstadoPago.PENDIENTE + "' THEN valor_flete ELSE 0 END), 0) AS pendienteCobro "
            + "FROM encomiendas WHERE turno_id = :turnoId")
    LiveData<ResumenEncomiendas> observarResumenPorTurno(long turnoId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertar(Encomienda encomienda);

    @Update
    void actualizar(Encomienda encomienda);

    @Query("UPDATE encomiendas SET "
            + "estado_pago = '" + EstadoPago.PAGADO + "', "
            + "metodo_pago = :metodoPago "
            + "WHERE id = :encomiendaId")
    void marcarComoCobrada(long encomiendaId, String metodoPago);

    @Query("UPDATE encomiendas SET entregada = :entregada WHERE id = :encomiendaId")
    void marcarComoEntregada(long encomiendaId, boolean entregada);

    @Delete
    void eliminar(Encomienda encomienda);
}
