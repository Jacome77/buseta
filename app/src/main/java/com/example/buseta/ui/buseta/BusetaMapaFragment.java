package com.example.buseta.ui.buseta;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.databinding.FragmentBusetaMapaBinding;
import com.example.buseta.ui.main.BusetaSharedViewModel;

/**
 * Pestaña 1 ("Buseta"): mapa visual interactivo de los puestos del vehículo.
 */
public class BusetaMapaFragment extends Fragment {

    private static final String TAG_PUESTO_SHEET = "PuestoBottomSheet";

    private FragmentBusetaMapaBinding binding;
    private BusetaSharedViewModel sharedViewModel;
    private SeatMapAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentBusetaMapaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sharedViewModel = new ViewModelProvider(requireActivity()).get(BusetaSharedViewModel.class);

        setupRecyclerView();
        observePuestos();
    }

    private void setupRecyclerView() {
        adapter = new SeatMapAdapter(this::abrirFormularioPuesto);

        GridLayoutManager layoutManager =
                new GridLayoutManager(requireContext(), SeatMapCell.TOTAL_GRID_SPANS);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return adapter.getSpanSize(position);
            }
        });

        binding.rvSeatMap.setHasFixedSize(true);
        binding.rvSeatMap.setLayoutManager(layoutManager);
        binding.rvSeatMap.setAdapter(adapter);
        RecyclerView.ItemAnimator animator = binding.rvSeatMap.getItemAnimator();
        if (animator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);
        }
    }

    private void observePuestos() {
        sharedViewModel.getPuestosActuales().observe(getViewLifecycleOwner(), puestos -> {
            if (puestos != null) {
                adapter.submitPuestos(puestos);
            }
        });
    }

    private void abrirFormularioPuesto(@NonNull Puesto puesto) {
        if (getParentFragmentManager().findFragmentByTag(TAG_PUESTO_SHEET) != null) {
            return;
        }
        long tarifaBase = sharedViewModel.getTarifaBaseActual();
        PuestoBottomSheetDialogFragment sheet =
                PuestoBottomSheetDialogFragment.newInstance(puesto, tarifaBase);
        sheet.show(getParentFragmentManager(), TAG_PUESTO_SHEET);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
