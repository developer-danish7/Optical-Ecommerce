package com.example.opticals;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<OrderModel> orderList;

    public OrderAdapter(Context context, List<OrderModel> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orderList.get(position);

        // Set product name, total price, and status
        holder.orderProductName.setText(order.getProductName());
        holder.orderTotalPrice.setText("Total: ₹" + order.getTotalPrice());
        holder.orderStatus.setText(order.getStatus());

        // Load image using Glide
        if (order.getImageUrl() != null && !order.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(order.getImageUrl())
                    .placeholder(R.drawable.ic_placeholder)
                    .into(holder.orderImage);
        } else {
            holder.orderImage.setImageResource(R.drawable.ic_placeholder);
        }

        // Set status text color
        if (order.getStatus().equalsIgnoreCase("Delivered")) {
            holder.orderStatus.setTextColor(context.getResources().getColor(R.color.greenPrimary));
        } else {
            holder.orderStatus.setTextColor(context.getResources().getColor(R.color.gray_dark));
        }

        // Format and set date
        if (order.getTimestamp() > 0) {
            String formattedDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(new Date(order.getTimestamp()));
            holder.orderDate.setText("Ordered on: " + formattedDate);
        } else {
            holder.orderDate.setText("Ordered on: N/A");
        }
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView orderProductName, orderTotalPrice, orderStatus, orderDate;
        ImageView orderImage;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            orderProductName = itemView.findViewById(R.id.orderProductName);
            orderTotalPrice = itemView.findViewById(R.id.orderTotalPrice);
            orderStatus = itemView.findViewById(R.id.orderStatus);
            orderDate = itemView.findViewById(R.id.orderDate);
            orderImage = itemView.findViewById(R.id.orderImage);
        }
    }
}
