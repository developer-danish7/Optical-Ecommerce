package com.example.opticals;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView orderRecycler;
    private List<OrderModel> orderList;
    private OrderAdapter orderAdapter;
    private FirebaseFirestore db;
    private TextView orderEmptyMessage;
    private Spinner statusFilter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ShimmerFrameLayout shimmerFrameLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Order History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        orderRecycler = findViewById(R.id.order_recycler);
        orderEmptyMessage = findViewById(R.id.orderEmptyMessage);
        statusFilter = findViewById(R.id.statusFilter);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        shimmerFrameLayout = findViewById(R.id.shimmerLayout);

        swipeRefreshLayout.setOnRefreshListener(() -> {
            String selectedStatus = statusFilter.getSelectedItem().toString();
            loadOrders(selectedStatus);
        });

        orderList = new ArrayList<>();
        orderAdapter = new OrderAdapter(this, orderList);
        orderRecycler.setLayoutManager(new LinearLayoutManager(this));
        orderRecycler.setAdapter(orderAdapter);


        db = FirebaseFirestore.getInstance();

        setupFilterSpinner();
    }

    private void setupFilterSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"All", "Pending", "Delivered"});

        statusFilter.setAdapter(adapter);

        statusFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selectedStatus = parent.getItemAtPosition(position).toString();
                loadOrders(selectedStatus);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void loadOrders(String status) {
        shimmerFrameLayout.setVisibility(View.VISIBLE);
        shimmerFrameLayout.startShimmer();
        orderRecycler.setVisibility(View.GONE);
        orderEmptyMessage.setVisibility(View.GONE);

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("users").document(userId).collection("orders")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    orderList.clear();
                    for (DocumentSnapshot doc : querySnapshot) {
                        OrderModel order = doc.toObject(OrderModel.class);
                        if (order != null) {
                            if (!status.equals("All") && !order.getStatus().equalsIgnoreCase(status)) {
                                continue;
                            }
                            orderList.add(order);
                        }
                    }

                    Collections.sort(orderList, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
                    orderAdapter.notifyDataSetChanged();

                    if (orderList.isEmpty()) {
                        orderEmptyMessage.setVisibility(View.VISIBLE);
                    } else {
                        orderRecycler.setVisibility(View.VISIBLE);
                    }

                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load orders: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
