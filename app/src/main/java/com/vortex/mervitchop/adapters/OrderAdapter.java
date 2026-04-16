package com.vortex.mervitchop.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.vortex.mervitchop.databinding.ItemOrderBinding;
import com.vortex.mervitchop.models.Order;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class OrderAdapter extends ListAdapter<Order, OrderAdapter.OrderViewHolder> {

    public interface OnStatusChange {
        void onStatusChange(Order order, String newStatus);
    }

    private final OnStatusChange listener;
    private final boolean isAdminMode;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);

    public OrderAdapter(OnStatusChange listener, boolean isAdminMode) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        this.isAdminMode = isAdminMode;
    }

    private static final DiffUtil.ItemCallback<Order> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order o, @NonNull Order n) {
            return o.getId().equals(n.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Order o, @NonNull Order n) {
            return o.getStatus().equals(n.getStatus());
        }
    };

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderBinding binding = ItemOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemOrderBinding binding;

        OrderViewHolder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Order order) {
            binding.tvOrderNumber.setText(order.getOrderNumber());
            binding.tvClientName.setText(order.getUserName());
            binding.tvTableNumber.setText("Table " + order.getTableNumber());
            binding.tvTotal.setText(order.getFormattedTotal());
            binding.tvStatus.setText(order.getStatusLabel());
            binding.tvStatus.setBackgroundColor(order.getStatusColor());
            binding.tvItemCount.setText(order.getItems().size() + " article(s)");
            if (order.getCreatedAt() != null)
                binding.tvDate.setText(sdf.format(order.getCreatedAt()));

            // Boutons de changement de statut (Admin uniquement)
            if (isAdminMode) {
                binding.layoutAdminActions.setVisibility(android.view.View.VISIBLE);
                binding.btnConfirm.setOnClickListener(v ->
                        listener.onStatusChange(order, "confirmed"));
                binding.btnPrepare.setOnClickListener(v ->
                        listener.onStatusChange(order, "preparing"));
                binding.btnReady.setOnClickListener(v ->
                        listener.onStatusChange(order, "ready"));
                binding.btnDeliver.setOnClickListener(v ->
                        listener.onStatusChange(order, "delivered"));
            } else {
                binding.layoutAdminActions.setVisibility(android.view.View.GONE);
            }
        }
    }
}
