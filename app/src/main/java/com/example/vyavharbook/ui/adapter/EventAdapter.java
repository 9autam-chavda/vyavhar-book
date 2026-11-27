package com.errorlab.vyavharbook.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.model.EventSummary;
import com.errorlab.vyavharbook.databinding.ItemEventBinding;
import com.errorlab.vyavharbook.util.DateUtils;

public class EventAdapter extends ListAdapter<EventSummary, EventAdapter.EventViewHolder> {

    private final OnEventClickListener listener;

    public interface OnEventClickListener {
        void onEventClick(EventSummary summary);
        void onEditClick(EventSummary summary);
        void onDeleteClick(EventSummary summary);
    }

    public EventAdapter(OnEventClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<EventSummary> DIFF_CALLBACK = new DiffUtil.ItemCallback<EventSummary>() {
        @Override
        public boolean areItemsTheSame(@NonNull EventSummary oldItem, @NonNull EventSummary newItem) {
            return oldItem.event.id == newItem.event.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull EventSummary oldItem, @NonNull EventSummary newItem) {
            return oldItem.event.name.equals(newItem.event.name) &&
                    oldItem.event.dateMillis == newItem.event.dateMillis &&
                    oldItem.entryCount == newItem.entryCount &&
                    oldItem.totalAmount == newItem.totalAmount;
        }
    };

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventBinding binding = ItemEventBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new EventViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class EventViewHolder extends RecyclerView.ViewHolder {
        private final ItemEventBinding binding;

        EventViewHolder(ItemEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(EventSummary summary) {
            binding.tvEventName.setText(summary.event.name);
            binding.tvEventType.setText(summary.event.type);
            binding.tvEventDate.setText(DateUtils.formatDate(summary.event.dateMillis));
            binding.tvTotalAmount.setText(binding.getRoot().getContext().getString(R.string.currency_symbol) + " " + summary.totalAmount);
            binding.tvEntryCount.setText(binding.getRoot().getContext().getString(R.string.entries_count, summary.entryCount));

            binding.getRoot().setOnClickListener(v -> listener.onEventClick(summary));
            binding.btnEdit.setContentDescription(binding.getRoot().getContext()
                    .getString(R.string.a11y_edit_event, summary.event.name));
            binding.btnDelete.setContentDescription(binding.getRoot().getContext()
                    .getString(R.string.a11y_delete_event, summary.event.name));
            binding.btnEdit.setOnClickListener(v -> listener.onEditClick(summary));
            binding.btnDelete.setOnClickListener(v -> listener.onDeleteClick(summary));
        }
    }
}