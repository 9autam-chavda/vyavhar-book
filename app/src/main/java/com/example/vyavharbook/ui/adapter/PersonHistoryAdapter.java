package com.errorlab.vyavharbook.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.model.EntryWithEvent;
import com.errorlab.vyavharbook.databinding.ItemPersonHistoryBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PersonHistoryAdapter extends ListAdapter<EntryWithEvent, PersonHistoryAdapter.HistoryViewHolder> {

    public PersonHistoryAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<EntryWithEvent> DIFF_CALLBACK = new DiffUtil.ItemCallback<EntryWithEvent>() {
        @Override
        public boolean areItemsTheSame(@NonNull EntryWithEvent oldItem, @NonNull EntryWithEvent newItem) {
            return oldItem.entry.id == newItem.entry.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull EntryWithEvent oldItem, @NonNull EntryWithEvent newItem) {
            return oldItem.entry.amount == newItem.entry.amount &&
                    oldItem.entry.isGift == newItem.entry.isGift &&
                    oldItem.entry.direction == newItem.entry.direction &&
                    oldItem.event.name.equals(newItem.event.name);
        }
    };

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPersonHistoryBinding binding = ItemPersonHistoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new HistoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class HistoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemPersonHistoryBinding binding;

        HistoryViewHolder(ItemPersonHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(EntryWithEvent item) {
            binding.tvEventName.setText(item.event.name);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            binding.tvDate.setText(sdf.format(new Date(item.event.dateMillis)));
            
            String currency = binding.getRoot().getContext().getString(R.string.currency_symbol);
            binding.tvAmount.setText(currency + " " + item.entry.amount);
            
            if (item.entry.direction == 1) {
                binding.tvDirection.setText(R.string.label_received);
                binding.tvDirection.setBackgroundResource(R.drawable.bg_pill_received);
                binding.tvDirection.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
            } else {
                binding.tvDirection.setText(R.string.label_given);
                binding.tvDirection.setBackgroundResource(R.drawable.bg_pill_given);
                binding.tvDirection.setTextColor(android.graphics.Color.parseColor("#8B2635"));
            }

            if (item.entry.isGift) {
                binding.tvGiftType.setVisibility(View.VISIBLE);
                if (item.entry.giftDescription != null && !item.entry.giftDescription.isEmpty()) {
                    binding.tvGiftType.setText(item.entry.giftDescription);
                } else {
                    binding.tvGiftType.setText(R.string.label_gift_item);
                }
            } else {
                binding.tvGiftType.setVisibility(View.GONE);
            }
        }
    }
}