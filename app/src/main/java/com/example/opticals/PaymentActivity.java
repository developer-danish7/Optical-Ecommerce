package com.example.opticals;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

public class PaymentActivity extends AppCompatActivity {

    private RadioGroup paymentOptions;
    private Button btnProceed;
    private int totalAmount;

    private ActivityResultLauncher<Intent> upiPaymentLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        paymentOptions = findViewById(R.id.paymentOptions);
        btnProceed = findViewById(R.id.btnProceed);

        totalAmount = getIntent().getIntExtra("total", 0);

        // 🔄 Register ActivityResultLauncher
        upiPaymentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String response = result.getData().getStringExtra("response");
                        if (response == null) response = "";

                        boolean paymentSuccess = false;

                        String[] responseParams = response.split("&");
                        for (String param : responseParams) {
                            String[] keyValue = param.split("=");
                            if (keyValue.length >= 2 && keyValue[0].equalsIgnoreCase("status")) {
                                if (keyValue[1].equalsIgnoreCase("success")) {
                                    paymentSuccess = true;
                                    break;
                                }
                            }
                        }

                        if (paymentSuccess) {
                            Intent intent = new Intent(this, ConfirmationActivity.class);
                            intent.putExtra("total", totalAmount);
                            intent.putExtra("method", "UPI");
                            startActivity(intent);
                        } else {
                            Toast.makeText(this, "Payment Failed or Cancelled", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "No response from UPI app", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        btnProceed.setOnClickListener(v -> {
            int selectedId = paymentOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Select a payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedOption = findViewById(selectedId);
            String paymentMethod = selectedOption.getText().toString();

            if (paymentMethod.equals("UPI (GPay/PhonePe)")) {
                payUsingUPI("mohammeddanish5999-1@okaxis", "Opticals", "Order Payment", String.valueOf(totalAmount));
            } else if (paymentMethod.equals("Cash on Delivery")) {
                Intent intent = new Intent(this, ConfirmationActivity.class);
                intent.putExtra("total", totalAmount);
                intent.putExtra("method", "Cash on Delivery");
                startActivity(intent);
            }
        });
    }

    private void payUsingUPI(String upiId, String name, String note, String amount) {
        Uri uri = new Uri.Builder()
                .scheme("upi")
                .authority("pay")
                .appendQueryParameter("pa", upiId)
                .appendQueryParameter("pn", name)
                .appendQueryParameter("tn", note)
                .appendQueryParameter("am", amount)
                .appendQueryParameter("cu", "INR")
                .build();

        Intent upiIntent = new Intent(Intent.ACTION_VIEW);
        upiIntent.setData(uri);

        PackageManager packageManager = getPackageManager();
        List<ResolveInfo> resolveInfos = packageManager.queryIntentActivities(upiIntent, 0);

        List<Intent> targetedIntents = new ArrayList<>();
        for (ResolveInfo info : resolveInfos) {
            String packageName = info.activityInfo.packageName;
            Log.d("UPIApp", "Found app: " + packageName);
            if (packageName.equals("com.google.android.apps.nbu.paisa.user") ||
                    packageName.equals("com.phonepe.app")) {
                Intent targeted = new Intent(Intent.ACTION_VIEW);
                targeted.setData(uri);
                targeted.setPackage(packageName);
                targetedIntents.add(targeted);
            }
        }

        if (targetedIntents.isEmpty()) {
            Toast.makeText(this, "GPay or PhonePe not installed", Toast.LENGTH_LONG).show();
        } else {
            Intent chooser = Intent.createChooser(targetedIntents.remove(0), "Pay with");
            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, targetedIntents.toArray(new Parcelable[0]));
            upiPaymentLauncher.launch(chooser);
        }
    }
}
