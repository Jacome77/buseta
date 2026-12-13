package com.example.buseta.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.buseta.data.local.dao.EncomiendaDao;
import com.example.buseta.data.local.dao.PuestoDao;
import com.example.buseta.data.local.dao.TurnoDao;
import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.data.local.entity.Turno;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Base de datos local Room 100% offline para la gestión de Buseta.
 * Incluye un ExecutorService dedicado para operaciones fuera del hilo principal
 * y precarga de turnos iniciales con sus puestos disponibles.
 */
@Database(
        entities = {Turno.class, Puesto.class, Encomienda.class},
        version = 1,
        exportSchema = false
)
public abstract class BusetaDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "buseta_offline.db";
    private static final int NUMBER_OF_THREADS = 2;

    public static final ExecutorService DATABASE_WRITE_EXECUTOR =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    private static volatile BusetaDatabase INSTANCE;

    public abstract TurnoDao turnoDao();

    public abstract PuestoDao puestoDao();

    public abstract EncomiendaDao encomiendaDao();

    @NonNull
    public static BusetaDatabase getInstance(@NonNull Context context) {
        if (INSTANCE == null) {
            synchronized (BusetaDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    BusetaDatabase.class,
                                    DATABASE_NAME
                            )
                            .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                            .addCallback(SEED_CALLBACK)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback SEED_CALLBACK = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            DATABASE_WRITE_EXECUTOR.execute(() -> {
                BusetaDatabase database = INSTANCE;
                if (database == null) {
                    return;
                }
                TurnoDao turnoDao = database.turnoDao();
                PuestoDao puestoDao = database.puestoDao();

                if (turnoDao.contarTurnos() > 0) {
                    return;
                }

                long turno1Id = turnoDao.insertar(
                        new Turno("Ocaña - El Carmen", "2:00 PM", 15, 18000L)
                );
                puestoDao.insertarTodos(crearPuestosIniciales(turno1Id, 15));

                long turno2Id = turnoDao.insertar(
                        new Turno("El Carmen - Ocaña", "4:30 PM", 15, 18000L)
                );
                puestoDao.insertarTodos(crearPuestosIniciales(turno2Id, 15));
            });
        }
    };

    @NonNull
    public static List<Puesto> crearPuestosIniciales(long turnoId, int totalPuestos) {
        List<Puesto> puestos = new ArrayList<>(totalPuestos);
        for (int numero = 1; numero <= totalPuestos; numero++) {
            puestos.add(Puesto.crearLibre(turnoId, numero));
        }
        return puestos;
    }
}
