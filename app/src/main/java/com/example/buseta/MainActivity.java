package com.example.buseta;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.buseta.data.local.entity.Turno;
import com.example.buseta.databinding.ActivityMainBinding;
import com.example.buseta.databinding.DialogNuevoTurnoBinding;
import com.example.buseta.ui.buseta.BusetaMapaFragment;
import com.example.buseta.ui.caja.CajaFragment;
import com.example.buseta.ui.encomiendas.EncomiendasFragment;
import com.example.buseta.ui.main.BusetaSharedViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Actividad principal de Buseta con encabezado superior fijo (selector de turno + contadores)
 * y BottomNavigationView de 3 pestañas (Buseta, Encomiendas y Caja).
 */
public class MainActivity extends AppCompatActivity {

    private static final String STATE_SELECTED_TAB = "state_selected_tab";
    private static final String TAG_BUSETA = "tab_buseta";
    private static final String TAG_ENCOMIENDAS = "tab_encomiendas";
    private static final String TAG_CAJA = "tab_caja";

    private ActivityMainBinding binding;
    private BusetaSharedViewModel sharedViewModel;
    private final List<Turno> turnosDisponibles = new ArrayList<>();
    @IdRes
    private int selectedTabId = R.id.nav_buseta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        applyWindowInsets();

        sharedViewModel = new ViewModelProvider(this).get(BusetaSharedViewModel.class);

        if (savedInstanceState != null) {
            selectedTabId = savedInstanceState.getInt(STATE_SELECTED_TAB, R.id.nav_buseta);
        }

        setupHeader();
        setupBottomNavigation();
        observeHeaderState();

        if (savedInstanceState == null) {
            mostrarPestana(R.id.nav_buseta);
        } else {
            mostrarPestana(selectedTabId);
        }
    }

    private void applyWindowInsets() {
        final int basePaddingLeft = binding.layoutHeaderContent.getPaddingLeft();
        final int basePaddingTop = binding.layoutHeaderContent.getPaddingTop();
        final int basePaddingRight = binding.layoutHeaderContent.getPaddingRight();
        final int basePaddingBottom = binding.layoutHeaderContent.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets topInsets = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            Insets navInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            binding.layoutHeaderContent.setPadding(
                    basePaddingLeft + topInsets.left,
                    basePaddingTop + topInsets.top,
                    basePaddingRight + topInsets.right,
                    basePaddingBottom
            );
            binding.bottomNavigation.setPadding(0, 0, 0, navInsets.bottom);
            return insets;
        });
    }

    private void setupHeader() {
        binding.btnSelectTurno.setOnClickListener(v -> mostrarSelectorDeTurno());
        binding.btnNewTurno.setOnClickListener(v -> mostrarDialogoNuevoTurno());
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setSelectedItemId(selectedTabId);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId != selectedTabId) {
                mostrarPestana(itemId);
            }
            return true;
        });
    }

    private void observeHeaderState() {
        sharedViewModel.getTurnos().observe(this, lista -> {
            turnosDisponibles.clear();
            if (lista != null) {
                turnosDisponibles.addAll(lista);
            }
            if (turnosDisponibles.isEmpty() && binding != null) {
                binding.tvTurnoTitle.setText(R.string.header_no_turnos);
            }
        });

        sharedViewModel.getTurnoActual().observe(this, turno -> {
            if (binding == null) return;
            if (turno != null) {
                binding.tvTurnoTitle.setText(turno.getEtiquetaCompleta());
            } else {
                binding.tvTurnoTitle.setText(
                        turnosDisponibles.isEmpty()
                                ? R.string.header_no_turnos
                                : R.string.header_loading_turno
                );
            }
        });

        sharedViewModel.getResumenPuestos().observe(this, resumen -> {
            if (binding == null) return;
            if (resumen == null) {
                binding.tvHeaderCounters.setText(getString(R.string.header_counters_format, 0, 0, 0));
                return;
            }
            binding.tvHeaderCounters.setText(getString(
                    R.string.header_counters_format,
                    resumen.ocupados,
                    resumen.totalPuestos,
                    resumen.totalMaletas
            ));
        });
    }

    /**
     * Cambia entre pestañas usando show/hide con creación perezosa por tag para evitar
     * reinflar vistas y conservar el scroll al volver a cada pestaña.
     */
    private void mostrarPestana(@IdRes int tabId) {
        selectedTabId = tabId;
        String targetTag = tagParaPestana(tabId);
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction transaction = fm.beginTransaction();

        String[] allTags = new String[]{TAG_BUSETA, TAG_ENCOMIENDAS, TAG_CAJA};
        for (String tag : allTags) {
            Fragment existing = fm.findFragmentByTag(tag);
            if (existing != null && !tag.equals(targetTag) && !existing.isHidden()) {
                transaction.hide(existing);
            }
        }

        Fragment target = fm.findFragmentByTag(targetTag);
        if (target == null) {
            target = crearFragmentParaPestana(tabId);
            transaction.add(R.id.fragmentContainer, target, targetTag);
        } else {
            transaction.show(target);
        }

        transaction.commit();
    }

    @NonNull
    private static String tagParaPestana(@IdRes int tabId) {
        if (tabId == R.id.nav_encomiendas) {
            return TAG_ENCOMIENDAS;
        } else if (tabId == R.id.nav_caja) {
            return TAG_CAJA;
        }
        return TAG_BUSETA;
    }

    @NonNull
    private static Fragment crearFragmentParaPestana(@IdRes int tabId) {
        if (tabId == R.id.nav_encomiendas) {
            return new EncomiendasFragment();
        } else if (tabId == R.id.nav_caja) {
            return new CajaFragment();
        }
        return new BusetaMapaFragment();
    }

    private void mostrarSelectorDeTurno() {
        if (turnosDisponibles.isEmpty()) {
            mostrarDialogoNuevoTurno();
            return;
        }

        String[] etiquetas = new String[turnosDisponibles.size()];
        Long actualId = sharedViewModel.getTurnoSeleccionadoId().getValue();
        int checkedIndex = 0;

        for (int i = 0; i < turnosDisponibles.size(); i++) {
            Turno turno = turnosDisponibles.get(i);
            etiquetas[i] = turno.getEtiquetaCompleta() + " (" + turno.totalPuestos + " puestos)";
            if (actualId != null && turno.id == actualId) {
                checkedIndex = i;
            }
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_select_turno_title)
                .setSingleChoiceItems(etiquetas, checkedIndex, (dialog, which) -> {
                    sharedViewModel.seleccionarTurno(turnosDisponibles.get(which).id);
                    dialog.dismiss();
                })
                .setNeutralButton(R.string.action_new_turno, (dialog, which) -> mostrarDialogoNuevoTurno())
                .setNegativeButton(R.string.action_delete_turno, (dialog, which) -> mostrarSelectorEliminarTurno())
                .setPositiveButton(R.string.action_close, null)
                .show();
    }

    private void mostrarSelectorEliminarTurno() {
        if (turnosDisponibles.isEmpty()) {
            return;
        }
        if (turnosDisponibles.size() == 1) {
            confirmarEliminarTurno(turnosDisponibles.get(0));
            return;
        }

        List<Turno> copiaTurnos = new ArrayList<>(turnosDisponibles);
        String[] etiquetas = new String[copiaTurnos.size()];
        for (int i = 0; i < copiaTurnos.size(); i++) {
            Turno turno = copiaTurnos.get(i);
            etiquetas[i] = turno.getEtiquetaCompleta() + " (" + turno.totalPuestos + " puestos)";
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_pick_delete_turno_title)
                .setItems(etiquetas, (dialog, which) -> confirmarEliminarTurno(copiaTurnos.get(which)))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void confirmarEliminarTurno(@NonNull Turno turno) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_turno_confirm_title)
                .setMessage(getString(R.string.dialog_delete_turno_confirm_message, turno.getEtiquetaCompleta()))
                .setPositiveButton(R.string.action_delete_turno, (dialog, which) -> {
                    sharedViewModel.eliminarTurno(turno.id);
                    Toast.makeText(this, R.string.toast_turno_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void mostrarDialogoNuevoTurno() {
        DialogNuevoTurnoBinding dialogBinding =
                DialogNuevoTurnoBinding.inflate(LayoutInflater.from(this));

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_new_turno_title)
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.action_create, (dialog, which) -> {
                    String ruta = textoDe(dialogBinding.etTurnoRuta);
                    String hora = textoDe(dialogBinding.etTurnoHora);
                    int puestos = parseIntSeguro(textoDe(dialogBinding.etTurnoPuestos), 15);
                    long tarifa = parseLongSeguro(textoDe(dialogBinding.etTurnoTarifa), 18000L);

                    if (ruta.isEmpty()) {
                        ruta = "Ocaña - El Carmen";
                    }
                    if (hora.isEmpty()) {
                        hora = "6:00 PM";
                    }
                    sharedViewModel.crearTurno(ruta, hora, puestos, tarifa);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    @NonNull
    private static String textoDe(@NonNull android.widget.EditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private static int parseIntSeguro(@NonNull String valor, int defecto) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    private static long parseLongSeguro(@NonNull String valor, long defecto) {
        try {
            return Long.parseLong(valor);
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SELECTED_TAB, selectedTabId);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
