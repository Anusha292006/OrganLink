
package com.example.organlink;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DonorLoginActivity extends AppCompatActivity {

    EditText email, password;
    Button loginButton;
    OrganLinkDatabase databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_login);

        email = findViewById(R.id.etLoginEmail);
        password = findViewById(R.id.etLoginPassword);
        loginButton = findViewById(R.id.btnDonorLogin);

        databaseHelper = new OrganLinkDatabase(this);

        loginButton.setOnClickListener(v -> loginDonor());
    }

    private void loginDonor() {

        String enteredEmail = email.getText().toString().trim();
        String enteredPassword = password.getText().toString();

        if (enteredEmail.isEmpty() || enteredPassword.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter email and password",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;

        try {

            cursor = db.rawQuery(
                    "SELECT id, passwordHash, passwordSalt " +
                            "FROM Donors WHERE email = ? COLLATE NOCASE",
                    new String[]{enteredEmail}
            );

            if (cursor.moveToFirst()) {

                int donorId = cursor.getInt(0);
                String storedHash = cursor.getString(1);
                String storedSalt = cursor.getString(2);

                if (storedHash != null &&
                        storedSalt != null &&
                        PasswordUtils.verifyPassword(
                                enteredPassword,
                                storedHash,
                                storedSalt
                        )) {

                    // Open Donor Dashboard
                    Intent intent = new Intent(
                            DonorLoginActivity.this,
                            DonorDashboardActivity.class
                    );

                    // Pass the logged-in donor ID
                    intent.putExtra("donorId", donorId);

                    startActivity(intent);
                    finish();

                } else {

                    Toast.makeText(
                            this,
                            "Invalid email or password",
                            Toast.LENGTH_SHORT
                    ).show();
                }

            } else {

                Toast.makeText(
                        this,
                        "Invalid email or password",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Login error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

        } finally {

            if (cursor != null) {
                cursor.close();
            }

            db.close();
        }
    }
}
