
package com.example.organlink;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RecipientLoginActivity extends AppCompatActivity {

    EditText email, password;
    Button loginButton;
    OrganLinkDatabase databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipient_login);

        email = findViewById(R.id.etRecipientLoginEmail);
        password = findViewById(R.id.etRecipientLoginPassword);
        loginButton = findViewById(R.id.btnRecipientLogin);

        databaseHelper = new OrganLinkDatabase(this);

        loginButton.setOnClickListener(v -> loginRecipient());
    }

    private void loginRecipient() {

        String enteredEmail = email.getText().toString().trim();
        String enteredPassword = password.getText().toString();

        if (enteredEmail.isEmpty() || enteredPassword.isEmpty()) {
            Toast.makeText(this,
                    "Please enter email and password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(
                    "SELECT id, passwordHash, passwordSalt FROM Recipients WHERE email = ? COLLATE NOCASE",
                    new String[]{enteredEmail}
            );

            if (cursor.moveToFirst()) {

                int recipientId = cursor.getInt(0);
                String storedHash = cursor.getString(1);
                String storedSalt = cursor.getString(2);

                if (storedHash != null && storedSalt != null &&
                        PasswordUtils.verifyPassword(
                                enteredPassword, storedHash, storedSalt)) {

                    Intent intent = new Intent(
                            RecipientLoginActivity.this,
                            RecipientDashboardActivity.class
                    );

                    intent.putExtra("recipientId", recipientId);
                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(this,
                            "Invalid email or password",
                            Toast.LENGTH_SHORT).show();
                }

            } else {
                Toast.makeText(this,
                        "Invalid email or password",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this,
                    "Login error: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }
}
