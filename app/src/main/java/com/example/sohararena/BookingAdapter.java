package com.example.sohararena;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.VH> {

    public interface OnItemClick {
        void onClick(Booking booking);
    }

    private final List<Booking> bookings;
    private final OnItemClick listener;

    public BookingAdapter(List<Booking> bookings, OnItemClick listener) {
        this.bookings = bookings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Booking b = bookings.get(position);
        holder.tvCourtDate.setText(b.getCourt() + "  •  " + b.getDate());
        holder.tvCustomer.setText(b.getCustomerName() + "  (" + b.getPhone() + ")");
        holder.tvDetails.setText(b.getHours() + " hour(s) x "
                + String.format(Locale.US, "%.3f", b.getPricePerHour()) + " OMR");
        holder.tvAmount.setText(String.format(Locale.US, "Total: %.3f OMR", b.getTotalAmount()));
        holder.itemView.setOnClickListener(v -> listener.onClick(b));
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvCourtDate, tvCustomer, tvDetails, tvAmount;

        VH(@NonNull View itemView) {
            super(itemView);
            tvCourtDate = itemView.findViewById(R.id.tvCourtDate);
            tvCustomer = itemView.findViewById(R.id.tvCustomer);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}