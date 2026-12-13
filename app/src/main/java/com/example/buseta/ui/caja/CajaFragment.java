package com.example.buseta.ui.caja;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.buseta.R;
import com.example.buseta.core.util.CurrencyFormatter;
import com.example.buseta.data.local.model.ResumenEncomiendas;
import com.example.buseta.data.local.model.ResumenPuestos;
import com.example.buseta.databinding.FragmentCajaBinding;
import com.example.buseta.ui.main.BusetaSharedViewModel;

/**
 * Pestaña 3 ("Caja"): resumen financiero en tiempo real (pasajeros + encomiendas)
 * y envío del manifiesto de viaje en texto plano mediante Intent.ACTION_SEND.
 */
public class CajaFragment extends Fragment {

    private FragmentCajaBinding binding;
    private BusetaSharedViewModel sharedViewModel;

    @Nullable
    private ResumenPuestos ultimoResumenPuestos;
    @Nullable
    private ResumenEncomiendas ultimoResumenEncomiendas;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentCajaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sharedViewModel = new ViewModelProvider(requireActivity()).get(BusetaSharedViewModel.class);

        observeResumenes();
        binding.btnShareWhatsApp.setOnClickListener(v -> compartirManifiesto());
    }

    private void observeResumenes() {
        sharedViewModel.getResumenPuestos().observe(getViewLifecycleOwner(), resumen -> {
            ultimoResumenPuestos = resumen;
            renderTotales();
        });

        sharedViewModel.getResumenEncomiendas().observe(getViewLifecycleOwner(), resumen -> {
            ultimoResumenEncomiendas = resumen;
            renderTotales();
        });
    }

    private void renderTotales() {
        if (binding == null) {
            return;
        }

        int totalPuestos = ultimoResumenPuestos != null ? ultimoResumenPuestos.totalPuestos : 0;
        int ocupados = ultimoResumenPuestos != null ? ultimoResumenPuestos.ocupados : 0;
        int pasPagados = ultimoResumenPuestos != null ? ultimoResumenPuestos.pagados : 0;
        int pasPendientes = ultimoResumenPuestos != null ? ultimoResumenPuestos.porCobrar : 0;
        int totalMaletas = ultimoResumenPuestos != null ? ultimoResumenPuestos.totalMaletas : 0;
        long efectivoPuestos = ultimoResumenPuestos != null ? ultimoResumenPuestos.recaudadoEfectivo : 0L;
        long transfPuestos = ultimoResumenPuestos != null ? ultimoResumenPuestos.recaudadoTransferencia : 0L;
        long pendPuestos = ultimoResumenPuestos != null ? ultimoResumenPuestos.pendienteCobro : 0L;

        int totalEnc = ultimoResumenEncomiendas != null ? ultimoResumenEncomiendas.totalEncomiendas : 0;
        int encPagadas = ultimoResumenEncomiendas != null ? ultimoResumenEncomiendas.pagadas : 0;
        int encPendientes = ultimoResumenEncomiendas != null ? ultimoResumenEncomiendas.porCobrar : 0;
        int encEntregadas = ultimoResumenEncomiendas != null ? ultimoResumenEncomiendas.entregadas : 0;
        long efectivoEnc = ultimoResumenEncomiendas != null ? ultimoResumenEncomiendas.recaudadoEfectivo : 0L;
        long transfEnc = ultimoResumenEncomiendas != null ? ultimoResumenEncomiendas.recaudadoTransferencia : 0L;
        long pendEnc = ultimoResumenEncomiendas != null ? ultimoResumenEncomiendas.pendienteCobro : 0L;

        long totalEfectivo = efectivoPuestos + efectivoEnc;
        long totalTransferencia = transfPuestos + transfEnc;
        long totalRecaudado = totalEfectivo + totalTransferencia;
        long totalPendiente = pendPuestos + pendEnc;

        binding.tvTotalRecaudado.setText(CurrencyFormatter.formatCop(totalRecaudado));
        binding.tvTotalEfectivo.setText(CurrencyFormatter.formatCop(totalEfectivo));
        binding.tvTotalTransferencia.setText(CurrencyFormatter.formatCop(totalTransferencia));
        binding.tvTotalPendiente.setText(CurrencyFormatter.formatCop(totalPendiente));

        binding.tvPassengersCount.setText(ocupados + " / " + totalPuestos);
        binding.tvPassengersBreakdown.setText(getString(
                R.string.caja_passengers_breakdown,
                pasPagados,
                pasPendientes,
                totalMaletas
        ));

        binding.tvEncomiendasCount.setText(String.valueOf(totalEnc));
        binding.tvEncomiendasBreakdown.setText(getString(
                R.string.caja_encomiendas_breakdown,
                encPagadas,
                encPendientes,
                encEntregadas
        ));
    }

    private void compartirManifiesto() {
        if (sharedViewModel.getTurnoSeleccionadoId().getValue() == null) {
            Toast.makeText(requireContext(), R.string.toast_no_turno_manifest, Toast.LENGTH_SHORT).show();
            return;
        }

        sharedViewModel.generarManifiestoActual(textoManifiesto -> {
            if (!isAdded()) {
                return;
            }
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, textoManifiesto);

            Intent chooser = Intent.createChooser(
                    sendIntent,
                    getString(R.string.chooser_share_manifest)
            );
            startActivity(chooser);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
