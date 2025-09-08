package com.example.opticals;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfirmationActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private TextView txtConfirmDetails;
    private Button btnConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation);

        txtConfirmDetails = findViewById(R.id.txtConfirmDetails);
        btnConfirm = findViewById(R.id.btnConfirm);
        db = FirebaseFirestore.getInstance();

        int total = getIntent().getIntExtra("total", 0);
        String method = getIntent().getStringExtra("method");

        txtConfirmDetails.setText("Total: ₹" + total + "\nPayment: " + method);

        btnConfirm.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("users").document(userId).collection("cart")
                .get()
                .addOnSuccessListener(query -> {
                    WriteBatch batch = db.batch();

                    for (DocumentSnapshot doc : query.getDocuments()) {
                        CartModel item = doc.toObject(CartModel.class);

                        DocumentReference orderRef = db.collection("users")
                                .document(userId)
                                .collection("orders")
                                .document(); // or use db.collection("orders").document() if stored globally

                        Map<String, Object> order = new HashMap<>();
                        order.put("userId", userId);
                        order.put("productName", item.getName());
                        order.put("quantity", item.getQuantity());
                        order.put("totalPrice", item.getPrice());
                        order.put("imageUrl", item.getImageUrl());
                        order.put("status", "Pending");
                        order.put("timestamp", System.currentTimeMillis());

                        batch.set(orderRef, order);

                        // Clear item from cart
                        DocumentReference cartRef = db.collection("users")
                                .document(userId)
                                .collection("cart")
                                .document(doc.getId());
                        batch.delete(cartRef);
                    }

                    batch.commit().addOnSuccessListener(aVoid -> {
                        startActivity(new Intent(this, ThankYouActivity.class));
                        finish();
                    });
                });
    }
}
