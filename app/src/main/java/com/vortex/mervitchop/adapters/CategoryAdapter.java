package com.vortex.mervitchop.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.databinding.ItemCategoryBinding;
import com.vortex.mervitchop.models.Category;

public class CategoryAdapter extends ListAdapter<Category, CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClick {
        void onClick(Category category);
    }

    private final OnCategoryClick listener;
    private String selectedId = null;

    public CategoryAdapter(OnCategoryClick listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Category> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull Category o, @NonNull Category n) {
                    return o.getId().equals(n.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Category o, @NonNull Category n) {
                    return o.getName().equals(n.getName());
                }
            };

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryBinding binding;

        CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Category category) {
            binding.tvCategoryName.setText(category.getName());

            boolean isSelected = category.getId().equals(selectedId);
            binding.getRoot().setCardBackgroundColor(
                    isSelected
                            ? binding.getRoot().getContext().getColor(R.color.primary)
                            : binding.getRoot().getContext().getColor(R.color.surface));
            binding.tvCategoryName.setTextColor(
                    isSelected
                            ? binding.getRoot().getContext().getColor(R.color.white)
                            : binding.getRoot().getContext().getColor(R.color.text_primary));

            if (category.getImageUrl() != null && !category.getImageUrl().isEmpty()) {
                Glide.with(binding.ivCategory.getContext())
                        .load(category.getImageUrl())
                        .placeholder(R.drawable.placeholder_category)
                        .centerCrop()
                        .into(binding.ivCategory);
            }

            binding.getRoot().setOnClickListener(v -> {
                String prev = selectedId;
                selectedId = category.getId();
                notifyItemChanged(getCurrentList().indexOf(
                        getCurrentList().stream()
                                .filter(c -> c.getId().equals(prev))
                                .findFirst().orElse(null)));
                notifyItemChanged(getAdapterPosition());
                listener.onClick(category);
            });
        }
    }
}