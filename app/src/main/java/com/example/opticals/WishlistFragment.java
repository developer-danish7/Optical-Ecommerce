package com.example.opticals;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class WishlistFragment extends Fragment {

    RecyclerView wishlistRecycler;
    List<ProductModel> wishlistList;
    ProductAdapter wishlistAdapter;
    FirebaseFirestore db;
    TextView wishlistEmptyMessage;

    public WishlistFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        wishlistRecycler = view.findViewById(R.id.wishlistRecycler);
        wishlistEmptyMessage = view.findViewById(R.id.wishlistEmptyMessage);

        wishlistList = new ArrayList<>();
        wishlistAdapter = new ProductAdapter(getContext(), wishlistList);
        wishlistRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        wishlistRecycler.setAdapter(wishlistAdapter);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "Please login to view wishlist", Toast.LENGTH_SHORT).show();
            wishlistEmptyMessage.setVisibility(View.VISIBLE);
            return view;
        }

        String userId = user.getUid();
        db = FirebaseFirestore.getInstance();

        db.collection("users").document(userId).collection("wishlist")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    wishlistList.clear();
                    for (DocumentSnapshot doc : querySnapshot) {
                        ProductModel product = doc.toObject(ProductModel.class);
                        wishlistList.add(product);
                    }
                    wishlistAdapter.notifyDataSetChanged();

                    // Show or hide empty message
                    if (wishlistList.isEmpty()) {
                        wishlistEmptyMessage.setVisibility(View.VISIBLE);
                    } else {
                        wishlistEmptyMessage.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());

        return view;
    }
}
