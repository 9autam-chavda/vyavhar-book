package com.errorlab.vyavharbook.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.model.EntryWithPerson;
import com.errorlab.vyavharbook.databinding.ItemEntryBinding;

public class EntryAdapter extends ListAdapter<EntryWithPerson, EntryAdapter.EntryViewHolder> {

    private final OnEntryClickListener listener;

    public interface OnEntryClickListener {
        void onEntryClick(EntryWithPerson entry);
        void onDeleteClick(EntryWithPerson entry);
    }

    public EntryAdapter(OnEntryClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<EntryWithPerson> DIFF_CALLBACK = new DiffUtil.ItemCallback<EntryWithPerson>() {
        @Override
        public boolean areItemsTheSame(@NonNull EntryWithPerson oldItem, @NonNull EntryWithPerson newItem) {
            return oldItem.entry.id == newItem.entry.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull EntryWithPerson oldItem, @NonNull EntryWithPerson newItem) {
            return oldItem.entry.amount == newItem.entry.amount &&
                    oldItem.entry.isGift == newItem.entry.isGift &&
                    oldItem.entry.personId == newItem.entry.personId &&
                    (oldItem.entry.giftDescription == null ? newItem.entry.giftDescription == null : oldItem.entry.giftDescription.equals(newItem.entry.giftDescription)) &&
                    oldItem.person.name.equals(newItem.person.name) &&
                    (oldItem.person.village == null ? newItem.person.village == null : oldItem.person.village.equals(newItem.person.village));
        }
    };

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEntryBinding binding = ItemEntryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new EntryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class EntryViewHolder extends RecyclerView.ViewHolder {
        private final ItemEntryBinding binding;

        EntryViewHolder(ItemEntryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onEntryClick(getItem(position));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(getItem(position));
                    return true;
                }
                return false;
            });
        }

        void bind(EntryWithPerson item) {
            if (item.person != null) {
                binding.tvPersonName.setText(item.person.name);
                binding.tvVillage.setText(item.person.village);
            } else {
                binding.tvPersonName.setText(binding.getRoot().getContext().getString(R.string.label_unknown));
                binding.tvVillage.setText("");
            }

            binding.tvAmount.setText(binding.getRoot().getContext().getString(R.string.currency_symbol) + " " + item.entry.amount);

            if (item.entry.isGift && item.entry.giftDescription != null && !item.entry.giftDescription.isEmpty()) {
                binding.tvGiftDesc.setVisibility(View.VISIBLE);
                binding.tvGiftDesc.setText(binding.getRoot().getContext().getString(R.string.label_gift_display, item.entry.giftDescription));
            } else {
                binding.tvGiftDesc.setVisibility(View.GONE);
            }
        }
    }
}