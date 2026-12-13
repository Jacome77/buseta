package com.example.buseta.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.buseta.data.local.entity.Turno;

import java.util.List;

@Dao
public interface TurnoDao {

    @Query("SELECT * FROM turnos ORDER BY id ASC")
    LiveData<List<Turno>> observarTodos();

    @Query("SELECT * FROM turnos WHERE id = :turnoId LIMIT 1")
    LiveData<Turno> observarPorId(long turnoId);

    @Query("SELECT * FROM turnos WHERE id = :turnoId LIMIT 1")
    Turno obtenerPorIdSync(long turnoId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertar(Turno turno);

    @Query("DELETE FROM turnos WHERE id = :turnoId")
    void eliminarPorId(long turnoId);

    @Query("SELECT COUNT(*) FROM turnos")
    int contarTurnos();
}
