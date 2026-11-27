package com.errorlab.vyavharbook.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.model.PersonSummary;
import com.errorlab.vyavharbook.databinding.ItemPersonBinding;

public class PeopleAdapter extends ListAdapter<PersonSummary, PeopleAdapter.PeopleViewHolder> {

    private final OnPersonClickListener listener;

    public interface OnPersonClickListener {
        void onPersonClick(PersonSummary summary);
    }

    public PeopleAdapter(OnPersonClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<PersonSummary> DIFF_CALLBACK = new DiffUtil.ItemCallback<PersonSummary>() {
        @Override
        public boolean areItemsTheSame(@NonNull PersonSummary oldItem, @NonNull PersonSummary newItem) {
            return oldItem.person.id == newItem.person.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull PersonSummary oldItem, @NonNull PersonSummary newItem) {
            return oldItem.totalReceived == newItem.totalReceived &&
                    oldItem.totalGiven == newItem.totalGiven &&
                    oldItem.person.name.equals(newItem.person.name) &&
                    (oldItem.person.village == null ? newItem.person.village == null : oldItem.person.village.equals(newItem.person.village));
        }
    };

    @NonNull
    @Override
    public PeopleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPersonBinding binding = ItemPersonBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new PeopleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PeopleViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class PeopleViewHolder extends RecyclerView.ViewHolder {
        private final ItemPersonBinding binding;

        PeopleViewHolder(ItemPersonBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onPersonClick(getItem(position));
                }
            });
        }

        void bind(PersonSummary summary) {
            binding.tvName.setText(summary.person.name);
            String village = summary.person.village != null && !summary.person.village.isEmpty() ? summary.person.village : "-";
            binding.tvVillage.setText(binding.getRoot().getContext().getString(R.string.label_village_display, village));
            
            long balance = summary.getNetBalance();
            String currency = binding.getRoot().getContext().getString(R.string.currency_symbol);
            binding.tvBalance.setText(currency + " " + Math.abs(balance));
            
            if (balance > 0) {
                binding.tvBalance.setTextColor(Color.parseColor("#2E7D32")); // Deep Forest Green
            } else if (balance < 0) {
                binding.tvBalance.setTextColor(Color.parseColor("#8B2635")); // Royal Maroon
            } else {
                binding.tvBalance.setTextColor(Color.parseColor("#82766D")); // Muted Charcoal
            }
        }
    }
}