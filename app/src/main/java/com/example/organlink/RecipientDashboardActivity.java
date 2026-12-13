
package com.example.organlink;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RecipientDashboardActivity extends AppCompatActivity {

    TextView name, age, email, phone, city;
    TextView organ, hospital, doctor;

    LinearLayout donorListContainer;

    OrganLinkDatabase databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipient_dashboard);

        name = findViewById(R.id.tvRecipientName);
        age = findViewById(R.id.tvRecipientAge);
        email = findViewById(R.id.tvRecipientEmail);
        phone = findViewById(R.id.tvRecipientPhone);
        city = findViewById(R.id.tvRecipientCity);

        organ = findViewById(R.id.tvRequiredOrgan);
        hospital = findViewById(R.id.tvRecipientHospital);
        doctor = findViewById(R.id.tvRecipientDoctor);

        donorListContainer = findViewById(R.id.donorListContainer);

        databaseHelper = new OrganLinkDatabase(this);

        int recipientId = getIntent().getIntExtra("recipientId", -1);

        if (recipientId == -1) {
            Toast.makeText(this,
                    "Recipient details not found",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadRecipientDetails(recipientId);
        loadDonorRecords(recipientId);
    }

    // Load the logged-in recipient's profile
    private void loadRecipientDetails(int recipientId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(
                    "SELECT name, age, email, phone, city, " +
                            "organNeeded, hospital, doctor " +
                            "FROM Recipients WHERE id = ?",
                    new String[]{String.valueOf(recipientId)}
            );

            if (cursor.moveToFirst()) {

                name.setText("Name: " + getValue(cursor, 0));
                age.setText("Age: " + getValue(cursor, 1));
                email.setText("Email: " + getValue(cursor, 2));
                phone.setText("Phone: " + getValue(cursor, 3));
                city.setText("City: " + getValue(cursor, 4));

                String requiredOrgan = getValue(cursor, 5);
                organ.setText("Required Organ: " + requiredOrgan);

                hospital.setText("Hospital: " + getValue(cursor, 6));
                doctor.setText("Doctor: " + getValue(cursor, 7));

            } else {
                Toast.makeText(this,
                        "Recipient record not found",
                        Toast.LENGTH_LONG).show();
                finish();
            }

        } catch (Exception e) {
            Toast.makeText(this,
                    "Error loading recipient: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            finish();

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    // Load only donors who registered the required organ
    private void loadDonorRecords(int recipientId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor recipientCursor = null;
        Cursor donorCursor = null;

        try {

            // Find the organ required by this recipient
            recipientCursor = db.rawQuery(
                    "SELECT organNeeded FROM Recipients WHERE id = ?",
                    new String[]{String.valueOf(recipientId)}
            );

            if (!recipientCursor.moveToFirst()) {
                showEmptyMessage("Recipient request not found.");
                return;
            }

            String requiredOrgan = recipientCursor.getString(0);

            if (requiredOrgan == null || requiredOrgan.trim().isEmpty()) {
                showEmptyMessage("Required organ information is unavailable.");
                return;
            }

            recipientCursor.close();
            recipientCursor = null;

            // Match complete organ names, not partial words
            String organPattern = "%," +
                    requiredOrgan.trim().toLowerCase().replace(" ", "") +
                    ",%";

            donorCursor = db.rawQuery(
                    "SELECT name, age, city, organs " +
                            "FROM Donors " +
                            "WHERE (',' || LOWER(REPLACE(organs, ' ', '')) || ',') LIKE ? " +
                            "ORDER BY id DESC",
                    new String[]{organPattern}
            );

            donorListContainer.removeAllViews();

            if (donorCursor.getCount() == 0) {

                showEmptyMessage(
                        "No donor records registered for " +
                                requiredOrgan + " yet."
                );

                return;
            }

            while (donorCursor.moveToNext()) {

                String donorName = getValue(donorCursor, 0);
                String donorAge = getValue(donorCursor, 1);
                String donorCity = getValue(donorCursor, 2);
                String donorOrgans = getValue(donorCursor, 3);

                addDonorCard(
                        donorName,
                        donorAge,
                        donorCity,
                        donorOrgans
                );
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "Error loading donor records: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } finally {

            if (recipientCursor != null) {
                recipientCursor.close();
            }

            if (donorCursor != null) {
                donorCursor.close();
            }

            db.close();
        }
    }

    // Create a card for each matching donor
    private void addDonorCard(
            String donorName,
            String donorAge,
            String donorCity,
            String donorOrgans) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);

        GradientDrawable background = new GradientDrawable();
        background.setColor(0xFFFFFFFF);
        background.setCornerRadius(18);
        background.setStroke(2, 0xFFD5E5E2);

        card.setBackground(background);
        card.setElevation(3);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 14);
        card.setLayoutParams(params);

        TextView title = new TextView(this);
        title.setText("❤️ " + donorName);
        title.setTextSize(19);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF008F83);

        card.addView(title);

        addDetail(card, "Age: " + donorAge);
        addDetail(card, "City: " + donorCity);
        addDetail(card, "Registered organs: " + donorOrgans);

        TextView status = new TextView(this);
        status.setText("Status: Registered (Demo)");
        status.setTextSize(13);
        status.setTextColor(0xFF287B73);
        status.setPadding(0, 10, 0, 0);

        card.addView(status);

        donorListContainer.addView(card);
    }

    // Add donor information to the card
    private void addDetail(LinearLayout card, String value) {

        TextView detail = new TextView(this);
        detail.setText(value);
        detail.setTextSize(15);
        detail.setTextColor(0xFF18323D);
        detail.setPadding(0, 8, 0, 4);

        card.addView(detail);
    }

    // Display message when there are no matching donors
    private void showEmptyMessage(String message) {

        donorListContainer.removeAllViews();

        TextView emptyMessage = new TextView(this);
        emptyMessage.setText(message);
        emptyMessage.setTextSize(15);
        emptyMessage.setTextColor(0xFF60777B);
        emptyMessage.setPadding(12, 16, 12, 16);

        donorListContainer.addView(emptyMessage);
    }

    // Handle null or empty database values
    private String getValue(Cursor cursor, int columnIndex) {

        String value = cursor.getString(columnIndex);

        if (value == null || value.trim().isEmpty()) {
            return "Not provided";
        }

        return value;
    }
}
