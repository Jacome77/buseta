package com.example.buseta.ui.buseta;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.buseta.R;
import com.example.buseta.data.local.entity.EstadoPago;
import com.example.buseta.data.local.entity.MetodoPago;
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.databinding.BottomSheetPuestoBinding;
import com.example.buseta.ui.main.BusetaSharedViewModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * BottomSheetDialog para apartar o editar un puesto con una sola mano:
 * pasajero, punto de recogida (Chips), maletas, pago, cobro rápido y liberación.
 */
public class PuestoBottomSheetDialogFragment extends BottomSheetDialogFragment {

    private static final String ARG_ID = "arg_id";
    private static final String ARG_TURNO_ID = "arg_turno_id";
    private static final String ARG_NUMERO = "arg_numero";
    private static final String ARG_OCUPADO = "arg_ocupado";
    private static final String ARG_NOMBRE = "arg_nombre";
    private static final String ARG_TELEFONO = "arg_telefono";
    private static final String ARG_RECOGIDA = "arg_recogida";
    private static final String ARG_MALETAS = "arg_maletas";
    private static final String ARG_ESTADO_PAGO = "arg_estado_pago";
    private static final String ARG_METODO_PAGO = "arg_metodo_pago";
    private static final String ARG_VALOR = "arg_valor";

    private BottomSheetPuestoBinding binding;
    private BusetaSharedViewModel sharedViewModel;

    private long puestoId;
    private long turnoId;
    private int numeroPuesto;
    private boolean inicialmenteOcupado;
    private int cantidadMaletas = 0;

    @NonNull
    public static PuestoBottomSheetDialogFragment newInstance(
            @NonNull Puesto puesto,
            long tarifaBaseTurno
    ) {
        PuestoBottomSheetDialogFragment fragment = new PuestoBottomSheetDialogFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, puesto.id);
        args.putLong(ARG_TURNO_ID, puesto.turnoId);
        args.putInt(ARG_NUMERO, puesto.numeroPuesto);
        args.putBoolean(ARG_OCUPADO, puesto.ocupado);
        args.putString(ARG_NOMBRE, puesto.nombrePasajero);
        args.putString(ARG_TELEFONO, puesto.telefonoPasajero);
        args.putString(ARG_RECOGIDA, puesto.puntoRecogida);
        args.putInt(ARG_MALETAS, puesto.cantidadMaletas);
        args.putString(ARG_ESTADO_PAGO, puesto.estadoPago);
        args.putString(ARG_METODO_PAGO, puesto.metodoPago);
        args.putLong(ARG_VALOR, puesto.ocupado ? puesto.valorPasaje : tarifaBaseTurno);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = BottomSheetPuestoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() instanceof BottomSheetDialog) {
            BottomSheetDialog dialog = (BottomSheetDialog) getDialog();
            dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
            dialog.getBehavior().setSkipCollapsed(true);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sharedViewModel = new ViewModelProvider(requireActivity()).get(BusetaSharedViewModel.class);

        leerArgumentosYPoblarFormulario();
        configurarListeners();
    }

    private void leerArgumentosYPoblarFormulario() {
        Bundle args = requireArguments();
        puestoId = args.getLong(ARG_ID);
        turnoId = args.getLong(ARG_TURNO_ID);
        numeroPuesto = args.getInt(ARG_NUMERO);
        inicialmenteOcupado = args.getBoolean(ARG_OCUPADO);
        cantidadMaletas = Math.max(0, args.getInt(ARG_MALETAS));

        String nombre = args.getString(ARG_NOMBRE, "");
        String telefono = args.getString(ARG_TELEFONO, "");
        String recogida = args.getString(ARG_RECOGIDA, "");
        String estadoPago = args.getString(ARG_ESTADO_PAGO, EstadoPago.PENDIENTE);
        String metodoPago = args.getString(ARG_METODO_PAGO, MetodoPago.NINGUNO);
        long valorPasaje = args.getLong(ARG_VALOR, 18000L);

        binding.tvSheetTitle.setText(getString(
                inicialmenteOcupado ? R.string.sheet_title_edit : R.string.sheet_title_reserve,
                numeroPuesto
        ));

        binding.etPassengerName.setText(nombre);
        binding.etPassengerPhone.setText(telefono);
        binding.etFareAmount.setText(valorPasaje > 0 ? String.valueOf(valorPasaje) : "");

        seleccionarChipRecogida(recogida);
        actualizarUIMaletas();

        if (inicialmenteOcupado && EstadoPago.PAGADO.equals(estadoPago)) {
            binding.chipPaymentPaid.setChecked(true);
            binding.layoutPaymentMethod.setVisibility(View.VISIBLE);
            if (MetodoPago.TRANSFERENCIA.equals(metodoPago)) {
                binding.chipMethodTransfer.setChecked(true);
            } else {
                binding.chipMethodCash.setChecked(true);
            }
        } else {
            binding.chipPaymentPending.setChecked(true);
            binding.layoutPaymentMethod.setVisibility(View.GONE);
        }

        // Botones rápidos solo si el puesto ya está ocupado
        binding.btnReleaseSeat.setVisibility(inicialmenteOcupado ? View.VISIBLE : View.GONE);
        boolean mostrarCobrarYa = inicialmenteOcupado && EstadoPago.PENDIENTE.equals(estadoPago);
        binding.btnChargeNow.setVisibility(mostrarCobrarYa ? View.VISIBLE : View.GONE);
    }

    private void seleccionarChipRecogida(@NonNull String recogida) {
        String limpio = recogida.trim();
        if (limpio.isEmpty() || limpio.equalsIgnoreCase(getString(R.string.pickup_terminal))) {
            binding.chipPickupTerminal.setChecked(true);
            binding.tilPickupOther.setVisibility(View.GONE);
        } else if (limpio.equalsIgnoreCase(getString(R.string.pickup_parque))) {
            binding.chipPickupParque.setChecked(true);
            binding.tilPickupOther.setVisibility(View.GONE);
        } else if (limpio.equalsIgnoreCase(getString(R.string.pickup_la_y))) {
            binding.chipPickupLaY.setChecked(true);
            binding.tilPickupOther.setVisibility(View.GONE);
        } else if (limpio.equalsIgnoreCase(getString(R.string.pickup_hospital))) {
            binding.chipPickupHospital.setChecked(true);
            binding.tilPickupOther.setVisibility(View.GONE);
        } else {
            binding.chipPickupOtro.setChecked(true);
            binding.tilPickupOther.setVisibility(View.VISIBLE);
            binding.etPickupOther.setText(limpio);
        }
    }

    private void configurarListeners() {
        binding.chipGroupPickup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            boolean esOtro = checkedIds.contains(R.id.chipPickupOtro);
            binding.tilPickupOther.setVisibility(esOtro ? View.VISIBLE : View.GONE);
            if (!esOtro) {
                binding.tilPickupOther.setError(null);
            }
        });

        binding.switchLuggage.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && cantidadMaletas == 0) {
                cantidadMaletas = 1;
            } else if (!isChecked) {
                cantidadMaletas = 0;
            }
            actualizarUIMaletas();
        });

        binding.btnLuggageMinus.setOnClickListener(v -> {
            if (cantidadMaletas > 0) {
                cantidadMaletas--;
                actualizarUIMaletas();
            }
        });

        binding.btnLuggagePlus.setOnClickListener(v -> {
            if (cantidadMaletas < 10) {
                cantidadMaletas++;
                actualizarUIMaletas();
            }
        });

        binding.chipGroupPaymentStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            boolean pagado = checkedIds.contains(R.id.chipPaymentPaid);
            binding.layoutPaymentMethod.setVisibility(pagado ? View.VISIBLE : View.GONE);
        });

        binding.btnSaveSeat.setOnClickListener(v -> guardarCambios());
        binding.btnChargeNow.setOnClickListener(v -> mostrarDialogoCobroRapido());
        binding.btnReleaseSeat.setOnClickListener(v -> confirmarLiberacion());
    }

    private void actualizarUIMaletas() {
        boolean tiene = cantidadMaletas > 0;
        if (binding.switchLuggage.isChecked() != tiene) {
            binding.switchLuggage.setChecked(tiene);
        }
        binding.layoutLuggageCounter.setVisibility(tiene ? View.VISIBLE : View.GONE);
        binding.tvLuggageNumber.setText(String.valueOf(cantidadMaletas));
    }

    private void guardarCambios() {
        binding.tilPassengerName.setError(null);
        binding.tilPickupOther.setError(null);
        binding.tilFareAmount.setError(null);

        String nombre = textoDe(binding.etPassengerName);
        if (nombre.isEmpty()) {
            binding.tilPassengerName.setError(getString(R.string.error_passenger_name_required));
            return;
        }

        String puntoRecogida = obtenerPuntoRecogidaSeleccionado();
        if (puntoRecogida.isEmpty()) {
            binding.tilPickupOther.setError(getString(R.string.error_pickup_other_required));
            return;
        }

        String textoValor = textoDe(binding.etFareAmount);
        long valorPasaje;
        try {
            valorPasaje = textoValor.isEmpty() ? 0L : Long.parseLong(textoValor);
        } catch (NumberFormatException e) {
            binding.tilFareAmount.setError(getString(R.string.error_fare_invalid));
            return;
        }
        if (valorPasaje < 0) {
            binding.tilFareAmount.setError(getString(R.string.error_fare_invalid));
            return;
        }

        String telefono = textoDe(binding.etPassengerPhone);
        boolean pagado = binding.chipPaymentPaid.isChecked();
        String estadoPago = pagado ? EstadoPago.PAGADO : EstadoPago.PENDIENTE;
        String metodoPago;
        if (!pagado) {
            metodoPago = MetodoPago.NINGUNO;
        } else {
            metodoPago = binding.chipMethodTransfer.isChecked()
                    ? MetodoPago.TRANSFERENCIA
                    : MetodoPago.EFECTIVO;
        }

        Puesto puestoActualizado = new Puesto(
                puestoId,
                turnoId,
                numeroPuesto,
                true,
                nombre,
                telefono,
                puntoRecogida,
                cantidadMaletas,
                estadoPago,
                metodoPago,
                valorPasaje,
                System.currentTimeMillis()
        );

        sharedViewModel.guardarPuesto(puestoActualizado);
        Toast.makeText(
                requireContext(),
                getString(R.string.toast_seat_saved, numeroPuesto),
                Toast.LENGTH_SHORT
        ).show();
        dismiss();
    }

    private void mostrarDialogoCobroRapido() {
        String[] metodos = new String[]{
                getString(R.string.method_cash),
                getString(R.string.method_transfer)
        };
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_charge_method_title)
                .setItems(metodos, (dialog, which) -> {
                    String metodo = which == 1 ? MetodoPago.TRANSFERENCIA : MetodoPago.EFECTIVO;
                    sharedViewModel.cobrarPuestoYa(puestoId, metodo);
                    Toast.makeText(
                            requireContext(),
                            getString(R.string.toast_seat_charged, numeroPuesto),
                            Toast.LENGTH_SHORT
                    ).show();
                    dismiss();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void confirmarLiberacion() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.dialog_release_confirm_title, numeroPuesto))
                .setMessage(R.string.dialog_release_confirm_message)
                .setPositiveButton(R.string.action_release_seat, (dialog, which) -> {
                    sharedViewModel.liberarPuesto(puestoId);
                    Toast.makeText(
                            requireContext(),
                            getString(R.string.toast_seat_released, numeroPuesto),
                            Toast.LENGTH_SHORT
                    ).show();
                    dismiss();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    @NonNull
    private String obtenerPuntoRecogidaSeleccionado() {
        int checkedId = binding.chipGroupPickup.getCheckedChipId();
        if (checkedId == R.id.chipPickupParque) {
            return getString(R.string.pickup_parque);
        } else if (checkedId == R.id.chipPickupLaY) {
            return getString(R.string.pickup_la_y);
        } else if (checkedId == R.id.chipPickupHospital) {
            return getString(R.string.pickup_hospital);
        } else if (checkedId == R.id.chipPickupOtro) {
            return textoDe(binding.etPickupOther);
        } else {
            return getString(R.string.pickup_terminal);
        }
    }

    @NonNull
    private static String textoDe(@NonNull android.widget.EditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
