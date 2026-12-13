package com.example.buseta.ui.encomiendas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.example.buseta.R;
import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.MetodoPago;
import com.example.buseta.databinding.FragmentEncomiendasBinding;
import com.example.buseta.ui.main.BusetaSharedViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Pestaña 2 ("Encomiendas"): listado con filtros rápidos, registro vía BottomSheet
 * y acciones rápidas para cobrar o marcar entrega.
 */
public class EncomiendasFragment extends Fragment {

    private static final String TAG_ENCOMIENDA_SHEET = "EncomiendaBottomSheet";

    private FragmentEncomiendasBinding binding;
    private BusetaSharedViewModel sharedViewModel;
    private EncomiendaAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentEncomiendasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sharedViewModel = new ViewModelProvider(requireActivity()).get(BusetaSharedViewModel.class);

        setupRecyclerView();
        setupFilters();
        setupFab();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new EncomiendaAdapter(new EncomiendaAdapter.EncomiendaActionListener() {
            @Override
            public void onCardClick(@NonNull Encomienda encomienda) {
                abrirEditarEncomienda(encomienda);
            }

            @Override
            public void onMarkCollectedClick(@NonNull Encomienda encomienda) {
                mostrarDialogoCobro(encomienda);
            }

            @Override
            public void onToggleDeliveredClick(@NonNull Encomienda encomienda) {
                sharedViewModel.marcarEncomiendaEntregada(encomienda.id, !encomienda.entregada);
                Toast.makeText(
                        requireContext(),
                        R.string.toast_encomienda_delivered,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        binding.rvEncomiendas.setHasFixedSize(true);
        binding.rvEncomiendas.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvEncomiendas.setAdapter(adapter);
        RecyclerView.ItemAnimator animator = binding.rvEncomiendas.getItemAnimator();
        if (animator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);
        }
    }

    private void setupFilters() {
        BusetaSharedViewModel.FiltroEncomienda filtroActual = sharedViewModel.getFiltroEncomienda().getValue();
        if (filtroActual == BusetaSharedViewModel.FiltroEncomienda.POR_COBRAR) {
            binding.chipFilterPending.setChecked(true);
        } else if (filtroActual == BusetaSharedViewModel.FiltroEncomienda.PAGADAS) {
            binding.chipFilterPaid.setChecked(true);
        } else {
            binding.chipFilterAll.setChecked(true);
        }

        binding.chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipFilterPending)) {
                sharedViewModel.setFiltroEncomienda(BusetaSharedViewModel.FiltroEncomienda.POR_COBRAR);
            } else if (checkedIds.contains(R.id.chipFilterPaid)) {
                sharedViewModel.setFiltroEncomienda(BusetaSharedViewModel.FiltroEncomienda.PAGADAS);
            } else {
                sharedViewModel.setFiltroEncomienda(BusetaSharedViewModel.FiltroEncomienda.TODAS);
            }
        });
    }

    private void setupFab() {
        binding.fabNewEncomienda.setOnClickListener(v -> {
            Long turnoId = sharedViewModel.getTurnoSeleccionadoId().getValue();
            if (turnoId == null) {
                return;
            }
            if (getParentFragmentManager().findFragmentByTag(TAG_ENCOMIENDA_SHEET) != null) {
                return;
            }
            EncomiendaBottomSheetDialogFragment.newInstanceCreate(turnoId)
                    .show(getParentFragmentManager(), TAG_ENCOMIENDA_SHEET);
        });
    }

    private void observeData() {
        sharedViewModel.getEncomiendasFiltradas().observe(getViewLifecycleOwner(), lista -> {
            if (binding == null) return;
            if (lista == null || lista.isEmpty()) {
                adapter.submitList(java.util.Collections.emptyList());
                BusetaSharedViewModel.FiltroEncomienda filtro =
                        sharedViewModel.getFiltroEncomienda().getValue();
                binding.tvEmptyEncomiendas.setText(
                        filtro == BusetaSharedViewModel.FiltroEncomienda.TODAS
                                ? R.string.empty_encomiendas_all
                                : R.string.empty_encomiendas_filtered
                );
                binding.tvEmptyEncomiendas.setVisibility(View.VISIBLE);
            } else {
                adapter.submitList(lista);
                binding.tvEmptyEncomiendas.setVisibility(View.GONE);
            }
        });
    }

    private void abrirEditarEncomienda(@NonNull Encomienda encomienda) {
        if (getParentFragmentManager().findFragmentByTag(TAG_ENCOMIENDA_SHEET) != null) {
            return;
        }
        EncomiendaBottomSheetDialogFragment.newInstanceEdit(encomienda)
                .show(getParentFragmentManager(), TAG_ENCOMIENDA_SHEET);
    }

    private void mostrarDialogoCobro(@NonNull Encomienda encomienda) {
        String[] metodos = new String[]{
                getString(R.string.method_cash),
                getString(R.string.method_transfer)
        };
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_encomienda_charge_title)
                .setItems(metodos, (dialog, which) -> {
                    String metodo = which == 1 ? MetodoPago.TRANSFERENCIA : MetodoPago.EFECTIVO;
                    sharedViewModel.cobrarEncomienda(encomienda.id, metodo);
                    Toast.makeText(
                            requireContext(),
                            R.string.toast_encomienda_charged,
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
