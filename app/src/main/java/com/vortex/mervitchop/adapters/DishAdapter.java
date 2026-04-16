package com.vortex.mervitchop.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.databinding.ItemDishBinding;
import com.vortex.mervitchop.models.Dish;

public class DishAdapter extends ListAdapter<Dish, DishAdapter.DishViewHolder> {

    public interface OnDishClickListener {
        void onDishClick(Dish dish);

        void onAddToCart(Dish dish);
    }

    private final OnDishClickListener listener;
    private final boolean isAdminMode;

    public DishAdapter(OnDishClickListener listener, boolean isAdminMode) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        this.isAdminMode = isAdminMode;
    }

    private static final DiffUtil.ItemCallback<Dish> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Dish oldItem, @NonNull Dish newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Dish oldItem, @NonNull Dish newItem) {
            return oldItem.getName().equals(newItem.getName())
                    && oldItem.getPrice() == newItem.getPrice()
                    && oldItem.isAvailable() == newItem.isAvailable();
        }
    };

    @NonNull
    @Override
    public DishViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDishBinding binding = ItemDishBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DishViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DishViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class DishViewHolder extends RecyclerView.ViewHolder {
        private final ItemDishBinding binding;

        DishViewHolder(ItemDishBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Dish dish) {
            binding.tvDishName.setText(dish.getName());
            binding.tvDishPrice.setText(dish.getFormattedPrice());
            binding.tvDishDescription.setText(dish.getDescription());
            binding.tvPrepTime.setText(dish.getPreparationTime());

            if (dish.isPopular()) {
                binding.tvPopular.setVisibility(android.view.View.VISIBLE);
            } else {
                binding.tvPopular.setVisibility(android.view.View.GONE);
            }

            if (!dish.isAvailable()) {
                binding.tvUnavailable.setVisibility(android.view.View.VISIBLE);
                binding.btnAddToCart.setEnabled(false);
            } else {
                binding.tvUnavailable.setVisibility(android.view.View.GONE);
                binding.btnAddToCart.setEnabled(true);
            }

            if (dish.getImageUrl() != null && !dish.getImageUrl().isEmpty()) {
                Glide.with(binding.ivDish.getContext())
                        .load(dish.getImageUrl())
                        .placeholder(R.drawable.placeholder_dish)
                        .centerCrop()
                        .into(binding.ivDish);
            }

            binding.getRoot().setOnClickListener(v -> listener.onDishClick(dish));
            binding.btnAddToCart.setOnClickListener(v -> listener.onAddToCart(dish));

            // Mode Admin: cacher le bouton panier
            binding.btnAddToCart.setVisibility(isAdminMode ? android.view.View.GONE : android.view.View.VISIBLE);
        }
    }
}