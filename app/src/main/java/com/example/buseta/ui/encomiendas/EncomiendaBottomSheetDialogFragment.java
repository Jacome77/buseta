package com.example.buseta.ui.encomiendas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.buseta.R;
import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.data.local.entity.EstadoPago;
import com.example.buseta.data.local.entity.MetodoPago;
import com.example.buseta.databinding.BottomSheetEncomiendaBinding;
import com.example.buseta.ui.main.BusetaSharedViewModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * BottomSheetDialog para crear o editar una encomienda rápidamente con una sola mano.
 */
public class EncomiendaBottomSheetDialogFragment extends BottomSheetDialogFragment {

    private static final String ARG_IS_EDIT = "arg_is_edit";
    private static final String ARG_ID = "arg_id";
    private static final String ARG_TURNO_ID = "arg_turno_id";
    private static final String ARG_DESC = "arg_desc";
    private static final String ARG_DEST_NOMBRE = "arg_dest_nombre";
    private static final String ARG_DEST_TEL = "arg_dest_tel";
    private static final String ARG_REMITENTE = "arg_remitente";
    private static final String ARG_LUGAR = "arg_lugar";
    private static final String ARG_VALOR = "arg_valor";
    private static final String ARG_ESTADO_PAGO = "arg_estado_pago";
    private static final String ARG_METODO_PAGO = "arg_metodo_pago";
    private static final String ARG_ENTREGADA = "arg_entregada";
    private static final String ARG_CREADA_EN = "arg_creada_en";

    private BottomSheetEncomiendaBinding binding;
    private BusetaSharedViewModel sharedViewModel;

    private boolean isEdit;
    private long encomiendaId;
    private long turnoId;
    private boolean entregada;
    private long creadaEn;

    @NonNull
    public static EncomiendaBottomSheetDialogFragment newInstanceCreate(long turnoId) {
        EncomiendaBottomSheetDialogFragment fragment = new EncomiendaBottomSheetDialogFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_IS_EDIT, false);
        args.putLong(ARG_TURNO_ID, turnoId);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    public static EncomiendaBottomSheetDialogFragment newInstanceEdit(@NonNull Encomienda encomienda) {
        EncomiendaBottomSheetDialogFragment fragment = new EncomiendaBottomSheetDialogFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_IS_EDIT, true);
        args.putLong(ARG_ID, encomienda.id);
        args.putLong(ARG_TURNO_ID, encomienda.turnoId);
        args.putString(ARG_DESC, encomienda.descripcion);
        args.putString(ARG_DEST_NOMBRE, encomienda.destinatarioNombre);
        args.putString(ARG_DEST_TEL, encomienda.destinatarioTelefono);
        args.putString(ARG_REMITENTE, encomienda.remitenteNombre);
        args.putString(ARG_LUGAR, encomienda.lugarEntrega);
        args.putLong(ARG_VALOR, encomienda.valorFlete);
        args.putString(ARG_ESTADO_PAGO, encomienda.estadoPago);
        args.putString(ARG_METODO_PAGO, encomienda.metodoPago);
        args.putBoolean(ARG_ENTREGADA, encomienda.entregada);
        args.putLong(ARG_CREADA_EN, encomienda.creadaEn);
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
        binding = BottomSheetEncomiendaBinding.inflate(inflater, container, false);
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

        cargarArgumentos();
        configurarListeners();
    }

    private void cargarArgumentos() {
        Bundle args = requireArguments();
        isEdit = args.getBoolean(ARG_IS_EDIT, false);
        turnoId = args.getLong(ARG_TURNO_ID);

        if (isEdit) {
            encomiendaId = args.getLong(ARG_ID);
            entregada = args.getBoolean(ARG_ENTREGADA, false);
            creadaEn = args.getLong(ARG_CREADA_EN, System.currentTimeMillis());

            binding.tvEncomiendaSheetTitle.setText(R.string.sheet_edit_encomienda);
            binding.etDescription.setText(args.getString(ARG_DESC, ""));
            binding.etRecipientName.setText(args.getString(ARG_DEST_NOMBRE, ""));
            binding.etRecipientPhone.setText(args.getString(ARG_DEST_TEL, ""));
            binding.etSenderName.setText(args.getString(ARG_REMITENTE, ""));
            binding.etDeliveryPlace.setText(args.getString(ARG_LUGAR, ""));

            long valor = args.getLong(ARG_VALOR, 0L);
            binding.etFreightAmount.setText(valor > 0 ? String.valueOf(valor) : "");

            String estadoPago = args.getString(ARG_ESTADO_PAGO, EstadoPago.PENDIENTE);
            String metodoPago = args.getString(ARG_METODO_PAGO, MetodoPago.NINGUNO);

            if (EstadoPago.PAGADO.equals(estadoPago)) {
                binding.chipEncomiendaPaid.setChecked(true);
                binding.layoutEncomiendaMethod.setVisibility(View.VISIBLE);
                if (MetodoPago.TRANSFERENCIA.equals(metodoPago)) {
                    binding.chipEncomiendaTransfer.setChecked(true);
                } else {
                    binding.chipEncomiendaCash.setChecked(true);
                }
            } else {
                binding.chipEncomiendaCod.setChecked(true);
                binding.layoutEncomiendaMethod.setVisibility(View.GONE);
            }

            binding.btnDeleteEncomienda.setVisibility(View.VISIBLE);
        } else {
            binding.tvEncomiendaSheetTitle.setText(R.string.sheet_new_encomienda);
            binding.chipEncomiendaCod.setChecked(true);
            binding.layoutEncomiendaMethod.setVisibility(View.GONE);
            binding.btnDeleteEncomienda.setVisibility(View.GONE);
        }
    }

    private void configurarListeners() {
        binding.chipTypeCaja.setOnClickListener(v -> prellenarTipo(getString(R.string.quick_type_caja)));
        binding.chipTypeSobre.setOnClickListener(v -> prellenarTipo(getString(R.string.quick_type_sobre)));
        binding.chipTypeBulto.setOnClickListener(v -> prellenarTipo(getString(R.string.quick_type_bulto)));
        binding.chipTypeBolsa.setOnClickListener(v -> prellenarTipo(getString(R.string.quick_type_bolsa)));

        binding.chipGroupEncomiendaPayment.setOnCheckedStateChangeListener((group, checkedIds) -> {
            boolean pagado = checkedIds.contains(R.id.chipEncomiendaPaid);
            binding.layoutEncomiendaMethod.setVisibility(pagado ? View.VISIBLE : View.GONE);
        });

        binding.btnSaveEncomienda.setOnClickListener(v -> guardar());
        binding.btnDeleteEncomienda.setOnClickListener(v -> confirmarEliminacion());
    }

    private void prellenarTipo(@NonNull String tipo) {
        binding.etDescription.setText(tipo);
        binding.etDescription.setSelection(tipo.length());
        binding.tilDescription.setError(null);
    }

    private void guardar() {
        binding.tilDescription.setError(null);
        binding.tilRecipientName.setError(null);
        binding.tilDeliveryPlace.setError(null);
        binding.tilFreightAmount.setError(null);

        String descripcion = textoDe(binding.etDescription);
        if (descripcion.isEmpty()) {
            binding.tilDescription.setError(getString(R.string.error_encomienda_desc_required));
            return;
        }

        String destinatario = textoDe(binding.etRecipientName);
        if (destinatario.isEmpty()) {
            binding.tilRecipientName.setError(getString(R.string.error_recipient_required));
            return;
        }

        String lugarEntrega = textoDe(binding.etDeliveryPlace);
        if (lugarEntrega.isEmpty()) {
            binding.tilDeliveryPlace.setError(getString(R.string.error_delivery_required));
            return;
        }

        String valorTexto = textoDe(binding.etFreightAmount);
        long valorFlete;
        try {
            valorFlete = valorTexto.isEmpty() ? 0L : Long.parseLong(valorTexto);
        } catch (NumberFormatException e) {
            binding.tilFreightAmount.setError(getString(R.string.error_fare_invalid));
            return;
        }
        if (valorFlete < 0) {
            binding.tilFreightAmount.setError(getString(R.string.error_fare_invalid));
            return;
        }

        String telefono = textoDe(binding.etRecipientPhone);
        String remitente = textoDe(binding.etSenderName);

        boolean pagado = binding.chipEncomiendaPaid.isChecked();
        String estadoPago = pagado ? EstadoPago.PAGADO : EstadoPago.PENDIENTE;
        String metodoPago;
        if (!pagado) {
            metodoPago = MetodoPago.NINGUNO;
        } else {
            metodoPago = binding.chipEncomiendaTransfer.isChecked()
                    ? MetodoPago.TRANSFERENCIA
                    : MetodoPago.EFECTIVO;
        }

        if (isEdit) {
            Encomienda actualizada = new Encomienda(
                    encomiendaId,
                    turnoId,
                    descripcion,
                    destinatario,
                    telefono,
                    remitente,
                    lugarEntrega,
                    valorFlete,
                    estadoPago,
                    metodoPago,
                    entregada,
                    creadaEn
            );
            sharedViewModel.actualizarEncomienda(actualizada);
        } else {
            Encomienda nueva = new Encomienda(
                    turnoId,
                    descripcion,
                    destinatario,
                    telefono,
                    remitente,
                    lugarEntrega,
                    valorFlete,
                    estadoPago,
                    metodoPago
            );
            sharedViewModel.registrarEncomienda(nueva);
        }

        Toast.makeText(requireContext(), R.string.toast_encomienda_saved, Toast.LENGTH_SHORT).show();
        dismiss();
    }

    private void confirmarEliminacion() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_encomienda_title)
                .setMessage(R.string.dialog_delete_encomienda_message)
                .setPositiveButton(R.string.action_delete_encomienda, (dialog, which) -> {
                    Encomienda target = new Encomienda(
                            encomiendaId,
                            turnoId,
                            "",
                            "",
                            "",
                            "",
                            "",
                            0L,
                            EstadoPago.PENDIENTE,
                            MetodoPago.NINGUNO,
                            entregada,
                            creadaEn
                    );
                    sharedViewModel.eliminarEncomienda(target);
                    Toast.makeText(
                            requireContext(),
                            R.string.toast_encomienda_deleted,
                            Toast.LENGTH_SHORT
                    ).show();
                    dismiss();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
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
