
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

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public class DonorDashboardActivity extends AppCompatActivity {

    TextView tvDonorName;
    TextView tvDonorAge;
    TextView tvDonorEmail;
    TextView tvDonorPhone;
    TextView tvDonorCity;
    TextView tvDonorOrgans;

    TextView tvRecipientCount;

    LinearLayout recipientListContainer;

    OrganLinkDatabase databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_dashboard);

        tvDonorName = findViewById(R.id.tvDonorName);
        tvDonorAge = findViewById(R.id.tvDonorAge);
        tvDonorEmail = findViewById(R.id.tvDonorEmail);
        tvDonorPhone = findViewById(R.id.tvDonorPhone);
        tvDonorCity = findViewById(R.id.tvDonorCity);
        tvDonorOrgans = findViewById(R.id.tvDonorOrgans);

        tvRecipientCount = findViewById(R.id.tvRecipientCount);
        recipientListContainer =
                findViewById(R.id.recipientListContainer);

        databaseHelper = new OrganLinkDatabase(this);

        int donorId = getIntent().getIntExtra("donorId", -1);

        if (donorId == -1) {
            Toast.makeText(this,
                    "Donor details not found. Please log in again.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadDonorDetails(donorId);
        loadRecipientRequests(donorId);
    }

    // Load logged-in donor profile
    private void loadDonorDetails(int donorId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;

        try {

            cursor = db.rawQuery(
                    "SELECT name, age, email, phone, city, organs " +
                            "FROM Donors WHERE id = ?",
                    new String[]{String.valueOf(donorId)}
            );

            if (cursor.moveToFirst()) {

                tvDonorName.setText(
                        "Name: " + getValue(cursor, 0));

                tvDonorAge.setText(
                        "Age: " + getValue(cursor, 1));

                tvDonorEmail.setText(
                        "Email: " + getValue(cursor, 2));

                tvDonorPhone.setText(
                        "Phone: " + getValue(cursor, 3));

                tvDonorCity.setText(
                        "City: " + getValue(cursor, 4));

                tvDonorOrgans.setText(
                        "Registered Organs: " + getValue(cursor, 5));

            } else {

                Toast.makeText(this,
                        "Donor record not found.",
                        Toast.LENGTH_LONG).show();
                finish();
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "Error loading donor details: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } finally {

            if (cursor != null) {
                cursor.close();
            }

            db.close();
        }
    }

    // Load only recipients who need the donor's registered organs
    private void loadRecipientRequests(int donorId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor donorCursor = null;
        Cursor recipientCursor = null;

        try {

            // Get organs registered by the logged-in donor
            donorCursor = db.rawQuery(
                    "SELECT organs FROM Donors WHERE id = ?",
                    new String[]{String.valueOf(donorId)}
            );

            if (!donorCursor.moveToFirst()) {
                showEmptyRecipientMessage("Donor record not found.");
                return;
            }

            String donorOrgans = donorCursor.getString(0);

            donorCursor.close();
            donorCursor = null;

            if (donorOrgans == null ||
                    donorOrgans.trim().isEmpty()) {

                showEmptyRecipientMessage(
                        "No organs registered in your donor profile."
                );
                return;
            }

            // Convert comma-separated organ names into a set
            Set<String> organSet = new LinkedHashSet<>();

            String[] organsArray = donorOrgans.split(",");

            for (String item : organsArray) {

                String value = item.trim().toLowerCase(
                        Locale.ROOT
                );

                if (!value.isEmpty()) {
                    organSet.add(value);
                }
            }

            if (organSet.isEmpty()) {
                showEmptyRecipientMessage(
                        "No registered organs found."
                );
                return;
            }

            // Create SQL placeholders
            StringBuilder placeholders = new StringBuilder();

            for (int i = 0; i < organSet.size(); i++) {

                if (i > 0) {
                    placeholders.append(",");
                }

                placeholders.append("?");
            }

            String[] selectionArgs =
                    organSet.toArray(new String[0]);

            // Retrieve only matching recipient requests
            recipientCursor = db.rawQuery(
                    "SELECT name, age, city, organNeeded " +
                            "FROM Recipients " +
                            "WHERE LOWER(TRIM(organNeeded)) IN (" +
                            placeholders + ") " +
                            "ORDER BY id DESC",
                    selectionArgs
            );

            recipientListContainer.removeAllViews();

            int matchingCount = recipientCursor.getCount();

            tvRecipientCount.setText(
                    "Matching Recipient Requests: " + matchingCount
            );

            if (matchingCount == 0) {

                showEmptyRecipientMessage(
                        "No recipient requests found for your registered organs."
                );

                return;
            }

            // Display each matching recipient
            while (recipientCursor.moveToNext()) {

                String recipientName =
                        getValue(recipientCursor, 0);

                String recipientAge =
                        getValue(recipientCursor, 1);

                String recipientCity =
                        getValue(recipientCursor, 2);

                String requiredOrgan =
                        getValue(recipientCursor, 3);

                addRecipientCard(
                        recipientName,
                        recipientAge,
                        recipientCity,
                        requiredOrgan
                );
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "Error loading recipient requests: " +
                            e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } finally {

            if (donorCursor != null) {
                donorCursor.close();
            }

            if (recipientCursor != null) {
                recipientCursor.close();
            }

            db.close();
        }
    }

    // Display one matching recipient card
    private void addRecipientCard(
            String recipientName,
            String recipientAge,
            String recipientCity,
            String requiredOrgan) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);

        GradientDrawable background =
                new GradientDrawable();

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

        title.setText("❤️ " + recipientName);
        title.setTextSize(19);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF008F83);

        card.addView(title);

        addDetail(card, "Age: " + recipientAge);
        addDetail(card, "City: " + recipientCity);
        addDetail(card, "Required Organ: " + requiredOrgan);

        TextView status = new TextView(this);

        status.setText("Status: Registered (Demo)");
        status.setTextSize(13);
        status.setTextColor(0xFF287B73);
        status.setPadding(0, 10, 0, 0);

        card.addView(status);

        recipientListContainer.addView(card);
    }

    // Add recipient details to the card
    private void addDetail(
            LinearLayout card,
            String value) {

        TextView detail = new TextView(this);

        detail.setText(value);
        detail.setTextSize(15);
        detail.setTextColor(0xFF18323D);
        detail.setPadding(0, 8, 0, 4);

        card.addView(detail);
    }

    // Show a message when no matching recipient exists
    private void showEmptyRecipientMessage(String message) {

        recipientListContainer.removeAllViews();

        tvRecipientCount.setText(
                "Matching Recipient Requests: 0"
        );

        TextView emptyMessage = new TextView(this);

        emptyMessage.setText(message);
        emptyMessage.setTextSize(15);
        emptyMessage.setTextColor(0xFF60777B);
        emptyMessage.setPadding(12, 16, 12, 16);

        recipientListContainer.addView(emptyMessage);
    }

    // Safely read database values
    private String getValue(
            Cursor cursor,
            int columnIndex) {

        String value = cursor.getString(columnIndex);

        if (value == null || value.trim().isEmpty()) {
            return "Not provided";
        }

        return value;
    }
}
