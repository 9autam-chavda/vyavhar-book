package com.errorlab.vyavharbook.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;
import com.errorlab.vyavharbook.util.CurrencyUtils;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class KhataTransactionAdapter extends RecyclerView.Adapter<KhataTransactionAdapter.TransactionHolder> {
    public interface Listener {
        void onEdit(KhataTransactionEntity transaction);
        void onDelete(KhataTransactionEntity transaction);
    }

    private final Listener listener;
    private final List<KhataTransactionEntity> transactions = new ArrayList<>();

    public KhataTransactionAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<KhataTransactionEntity> values) {
        transactions.clear();
        if (values != null) transactions.addAll(values);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_khata_transaction, parent, false);
        return new TransactionHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionHolder holder, int position) {
        KhataTransactionEntity transaction = transactions.get(position);
        boolean canModify = transaction.type == KhataTransactionEntity.TYPE_YOU_GAVE
                || transaction.type == KhataTransactionEntity.TYPE_YOU_RECEIVED;
        String label;
        if (transaction.type == KhataTransactionEntity.TYPE_IMPORTED) {
            label = transaction.legacyLabel == null
                    ? holder.itemView.getContext().getString(R.string.legacy_imported)
                    : transaction.legacyLabel;
        } else if (transaction.type == KhataTransactionEntity.TYPE_OPENING_BALANCE) {
            label = holder.itemView.getContext().getString(R.string.title_opening_balance);
        } else {
            label = holder.itemView.getContext().getString(
                    transaction.type == KhataTransactionEntity.TYPE_YOU_GAVE
                            ? R.string.btn_you_gave : R.string.btn_you_received);
        }
        holder.type.setText(label);
        holder.amount.setText(CurrencyUtils.formatPaise(transaction.amountPaise));
        holder.amount.setTextColor(holder.itemView.getContext().getColor(
                transaction.balanceDeltaPaise >= 0 ? R.color.received_green : R.color.given_maroon));
        String date = DateFormat.getDateInstance(DateFormat.MEDIUM)
                .format(new Date(transaction.dateMillis));
        String description = transaction.description == null ? "" : transaction.description.trim();
        holder.dateDescription.setText(description.isEmpty()
                ? date
                : holder.itemView.getContext().getString(R.string.recent_transaction_format, date, description));
        holder.edit.setVisibility(canModify ? View.VISIBLE : View.GONE);
        holder.delete.setVisibility(canModify ? View.VISIBLE : View.GONE);
        holder.edit.setOnClickListener(v -> listener.onEdit(transaction));
        holder.delete.setOnClickListener(v -> listener.onDelete(transaction));
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class TransactionHolder extends RecyclerView.ViewHolder {
        final TextView type;
        final TextView amount;
        final TextView dateDescription;
        final ImageButton edit;
        final ImageButton delete;

        TransactionHolder(@NonNull View itemView) {
            super(itemView);
            type = itemView.findViewById(R.id.tvTransactionType);
            amount = itemView.findViewById(R.id.tvTransactionAmount);
            dateDescription = itemView.findViewById(R.id.tvTransactionDateDescription);
            edit = itemView.findViewById(R.id.btnEditTransaction);
            delete = itemView.findViewById(R.id.btnDeleteTransaction);
        }
    }
}
