package com.errorlab.vyavharbook.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;
import com.errorlab.vyavharbook.data.model.RecentKhataTransaction;
import com.errorlab.vyavharbook.util.CurrencyUtils;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RecentTransactionsAdapter
        extends RecyclerView.Adapter<RecentTransactionsAdapter.TransactionViewHolder> {

    public interface Listener {
        void onTransactionClick(long personId);
    }

    private final Listener listener;
    private final List<RecentKhataTransaction> transactions = new ArrayList<>();

    public RecentTransactionsAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<RecentKhataTransaction> values) {
        transactions.clear();
        if (values != null) transactions.addAll(values);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_ledger_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        RecentKhataTransaction row = transactions.get(position);
        KhataTransactionEntity transaction = row.transaction;
        String personName = row.personName == null ? "" : row.personName.trim();
        holder.initial.setText(personName.isEmpty() ? "?" :
                personName.substring(0, 1).toUpperCase());
        holder.person.setText(personName);

        String type;
        if (transaction.type == KhataTransactionEntity.TYPE_OPENING_BALANCE) {
            type = holder.itemView.getContext().getString(R.string.title_opening_balance);
        } else if (transaction.type == KhataTransactionEntity.TYPE_IMPORTED) {
            type = transaction.legacyLabel != null && !transaction.legacyLabel.trim().isEmpty()
                    ? transaction.legacyLabel
                    : holder.itemView.getContext().getString(R.string.legacy_imported);
        } else {
            type = holder.itemView.getContext().getString(
                    transaction.type == KhataTransactionEntity.TYPE_YOU_GAVE
                            ? R.string.btn_you_gave : R.string.btn_you_received);
        }
        String date = DateFormat.getDateInstance(DateFormat.MEDIUM)
                .format(new Date(transaction.dateMillis));
        holder.summary.setText(holder.itemView.getContext()
                .getString(R.string.recent_transaction_format, type, date));

        String description = transaction.description == null ? "" : transaction.description.trim();
        holder.description.setText(description);
        holder.description.setVisibility(description.isEmpty() ? View.GONE : View.VISIBLE);

        String amount = CurrencyUtils.formatPaise(transaction.amountPaise);
        if (transaction.type == KhataTransactionEntity.TYPE_YOU_GAVE) {
            amount = "+" + amount;
        } else if (transaction.type == KhataTransactionEntity.TYPE_YOU_RECEIVED) {
            amount = "−" + amount;
        } else if (transaction.type == KhataTransactionEntity.TYPE_OPENING_BALANCE
                && transaction.balanceDeltaPaise != 0) {
            amount = (transaction.balanceDeltaPaise > 0 ? "+" : "−") + amount;
        }
        holder.amount.setText(amount);
        if (transaction.balanceDeltaPaise > 0) {
            holder.amount.setTextColor(holder.itemView.getContext().getColor(R.color.received_green));
        } else if (transaction.balanceDeltaPaise < 0) {
            holder.amount.setTextColor(holder.itemView.getContext().getColor(R.color.given_maroon));
        } else {
            holder.amount.setTextColor(holder.itemView.getContext().getColor(R.color.charcoal));
        }
        holder.itemView.setOnClickListener(v -> listener.onTransactionClick(transaction.personId));
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        final TextView initial;
        final TextView person;
        final TextView summary;
        final TextView description;
        final TextView amount;

        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            initial = itemView.findViewById(R.id.tvTransactionInitial);
            person = itemView.findViewById(R.id.tvTransactionPerson);
            summary = itemView.findViewById(R.id.tvTransactionSummary);
            description = itemView.findViewById(R.id.tvTransactionDescription);
            amount = itemView.findViewById(R.id.tvTransactionAmount);
        }
    }
}