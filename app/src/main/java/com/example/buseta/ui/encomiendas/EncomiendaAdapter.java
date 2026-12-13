package com.example.buseta.ui.encomiendas;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.buseta.R;
import com.example.buseta.core.util.CurrencyFormatter;
import com.example.buseta.data.local.entity.Encomienda;
import com.example.buseta.databinding.ItemEncomiendaCardBinding;

import java.util.Objects;

/**
 * Adaptador optimizado con {@link ListAdapter} y {@link DiffUtil} para el listado de encomiendas.
 */
public final class EncomiendaAdapter extends ListAdapter<Encomienda, EncomiendaAdapter.EncomiendaViewHolder> {

    public interface EncomiendaActionListener {
        void onCardClick(@NonNull Encomienda encomienda);
        void onMarkCollectedClick(@NonNull Encomienda encomienda);
        void onToggleDeliveredClick(@NonNull Encomienda encomienda);
    }

    private static final DiffUtil.ItemCallback<Encomienda> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Encomienda>() {
                @Override
                public boolean areItemsTheSame(@NonNull Encomienda oldItem, @NonNull Encomienda newItem) {
                    return oldItem.id == newItem.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull Encomienda oldItem, @NonNull Encomienda newItem) {
                    return oldItem.turnoId == newItem.turnoId
                            && oldItem.valorFlete == newItem.valorFlete
                            && oldItem.entregada == newItem.entregada
                            && Objects.equals(oldItem.descripcion, newItem.descripcion)
                            && Objects.equals(oldItem.destinatarioNombre, newItem.destinatarioNombre)
                            && Objects.equals(oldItem.destinatarioTelefono, newItem.destinatarioTelefono)
                            && Objects.equals(oldItem.remitenteNombre, newItem.remitenteNombre)
                            && Objects.equals(oldItem.lugarEntrega, newItem.lugarEntrega)
                            && Objects.equals(oldItem.estadoPago, newItem.estadoPago)
                            && Objects.equals(oldItem.metodoPago, newItem.metodoPago);
                }
            };

    private final EncomiendaActionListener listener;

    public EncomiendaAdapter(@NonNull EncomiendaActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).id;
    }

    @NonNull
    @Override
    public EncomiendaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEncomiendaCardBinding binding = ItemEncomiendaCardBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new EncomiendaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EncomiendaViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static final class EncomiendaViewHolder extends RecyclerView.ViewHolder {

        private final ItemEncomiendaCardBinding binding;
        private final int colorPaidBg;
        private final int colorPaidText;
        private final int colorPendingBg;
        private final int colorPendingText;

        EncomiendaViewHolder(@NonNull ItemEncomiendaCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            Context context = binding.getRoot().getContext();
            this.colorPaidBg = ContextCompat.getColor(context, R.color.badge_paid_bg);
            this.colorPaidText = ContextCompat.getColor(context, R.color.badge_paid_text);
            this.colorPendingBg = ContextCompat.getColor(context, R.color.badge_pending_bg);
            this.colorPendingText = ContextCompat.getColor(context, R.color.badge_pending_text);
        }

        void bind(@NonNull Encomienda encomienda, @NonNull EncomiendaActionListener listener) {
            Context context = binding.getRoot().getContext();

            if (encomienda.estaPagada()) {
                binding.tvPaymentBadge.setText(R.string.badge_paid);
                binding.tvPaymentBadge.setBackgroundColor(colorPaidBg);
                binding.tvPaymentBadge.setTextColor(colorPaidText);
                binding.btnMarkCollected.setVisibility(View.GONE);
            } else {
                binding.tvPaymentBadge.setText(R.string.badge_collect);
                binding.tvPaymentBadge.setBackgroundColor(colorPendingBg);
                binding.tvPaymentBadge.setTextColor(colorPendingText);
                binding.btnMarkCollected.setVisibility(View.VISIBLE);
            }

            binding.tvDeliveredBadge.setVisibility(encomienda.entregada ? View.VISIBLE : View.GONE);
            binding.btnToggleDelivered.setText(
                    encomienda.entregada ? R.string.action_undo_delivered : R.string.action_mark_delivered
            );
            binding.cardEncomienda.setAlpha(encomienda.entregada ? 0.80f : 1.0f);

            binding.tvFreightAmount.setText(CurrencyFormatter.formatCop(encomienda.valorFlete));
            binding.tvDescription.setText(encomienda.descripcion);

            String tel = encomienda.destinatarioTelefono.trim();
            String destinatarioTexto = tel.isEmpty()
                    ? encomienda.destinatarioNombre
                    : encomienda.destinatarioNombre + " • " + tel;
            binding.tvRecipient.setText(
                    context.getString(R.string.encomienda_recipient_format, destinatarioTexto)
            );

            String remitente = encomienda.remitenteNombre.trim();
            if (!remitente.isEmpty()) {
                binding.tvSender.setText(
                        context.getString(R.string.encomienda_sender_format, remitente)
                );
                binding.tvSender.setVisibility(View.VISIBLE);
            } else {
                binding.tvSender.setVisibility(View.GONE);
            }

            binding.tvDeliveryPlace.setText(
                    context.getString(R.string.encomienda_delivery_format, encomienda.lugarEntrega)
            );

            binding.cardEncomienda.setOnClickListener(v -> listener.onCardClick(encomienda));
            binding.btnMarkCollected.setOnClickListener(v -> listener.onMarkCollectedClick(encomienda));
            binding.btnToggleDelivered.setOnClickListener(v -> listener.onToggleDeliveredClick(encomienda));
        }
    }
}
