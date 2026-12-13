
package com.example.organlink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnDonor, btnDonorLogin;
    Button btnRecipient, btnRecipientLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnDonor = findViewById(R.id.btnDonor);
        btnDonorLogin = findViewById(R.id.btnDonorLogin);
        btnRecipient = findViewById(R.id.btnRecipient);
        btnRecipientLogin = findViewById(R.id.btnRecipientLogin);

        btnDonor.setOnClickListener(v ->
                startActivity(new Intent(this,
                        DonorRegistrationActivity.class)));

        btnDonorLogin.setOnClickListener(v ->
                startActivity(new Intent(this,
                        DonorLoginActivity.class)));

        btnRecipient.setOnClickListener(v ->
                startActivity(new Intent(this,
                        RecipientRegistrationActivity.class)));

        btnRecipientLogin.setOnClickListener(v ->
                startActivity(new Intent(this,
                        RecipientLoginActivity.class)));
    }
}
