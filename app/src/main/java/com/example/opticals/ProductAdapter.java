package com.example.opticals;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final Context context;
    private final List<ProductModel> productList;

    public ProductAdapter(Context context, List<ProductModel> productList) {
        this.context = context;
        this.productList = productList;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView image, wishlistIcon;
        TextView name, price;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.productImage);
            name = itemView.findViewById(R.id.productName);
            price = itemView.findViewById(R.id.productPrice);
            wishlistIcon = itemView.findViewById(R.id.wishlistIcon);
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductModel product = productList.get(position);
        holder.name.setText(product.getName());
        holder.price.setText("₹" + product.getPrice());
        Glide.with(context).load(product.getImageUrl()).into(holder.image);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String userId = user.getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // 🔄 Preload wishlist icon state
        db.collection("users").document(userId).collection("wishlist")
                .document(product.getName())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        holder.wishlistIcon.setImageResource(R.drawable.ic_favorite_filled);
                    } else {
                        holder.wishlistIcon.setImageResource(R.drawable.ic_favorite_border);
                    }
                });

        // ❤️ Toggle wishlist
        holder.wishlistIcon.setOnClickListener(v -> {
            db.collection("users").document(userId).collection("wishlist")
                    .document(product.getName())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            db.collection("users").document(userId).collection("wishlist")
                                    .document(product.getName())
                                    .delete()
                                    .addOnSuccessListener(aVoid -> {
                                        holder.wishlistIcon.setImageResource(R.drawable.ic_favorite_border);
                                        Toast.makeText(context, "Removed from Wishlist", Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            Map<String, Object> wishMap = new HashMap<>();
                            wishMap.put("name", product.getName());
                            wishMap.put("price", product.getPrice());
                            wishMap.put("imageUrl", product.getImageUrl());
                            wishMap.put("brand", product.getBrand());
                            wishMap.put("rating", product.getRating());
                            wishMap.put("description", product.getDescription());

                            db.collection("users").document(userId).collection("wishlist")
                                    .document(product.getName())
                                    .set(wishMap)
                                    .addOnSuccessListener(aVoid -> {
                                        holder.wishlistIcon.setImageResource(R.drawable.ic_favorite_filled);
                                        Toast.makeText(context, "Added to Wishlist", Toast.LENGTH_SHORT).show();
                                    });
                        }
                    });
        });

        // 📦 View product details
        holder.itemView.setOnClickListener(v -> {
            Fragment detailsFragment = new ProductDetailsFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable("product", product); // ProductModel must implement Serializable
            detailsFragment.setArguments(bundle);

            ((AppCompatActivity) context).getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, detailsFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }
}
