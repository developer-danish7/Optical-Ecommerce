package com.example.opticals;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProductDetailsFragment extends Fragment {

    ImageView imageView;
    TextView nameView, priceView, brandView, ratingView, descriptionView;
    Button addToCartBtn, addToWishlistBtn;

    private ProductModel product;

    public ProductDetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_product_details, container, false);

        imageView = view.findViewById(R.id.detailProductImage);
        nameView = view.findViewById(R.id.detailProductName);
        priceView = view.findViewById(R.id.detailProductPrice);
        brandView = view.findViewById(R.id.detailProductBrand);
        ratingView = view.findViewById(R.id.detailProductRating);
        descriptionView = view.findViewById(R.id.detailProductDescription);
        addToCartBtn = view.findViewById(R.id.addToCartBtnDetails);
        addToWishlistBtn = view.findViewById(R.id.addToWishlistBtn);

        // Get product from arguments
        if (getArguments() != null) {
            product = (ProductModel) getArguments().getSerializable("product");
        }

        if (product != null) {
            nameView.setText(product.getName());
            priceView.setText("₹" + product.getPrice());
            brandView.setText("Brand: " + product.getBrand());
            ratingView.setText("Rating: " + product.getRating() + " ★");
            descriptionView.setText(product.getDescription());
            Glide.with(requireContext()).load(product.getImageUrl()).into(imageView);
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        addToCartBtn.setOnClickListener(v -> {
            if (product == null) return;

            Map<String, Object> cartMap = new HashMap<>();
            cartMap.put("name", product.getName());
            cartMap.put("price", product.getPrice());
            cartMap.put("imageUrl", product.getImageUrl());
            cartMap.put("quantity", 1);

            db.collection("users").document(userId).collection("cart")
                    .document(product.getName())
                    .set(cartMap)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(getContext(), "Added to cart", Toast.LENGTH_SHORT).show());
        });

        addToWishlistBtn.setOnClickListener(v -> {
            if (product == null) return;

            Map<String, Object> wishMap = new HashMap<>();
            wishMap.put("name", product.getName());
            wishMap.put("price", product.getPrice());
            wishMap.put("imageUrl", product.getImageUrl());

            db.collection("users").document(userId).collection("wishlist")
                    .document(product.getName())
                    .set(wishMap)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(getContext(), "Added to wishlist", Toast.LENGTH_SHORT).show());
        });

        return view;
    }
}
