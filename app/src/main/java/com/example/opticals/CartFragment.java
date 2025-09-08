package com.example.opticals;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class CartFragment extends Fragment {

    RecyclerView cartRecycler;
    List<CartModel> cartList;
    CartAdapter cartAdapter;
    FirebaseFirestore db;
    Button checkoutBtn;
    TextView cartEmptyMessage;
    TextView totalPriceText;


    public CartFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        cartRecycler = view.findViewById(R.id.cartRecycler);
        checkoutBtn = view.findViewById(R.id.checkoutBtn);
        cartEmptyMessage = view.findViewById(R.id.cartEmptyMessage);
        totalPriceText = view.findViewById(R.id.totalPriceText);

        cartList = new ArrayList<>();
        db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String userId = user.getUid();

            // Load cart items
            db.collection("users").document(userId).collection("cart")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        cartList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            CartModel item = doc.toObject(CartModel.class);
                            if (item != null) {
                                cartList.add(item);
                            }
                        }

                        cartAdapter = new CartAdapter(getContext(), cartList, this::updateTotalPrice);
                        cartRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
                        cartRecycler.setAdapter(cartAdapter);

                        updateTotalPrice(); // Initial total

                        // Show empty state
                        cartEmptyMessage.setVisibility(cartList.isEmpty() ? View.VISIBLE : View.GONE);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());

            // Checkout button
            checkoutBtn.setOnClickListener(v -> {
                int totalOrderPrice = 0;
                for (CartModel item : cartList) {
                    totalOrderPrice += item.getPrice() * item.getQuantity();
                }

                Intent intent = new Intent(getContext(), PaymentActivity.class);
                intent.putExtra("total", totalOrderPrice);
                startActivity(intent);
            });
        }

        return view;
    }

    // 🔄 Called by adapter whenever quantity is updated
    public void updateTotalPrice() {
        int total = 0;
        for (CartModel item : cartList) {
            total += item.getPrice() * item.getQuantity();
        }
        totalPriceText.setText("Total: ₹" + total);

        // If cart is empty, show message
        cartEmptyMessage.setVisibility(cartList.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
