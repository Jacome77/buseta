package com.example.buseta.ui.main;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.buseta.core.util.ManifiestoFormatter;
import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.EstadoPago;
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.data.local.entity.Turno;
import com.example.buseta.data.local.model.ResumenEncomiendas;
import com.example.buseta.data.local.model.ResumenPuestos;
import com.example.buseta.data.repository.BusetaRepository;

import java.util.Collections;
import java.util.List;

/**
 * ViewModel compartido entre el encabezado fijo de MainActivity y las 3 pestañas
 * (Buseta, Encomiendas y Caja). Mantiene el turno activo y expone los datos en tiempo real.
 */
public final class BusetaSharedViewModel extends AndroidViewModel {

    public enum FiltroEncomienda {
        TODAS,
        POR_COBRAR,
        PAGADAS
    }

    public interface ManifiestoCallback {
        void onReady(@NonNull String textoManifiesto);
    }

    private final BusetaRepository repository;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final LiveData<List<Turno>> turnos;
    private final MutableLiveData<Long> turnoSeleccionadoId = new MutableLiveData<>();
    private final MutableLiveData<FiltroEncomienda> filtroEncomienda =
            new MutableLiveData<>(FiltroEncomienda.TODAS);

    private final MediatorLiveData<Turno> turnoActual = new MediatorLiveData<>();
    private final MediatorLiveData<List<Puesto>> puestosActuales = new MediatorLiveData<>();
    private final MediatorLiveData<List<Encomienda>> encomiendasFiltradas = new MediatorLiveData<>();
    private final MediatorLiveData<ResumenPuestos> resumenPuestos = new MediatorLiveData<>();
    private final MediatorLiveData<ResumenEncomiendas> resumenEncomiendas = new MediatorLiveData<>();

    @Nullable
    private LiveData<Turno> sourceTurnoActual;
    @Nullable
    private LiveData<List<Puesto>> sourcePuestos;
    @Nullable
    private LiveData<List<Encomienda>> sourceEncomiendas;
    @Nullable
    private LiveData<ResumenPuestos> sourceResumenPuestos;
    @Nullable
    private LiveData<ResumenEncomiendas> sourceResumenEncomiendas;

    public BusetaSharedViewModel(@NonNull Application application) {
        super(application);
        this.repository = new BusetaRepository(application);
        this.turnos = repository.observarTurnos();

        puestosActuales.setValue(Collections.emptyList());
        encomiendasFiltradas.setValue(Collections.emptyList());

        // Mantiene siempre seleccionado un turno válido (al iniciar o tras eliminar el actual).
        turnoActual.addSource(turnos, lista -> {
            if (lista == null || lista.isEmpty()) {
                if (turnoSeleccionadoId.getValue() != null) {
                    turnoSeleccionadoId.setValue(null);
                }
                return;
            }
            Long actualId = turnoSeleccionadoId.getValue();
            boolean existeActual = false;
            if (actualId != null) {
                for (Turno t : lista) {
                    if (t.id == actualId) {
                        existeActual = true;
                        break;
                    }
                }
            }
            if (!existeActual) {
                seleccionarTurno(lista.get(0).id);
            }
        });

        turnoActual.addSource(turnoSeleccionadoId, this::conectarTurnoActual);
        puestosActuales.addSource(turnoSeleccionadoId, this::conectarPuestos);
        resumenPuestos.addSource(turnoSeleccionadoId, this::conectarResumenPuestos);
        resumenEncomiendas.addSource(turnoSeleccionadoId, this::conectarResumenEncomiendas);

        encomiendasFiltradas.addSource(turnoSeleccionadoId, id -> reconectarEncomiendas());
        encomiendasFiltradas.addSource(filtroEncomienda, filtro -> reconectarEncomiendas());
    }

    private void conectarTurnoActual(@Nullable Long turnoId) {
        if (sourceTurnoActual != null) {
            turnoActual.removeSource(sourceTurnoActual);
        }
        if (turnoId == null) {
            turnoActual.setValue(null);
            return;
        }
        sourceTurnoActual = repository.observarTurno(turnoId);
        turnoActual.addSource(sourceTurnoActual, turnoActual::setValue);
    }

    private void conectarPuestos(@Nullable Long turnoId) {
        if (sourcePuestos != null) {
            puestosActuales.removeSource(sourcePuestos);
        }
        if (turnoId == null) {
            puestosActuales.setValue(Collections.emptyList());
            return;
        }
        sourcePuestos = repository.observarPuestosPorTurno(turnoId);
        puestosActuales.addSource(sourcePuestos, puestosActuales::setValue);
    }

    private void reconectarEncomiendas() {
        if (sourceEncomiendas != null) {
            encomiendasFiltradas.removeSource(sourceEncomiendas);
            sourceEncomiendas = null;
        }
        Long turnoId = turnoSeleccionadoId.getValue();
        if (turnoId == null) {
            encomiendasFiltradas.setValue(Collections.emptyList());
            return;
        }
        FiltroEncomienda filtro = filtroEncomienda.getValue();
        if (filtro == FiltroEncomienda.POR_COBRAR) {
            sourceEncomiendas = repository.observarEncomiendasPorEstadoPago(turnoId, EstadoPago.PENDIENTE);
        } else if (filtro == FiltroEncomienda.PAGADAS) {
            sourceEncomiendas = repository.observarEncomiendasPorEstadoPago(turnoId, EstadoPago.PAGADO);
        } else {
            sourceEncomiendas = repository.observarEncomiendasPorTurno(turnoId);
        }
        encomiendasFiltradas.addSource(sourceEncomiendas, encomiendasFiltradas::setValue);
    }

    private void conectarResumenPuestos(@Nullable Long turnoId) {
        if (sourceResumenPuestos != null) {
            resumenPuestos.removeSource(sourceResumenPuestos);
        }
        if (turnoId == null) {
            resumenPuestos.setValue(null);
            return;
        }
        sourceResumenPuestos = repository.observarResumenPuestos(turnoId);
        resumenPuestos.addSource(sourceResumenPuestos, resumenPuestos::setValue);
    }

    private void conectarResumenEncomiendas(@Nullable Long turnoId) {
        if (sourceResumenEncomiendas != null) {
            resumenEncomiendas.removeSource(sourceResumenEncomiendas);
        }
        if (turnoId == null) {
            resumenEncomiendas.setValue(null);
            return;
        }
        sourceResumenEncomiendas = repository.observarResumenEncomiendas(turnoId);
        resumenEncomiendas.addSource(sourceResumenEncomiendas, resumenEncomiendas::setValue);
    }

    // ---- Observables ----

    @NonNull
    public LiveData<List<Turno>> getTurnos() {
        return turnos;
    }

    @NonNull
    public LiveData<Long> getTurnoSeleccionadoId() {
        return turnoSeleccionadoId;
    }

    @NonNull
    public LiveData<Turno> getTurnoActual() {
        return turnoActual;
    }

    @NonNull
    public LiveData<List<Puesto>> getPuestosActuales() {
        return puestosActuales;
    }

    @NonNull
    public LiveData<List<Encomienda>> getEncomiendasFiltradas() {
        return encomiendasFiltradas;
    }

    @NonNull
    public LiveData<FiltroEncomienda> getFiltroEncomienda() {
        return filtroEncomienda;
    }

    @NonNull
    public LiveData<ResumenPuestos> getResumenPuestos() {
        return resumenPuestos;
    }

    @NonNull
    public LiveData<ResumenEncomiendas> getResumenEncomiendas() {
        return resumenEncomiendas;
    }

    public long getTarifaBaseActual() {
        Turno actual = turnoActual.getValue();
        return actual != null ? actual.tarifaBasePasaje : 18000L;
    }

    // ---- Acciones de Turnos ----

    public void seleccionarTurno(long turnoId) {
        Long actual = turnoSeleccionadoId.getValue();
        if (actual != null && actual == turnoId) {
            return;
        }
        turnoSeleccionadoId.setValue(turnoId);
    }

    public void crearTurno(
            @NonNull String ruta,
            @NonNull String horaSalida,
            int totalPuestos,
            long tarifaBase
    ) {
        int capacidad = Math.max(4, Math.min(45, totalPuestos));
        long tarifa = Math.max(0L, tarifaBase);
        Turno nuevoTurno = new Turno(ruta.trim(), horaSalida.trim(), capacidad, tarifa);
        repository.crearTurnoConPuestos(nuevoTurno, turnoSeleccionadoId::postValue);
    }

    public void eliminarTurno(long turnoId) {
        repository.eliminarTurno(turnoId);
    }

    // ---- Acciones de Puestos ----

    public void guardarPuesto(@NonNull Puesto puesto) {
        repository.guardarPuesto(puesto);
    }

    public void cobrarPuestoYa(long puestoId, @NonNull String metodoPago) {
        repository.cobrarPuestoYa(puestoId, metodoPago);
    }

    public void liberarPuesto(long puestoId) {
        repository.liberarPuesto(puestoId);
    }

    // ---- Acciones de Encomiendas ----

    public void setFiltroEncomienda(@NonNull FiltroEncomienda nuevoFiltro) {
        if (filtroEncomienda.getValue() != nuevoFiltro) {
            filtroEncomienda.setValue(nuevoFiltro);
        }
    }

    public void registrarEncomienda(@NonNull Encomienda encomienda) {
        repository.registrarEncomienda(encomienda);
    }

    public void actualizarEncomienda(@NonNull Encomienda encomienda) {
        repository.actualizarEncomienda(encomienda);
    }

    public void cobrarEncomienda(long encomiendaId, @NonNull String metodoPago) {
        repository.cobrarEncomienda(encomiendaId, metodoPago);
    }

    public void marcarEncomiendaEntregada(long encomiendaId, boolean entregada) {
        repository.marcarEncomiendaEntregada(encomiendaId, entregada);
    }

    public void eliminarEncomienda(@NonNull Encomienda encomienda) {
        repository.eliminarEncomienda(encomienda);
    }

    // ---- Manifiesto WhatsApp ----

    public void generarManifiestoActual(@NonNull ManifiestoCallback callback) {
        Long turnoId = turnoSeleccionadoId.getValue();
        if (turnoId == null) {
            return;
        }
        repository.cargarDatosManifiesto(turnoId, (turno, puestos, encomiendas) -> {
            String texto = ManifiestoFormatter.construirManifiesto(turno, puestos, encomiendas);
            mainHandler.post(() -> callback.onReady(texto));
        });
    }
}
