package com.example.opticals;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText inputName, inputEmail, inputPassword;
    private RadioGroup genderGroup;
    private Button btnAuthAction;
    private TextView toggleAuthMode;
    private boolean isLoginMode = true;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() != null) {
            goToMain();
        }

        inputName = findViewById(R.id.inputName);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        genderGroup = findViewById(R.id.genderGroup);
        btnAuthAction = findViewById(R.id.btnAuthAction);
        toggleAuthMode = findViewById(R.id.toggleAuthMode);

        btnAuthAction.setOnClickListener(v -> {
            String email = inputEmail.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();
            String name = inputName.getText().toString().trim();
            int selectedGenderId = genderGroup.getCheckedRadioButtonId();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || (!isLoginMode && (TextUtils.isEmpty(name) || selectedGenderId == -1))) {
                Toast.makeText(this, "Enter all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isLoginMode) {
                loginUser(email, password);
            } else {
                String gender = ((RadioButton) findViewById(selectedGenderId)).getText().toString().toLowerCase();
                registerUser(name, email, password, gender);
            }
        });

        toggleAuthMode.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            btnAuthAction.setText(isLoginMode ? "Login" : "Register");
            toggleAuthMode.setText(isLoginMode ? "Don't have an account? Sign Up" : "Already have an account? Login");
            inputName.setVisibility(isLoginMode ? View.GONE : View.VISIBLE);
            genderGroup.setVisibility(isLoginMode ? View.GONE : View.VISIBLE);
        });

        // Hide name & gender by default in login mode
        inputName.setVisibility(View.GONE);
        genderGroup.setVisibility(View.GONE);
    }

    private void loginUser(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> goToMain())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void registerUser(String name, String email, String password, String gender) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    if (firebaseUser != null) {
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("name", name);
                        userMap.put("email", email);
                        userMap.put("gender", gender); // Save gender

                        FirebaseFirestore.getInstance().collection("users")
                                .document(firebaseUser.getUid())
                                .set(userMap, SetOptions.merge())
                                .addOnSuccessListener(unused -> goToMain())
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Profile setup failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void goToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}
