package com.example.buseta.ui.buseta;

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
import com.example.buseta.data.local.entity.Puesto;
import com.example.buseta.databinding.ItemSeatCardBinding;

import java.util.List;

/**
 * Adaptador optimizado con {@link ListAdapter} y {@link DiffUtil} para el mapa de asientos.
 * Actualiza únicamente el puesto modificado sin redibujar toda la buseta.
 */
public final class SeatMapAdapter extends ListAdapter<SeatMapCell, RecyclerView.ViewHolder> {

    public interface OnPuestoClickListener {
        void onPuestoClick(@NonNull Puesto puesto);
    }

    private static final DiffUtil.ItemCallback<SeatMapCell> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<SeatMapCell>() {
                @Override
                public boolean areItemsTheSame(@NonNull SeatMapCell oldItem, @NonNull SeatMapCell newItem) {
                    return oldItem.getStableId() == newItem.getStableId()
                            && oldItem.getType() == newItem.getType();
                }

                @Override
                public boolean areContentsTheSame(@NonNull SeatMapCell oldItem, @NonNull SeatMapCell newItem) {
                    return oldItem.hasSameContent(newItem);
                }
            };

    private final OnPuestoClickListener listener;

    public SeatMapAdapter(@NonNull OnPuestoClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        setHasStableIds(true);
    }

    public void submitPuestos(@NonNull List<Puesto> puestos) {
        submitList(SeatMapCell.buildGrid(puestos));
    }

    public int getSpanSize(int position) {
        if (position < 0 || position >= getItemCount()) {
            return 1;
        }
        return getItem(position).getSpanSize();
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getStableId();
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case SeatMapCell.TYPE_DRIVER:
                return new StaticViewHolder(
                        inflater.inflate(R.layout.item_seat_cabin_driver, parent, false)
                );
            case SeatMapCell.TYPE_DOOR:
                return new StaticViewHolder(
                        inflater.inflate(R.layout.item_seat_cabin_door, parent, false)
                );
            case SeatMapCell.TYPE_AISLE:
                return new StaticViewHolder(
                        inflater.inflate(R.layout.item_seat_aisle, parent, false)
                );
            case SeatMapCell.TYPE_SEAT:
                ItemSeatCardBinding binding = ItemSeatCardBinding.inflate(inflater, parent, false);
                return new SeatViewHolder(binding);
            case SeatMapCell.TYPE_EMPTY:
            default:
                return new StaticViewHolder(
                        inflater.inflate(R.layout.item_seat_empty, parent, false)
                );
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof SeatViewHolder) {
            Puesto puesto = getItem(position).getPuesto();
            if (puesto != null) {
                ((SeatViewHolder) holder).bind(puesto, listener);
            }
        }
    }

    private static final class StaticViewHolder extends RecyclerView.ViewHolder {
        StaticViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }

    private static final class SeatViewHolder extends RecyclerView.ViewHolder {

        private final ItemSeatCardBinding binding;
        private final int colorAvailableBg;
        private final int colorAvailableStroke;
        private final int colorAvailableText;
        private final int colorAvailableSubtext;
        private final int colorPaidBg;
        private final int colorPaidStroke;
        private final int colorPendingBg;
        private final int colorPendingStroke;
        private final int colorWhite;
        private final String defaultPickupLabel;

        SeatViewHolder(@NonNull ItemSeatCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            Context context = binding.getRoot().getContext();
            this.colorAvailableBg = ContextCompat.getColor(context, R.color.seat_available_bg);
            this.colorAvailableStroke = ContextCompat.getColor(context, R.color.seat_available_stroke);
            this.colorAvailableText = ContextCompat.getColor(context, R.color.seat_available_text);
            this.colorAvailableSubtext = ContextCompat.getColor(context, R.color.seat_available_subtext);
            this.colorPaidBg = ContextCompat.getColor(context, R.color.seat_paid_bg);
            this.colorPaidStroke = ContextCompat.getColor(context, R.color.seat_paid_stroke);
            this.colorPendingBg = ContextCompat.getColor(context, R.color.seat_pending_bg);
            this.colorPendingStroke = ContextCompat.getColor(context, R.color.seat_pending_stroke);
            this.colorWhite = ContextCompat.getColor(context, R.color.white);
            this.defaultPickupLabel = context.getString(R.string.seat_default_pickup);
        }

        void bind(@NonNull Puesto puesto, @NonNull OnPuestoClickListener listener) {
            binding.tvSeatNumber.setText("#" + puesto.numeroPuesto);

            if (!puesto.ocupado) {
                binding.cardSeat.setCardBackgroundColor(colorAvailableBg);
                binding.cardSeat.setStrokeColor(colorAvailableStroke);
                binding.tvSeatNumber.setTextColor(colorAvailableText);
                binding.tvPassengerName.setTextColor(colorAvailableSubtext);
                binding.tvPassengerName.setText(R.string.seat_available_label);
                binding.tvPickupPoint.setVisibility(View.GONE);
                binding.layoutLuggageBadge.setVisibility(View.GONE);
            } else {
                boolean pagado = puesto.estaPagado();
                binding.cardSeat.setCardBackgroundColor(pagado ? colorPaidBg : colorPendingBg);
                binding.cardSeat.setStrokeColor(pagado ? colorPaidStroke : colorPendingStroke);
                binding.tvSeatNumber.setTextColor(colorWhite);
                binding.tvPassengerName.setTextColor(colorWhite);
                binding.tvPickupPoint.setTextColor(colorWhite);
                binding.tvPickupPoint.setAlpha(0.92f);

                binding.tvPassengerName.setText(SeatMapCell.acortarNombre(puesto.nombrePasajero));

                String recogida = puesto.puntoRecogida.trim();
                binding.tvPickupPoint.setText(recogida.isEmpty() ? defaultPickupLabel : recogida);
                binding.tvPickupPoint.setVisibility(View.VISIBLE);

                if (puesto.tieneMaleta()) {
                    binding.layoutLuggageBadge.setVisibility(View.VISIBLE);
                    binding.tvLuggageCount.setText(
                            puesto.cantidadMaletas > 1 ? String.valueOf(puesto.cantidadMaletas) : ""
                    );
                } else {
                    binding.layoutLuggageBadge.setVisibility(View.GONE);
                }
            }

            binding.cardSeat.setOnClickListener(v -> listener.onPuestoClick(puesto));
        }
    }
}
