package com.vortex.mervitchop.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.databinding.ItemCartBinding;
import com.vortex.mervitchop.models.CartItem;

public class CartAdapter extends ListAdapter<CartItem, CartAdapter.CartViewHolder> {

    public interface OnQuantityChange {
        void onChange(CartItem item);
    }

    private final OnQuantityChange onIncrease;
    private final OnQuantityChange onDecrease;

    public CartAdapter(OnQuantityChange onIncrease, OnQuantityChange onDecrease) {
        super(DIFF_CALLBACK);
        this.onIncrease = onIncrease;
        this.onDecrease = onDecrease;
    }

    private static final DiffUtil.ItemCallback<CartItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull CartItem o, @NonNull CartItem n) {
            return o.getDishId().equals(n.getDishId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull CartItem o, @NonNull CartItem n) {
            return o.getQuantity() == n.getQuantity();
        }
    };

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartBinding binding = ItemCartBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartBinding binding;

        CartViewHolder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CartItem item) {
            binding.tvDishName.setText(item.getDishName());
            binding.tvUnitPrice.setText(String.format("%,.0f FCFA", item.getDishPrice()));
            binding.tvQuantity.setText(String.valueOf(item.getQuantity()));
            binding.tvSubTotal.setText(String.format("%,.0f FCFA", item.getSubTotal()));

            if (item.getDishImageUrl() != null) {
                Glide.with(binding.ivDish.getContext())
                        .load(item.getDishImageUrl())
                        .placeholder(R.drawable.placeholder_dish)
                        .centerCrop()
                        .into(binding.ivDish);
            }

            binding.btnPlus.setOnClickListener(v -> onIncrease.onChange(item));
            binding.btnMinus.setOnClickListener(v -> onDecrease.onChange(item));
        }
    }
}