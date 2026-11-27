package com.errorlab.vyavharbook.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.model.KhataPersonSummary;
import com.errorlab.vyavharbook.util.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class KhataPeopleAdapter extends RecyclerView.Adapter<KhataPeopleAdapter.PersonViewHolder> {
    public interface Listener {
        void onPersonClick(KhataPersonSummary person);
    }

    private final Listener listener;
    private final List<KhataPersonSummary> people = new ArrayList<>();

    public KhataPeopleAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<KhataPersonSummary> values) {
        people.clear();
        if (values != null) people.addAll(values);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PersonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_khata_person, parent, false);
        return new PersonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PersonViewHolder holder, int position) {
        KhataPersonSummary summary = people.get(position);
        holder.name.setText(summary.person.name);
        holder.initial.setText(summary.person.name == null || summary.person.name.trim().isEmpty()
                ? "?" : summary.person.name.trim().substring(0, 1).toUpperCase());
        String phone = summary.person.phone == null ? "" : summary.person.phone.trim();
        holder.phone.setText(phone);
        holder.phone.setVisibility(phone.isEmpty() ? View.GONE : View.VISIBLE);

        long balance = summary.balancePaise;
        if (balance > 0) {
            holder.balance.setText(CurrencyUtils.formatPaise(balance));
            holder.balance.setTextColor(holder.itemView.getContext().getColor(R.color.received_green));
            holder.status.setText(R.string.total_lena_title);
        } else if (balance < 0) {
            holder.balance.setText(CurrencyUtils.formatPaise(Math.abs(balance)));
            holder.balance.setTextColor(holder.itemView.getContext().getColor(R.color.given_maroon));
            holder.status.setText(R.string.total_dena_title);
        } else {
            holder.balance.setText(R.string.account_settled);
            holder.balance.setTextColor(holder.itemView.getContext().getColor(R.color.muted_text));
            holder.status.setVisibility(View.GONE);
        }
        if (balance != 0) holder.status.setVisibility(View.VISIBLE);
        holder.itemView.setOnClickListener(v -> listener.onPersonClick(summary));
    }

    @Override
    public int getItemCount() {
        return people.size();
    }

    static class PersonViewHolder extends RecyclerView.ViewHolder {
        final TextView initial;
        final TextView name;
        final TextView phone;
        final TextView balance;
        final TextView status;

        PersonViewHolder(@NonNull View itemView) {
            super(itemView);
            initial = itemView.findViewById(R.id.tvInitial);
            name = itemView.findViewById(R.id.tvPersonName);
            phone = itemView.findViewById(R.id.tvPersonPhone);
            balance = itemView.findViewById(R.id.tvPersonBalance);
            status = itemView.findViewById(R.id.tvPersonBalanceStatus);
        }
    }
}
