package com.example.opticals;

import android.content.Intent;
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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {

    TextView userEmail, userName;
    ImageView profileImage;
    Button logoutBtn, editProfileBtn;

    Button btnManageOrders;

    public ProfileFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        userEmail = view.findViewById(R.id.userEmail);
        userName = view.findViewById(R.id.userName);
        profileImage = view.findViewById(R.id.profileImage);
        logoutBtn = view.findViewById(R.id.logoutBtn);
        editProfileBtn = view.findViewById(R.id.editProfileBtn);
        btnManageOrders = view.findViewById(R.id.btnManageOrders);

        btnManageOrders.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), OrderHistoryActivity.class);
            startActivity(intent);
        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            userEmail.setText(user.getEmail());

            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            String imageUrl = documentSnapshot.getString("profileImageUrl");
                            String gender = documentSnapshot.getString("gender");

                            userName.setText(name != null ? name : "No name");

                            if (imageUrl != null && !imageUrl.isEmpty()) {
                                Glide.with(this).load(imageUrl).into(profileImage);
                            } else {
                                // Show default image based on gender
                                if ("male".equalsIgnoreCase(gender)) {
                                    profileImage.setImageResource(R.drawable.ic_male_default);
                                } else if ("female".equalsIgnoreCase(gender)) {
                                    profileImage.setImageResource(R.drawable.ic_female_default);
                                } else {
                                    profileImage.setImageResource(R.drawable.ic_placeholder);
                                }
                            }
                        } else {
                            userName.setText("No profile found");
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Failed to fetch profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            userEmail.setText("Unknown");
            userName.setText("Guest");
        }

        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Toast.makeText(getContext(), "Logged out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        editProfileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileFragment.this.getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        return view;
    }
}
