package com.example.opticals;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class AuthFragment extends Fragment {

    private EditText inputPhone, inputOTP;
    private Button btnSendOTP;
    private String verificationId;
    private FirebaseAuth mAuth;

    public AuthFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auth, container, false);

        inputPhone = view.findViewById(R.id.inputPhone);
        inputOTP = view.findViewById(R.id.inputOtp);
        btnSendOTP = view.findViewById(R.id.btnAuthAction); // Assuming it's reused from login layout

        inputOTP.setVisibility(View.GONE); // Initially hide OTP

        mAuth = FirebaseAuth.getInstance();

        btnSendOTP.setOnClickListener(v -> {
            String phone = inputPhone.getText().toString().trim();

            if (verificationId == null) {
                if (TextUtils.isEmpty(phone) || phone.length() != 10) {
                    Toast.makeText(getContext(), "Enter valid 10-digit phone number", Toast.LENGTH_SHORT).show();
                    return;
                }
                sendVerificationCode(phone);
            } else {
                String code = inputOTP.getText().toString().trim();
                if (TextUtils.isEmpty(code)) {
                    Toast.makeText(getContext(), "Enter OTP", Toast.LENGTH_SHORT).show();
                    return;
                }
                verifyCode(code);
            }
        });

        return view;
    }

    private void sendVerificationCode(String phone) {
        if (getActivity() == null) return;

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(mAuth)
                .setPhoneNumber("+91" + phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(getActivity())
                .setCallbacks(mCallbacks)
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private final PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                @Override
                public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                    signInWithCredential(credential);
                }

                @Override
                public void onVerificationFailed(@NonNull FirebaseException e) {
                    Toast.makeText(getContext(), "Verification Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onCodeSent(@NonNull String id, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                    verificationId = id;
                    inputOTP.setVisibility(View.VISIBLE);
                    btnSendOTP.setText("Verify OTP");
                    Toast.makeText(getContext(), "OTP sent successfully", Toast.LENGTH_SHORT).show();
                }
            };

    private void verifyCode(String code) {
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
        signInWithCredential(credential);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(getContext(), "Login Successful", Toast.LENGTH_SHORT).show();
                        if (getActivity() != null) {
                            startActivity(new Intent(getActivity(), MainActivity.class));
                            getActivity().finish();
                        }
                    } else {
                        Toast.makeText(getContext(), "Incorrect OTP or Login Failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
