package com.example.buseta.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.buseta.data.local.BusetaDatabase;
import com.example.buseta.data.local.dao.EncomiendaDao;
import com.example.buseta.data.local.dao.PuestoDao;
import com.example.buseta.data.local.dao.TurnoDao;
import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.data.local.entity.Turno;
import com.example.buseta.data.local.model.ResumenEncomiendas;
import com.example.buseta.data.local.model.ResumenPuestos;

import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Repositorio único que abstrae los DAOs de Room y garantiza que todas las escrituras
 * y lecturas síncronas se ejecuten fuera del hilo principal.
 */
public final class BusetaRepository {

    public interface ManifiestoDataCallback {
        void onLoaded(
                @NonNull Turno turno,
                @NonNull List<Puesto> puestos,
                @NonNull List<Encomienda> encomiendas
        );
    }

    public interface TurnoCreadoCallback {
        void onCreated(long turnoId);
    }

    private final TurnoDao turnoDao;
    private final PuestoDao puestoDao;
    private final EncomiendaDao encomiendaDao;
    private final ExecutorService executor;

    public BusetaRepository(@NonNull Context context) {
        BusetaDatabase database = BusetaDatabase.getInstance(context);
        this.turnoDao = database.turnoDao();
        this.puestoDao = database.puestoDao();
        this.encomiendaDao = database.encomiendaDao();
        this.executor = BusetaDatabase.DATABASE_WRITE_EXECUTOR;
    }

    // ---- Turnos ----

    @NonNull
    public LiveData<List<Turno>> observarTurnos() {
        return turnoDao.observarTodos();
    }

    @NonNull
    public LiveData<Turno> observarTurno(long turnoId) {
        return turnoDao.observarPorId(turnoId);
    }

    public void crearTurnoConPuestos(@NonNull Turno nuevoTurno, @NonNull TurnoCreadoCallback callback) {
        executor.execute(() -> {
            long turnoId = turnoDao.insertar(nuevoTurno);
            List<Puesto> puestos = BusetaDatabase.crearPuestosIniciales(turnoId, nuevoTurno.totalPuestos);
            puestoDao.insertarTodos(puestos);
            callback.onCreated(turnoId);
        });
    }

    public void eliminarTurno(long turnoId) {
        executor.execute(() -> turnoDao.eliminarPorId(turnoId));
    }

    // ---- Puestos ----

    @NonNull
    public LiveData<List<Puesto>> observarPuestosPorTurno(long turnoId) {
        return puestoDao.observarPorTurno(turnoId);
    }

    @NonNull
    public LiveData<ResumenPuestos> observarResumenPuestos(long turnoId) {
        return puestoDao.observarResumenPorTurno(turnoId);
    }

    public void guardarPuesto(@NonNull Puesto puesto) {
        puesto.actualizadoEn = System.currentTimeMillis();
        executor.execute(() -> puestoDao.actualizar(puesto));
    }

    public void cobrarPuestoYa(long puestoId, @NonNull String metodoPago) {
        long ahora = System.currentTimeMillis();
        executor.execute(() -> puestoDao.marcarComoPagado(puestoId, metodoPago, ahora));
    }

    public void liberarPuesto(long puestoId) {
        long ahora = System.currentTimeMillis();
        executor.execute(() -> puestoDao.liberarPuesto(puestoId, ahora));
    }

    // ---- Encomiendas ----

    @NonNull
    public LiveData<List<Encomienda>> observarEncomiendasPorTurno(long turnoId) {
        return encomiendaDao.observarPorTurno(turnoId);
    }

    @NonNull
    public LiveData<List<Encomienda>> observarEncomiendasPorEstadoPago(
            long turnoId,
            @NonNull String estadoPago
    ) {
        return encomiendaDao.observarPorTurnoYEstadoPago(turnoId, estadoPago);
    }

    @NonNull
    public LiveData<ResumenEncomiendas> observarResumenEncomiendas(long turnoId) {
        return encomiendaDao.observarResumenPorTurno(turnoId);
    }

    public void registrarEncomienda(@NonNull Encomienda encomienda) {
        executor.execute(() -> encomiendaDao.insertar(encomienda));
    }

    public void actualizarEncomienda(@NonNull Encomienda encomienda) {
        executor.execute(() -> encomiendaDao.actualizar(encomienda));
    }

    public void cobrarEncomienda(long encomiendaId, @NonNull String metodoPago) {
        executor.execute(() -> encomiendaDao.marcarComoCobrada(encomiendaId, metodoPago));
    }

    public void marcarEncomiendaEntregada(long encomiendaId, boolean entregada) {
        executor.execute(() -> encomiendaDao.marcarComoEntregada(encomiendaId, entregada));
    }

    public void eliminarEncomienda(@NonNull Encomienda encomienda) {
        executor.execute(() -> encomiendaDao.eliminar(encomienda));
    }

    // ---- Manifiesto (lectura consistente en segundo plano para WhatsApp en Fase 4) ----

    public void cargarDatosManifiesto(long turnoId, @NonNull ManifiestoDataCallback callback) {
        executor.execute(() -> {
            Turno turno = turnoDao.obtenerPorIdSync(turnoId);
            if (turno == null) {
                return;
            }
            List<Puesto> puestos = puestoDao.obtenerPorTurnoSync(turnoId);
            List<Encomienda> encomiendas = encomiendaDao.obtenerPorTurnoSync(turnoId);
            callback.onLoaded(turno, puestos, encomiendas);
        });
    }
}
