package com.example.opticals;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartModel> cartList;
    private OnQuantityChangeListener onQuantityChangeListener;

    public CartAdapter(Context context, List<CartModel> cartList, OnQuantityChangeListener listener) {
        this.context = context;
        this.cartList = cartList;
        this.onQuantityChangeListener = listener;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, price, quantity, status, timestampView;
        Button removeFromCart;
        ImageButton btnPlus, btnMinus;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            status = itemView.findViewById(R.id.orderStatus);

            image = itemView.findViewById(R.id.cartImage);
            name = itemView.findViewById(R.id.cartProductName);
            price = itemView.findViewById(R.id.cartProductPrice);
            quantity = itemView.findViewById(R.id.cartProductQty);
            removeFromCart = itemView.findViewById(R.id.removeFromCartBtn);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartModel item = cartList.get(position);

        holder.name.setText(item.getName());
        holder.price.setText("₹" + item.getPrice());
        holder.quantity.setText("Qty: " + item.getQuantity());
        Glide.with(context).load(item.getImageUrl()).into(holder.image);

        if (holder.timestampView != null && item.getTimestamp() > 0) {
            Date date = new Date(item.getTimestamp());
            DateFormat format = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            holder.timestampView.setText("Ordered on: " + format.format(date));
        }

        holder.removeFromCart.setOnClickListener(v -> {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(userId)
                    .collection("cart")
                    .document(item.getName())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(context, "Removed from cart", Toast.LENGTH_SHORT).show();
                        cartList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, cartList.size());
                        if (onQuantityChangeListener != null) onQuantityChangeListener.onQuantityChanged();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        holder.btnPlus.setOnClickListener(v -> {
            int qty = item.getQuantity() + 1;
            updateQuantityInFirestore(item, qty, position);
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                int qty = item.getQuantity() - 1;
                updateQuantityInFirestore(item, qty, position);
            }
        });

        if (holder.status != null && item.getStatus() != null) {
            String status = item.getStatus();
            holder.status.setText("Status: " + status);

            if ("Delivered".equalsIgnoreCase(status)) {
                holder.status.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
            } else if ("Pending".equalsIgnoreCase(status)) {
                holder.status.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
            } else {
                holder.status.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
            }
        }
    }

    private void updateQuantityInFirestore(CartModel item, int newQty, int position) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .collection("cart")
                .document(item.getName())
                .update("quantity", newQty)
                .addOnSuccessListener(aVoid -> {
                    item.setQuantity(newQty);
                    notifyItemChanged(position);
                    if (onQuantityChangeListener != null) {
                        onQuantityChangeListener.onQuantityChanged();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Failed to update quantity", Toast.LENGTH_SHORT).show()
                );
    }

    public interface OnQuantityChangeListener {
        void onQuantityChanged();
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }
}
