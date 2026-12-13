
package com.example.organlink;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class DonorRegistrationActivity extends AppCompatActivity {

    EditText name, age, email, phone, city;
    EditText password, confirmPassword;

    CheckBox heart, kidney, liver, lungs;
    CheckBox pancreas, cornea, skin, bone, consent;

    Button submit;

    OrganLinkDatabase databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_registration);

        databaseHelper = new OrganLinkDatabase(this);

        name = findViewById(R.id.etDonorName);
        age = findViewById(R.id.etDonorAge);
        email = findViewById(R.id.etDonorEmail);
        phone = findViewById(R.id.etDonorPhone);
        city = findViewById(R.id.etDonorCity);

        password = findViewById(R.id.etDonorPassword);
        confirmPassword = findViewById(R.id.etDonorConfirmPassword);

        heart = findViewById(R.id.cbHeart);
        kidney = findViewById(R.id.cbKidney);
        liver = findViewById(R.id.cbLiver);
        lungs = findViewById(R.id.cbLungs);
        pancreas = findViewById(R.id.cbPancreas);
        cornea = findViewById(R.id.cbCornea);
        skin = findViewById(R.id.cbSkin);
        bone = findViewById(R.id.cbBone);

        consent = findViewById(R.id.cbConsent);
        submit = findViewById(R.id.btnSubmitDonor);

        submit.setOnClickListener(v -> saveDonorDetails());
    }

    private void saveDonorDetails() {

        String donorName = name.getText().toString().trim();
        String donorAge = age.getText().toString().trim();
        String donorEmail = email.getText().toString().trim();
        String donorPhone = phone.getText().toString().trim();
        String donorCity = city.getText().toString().trim();

        String donorPassword = password.getText().toString();
        String confirm = confirmPassword.getText().toString();

        if (donorName.isEmpty() || donorAge.isEmpty()
                || donorEmail.isEmpty() || donorPhone.isEmpty()
                || donorCity.isEmpty() || donorPassword.isEmpty()
                || confirm.isEmpty()) {

            showMessage("Please fill all required details");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(donorEmail).matches()) {
            showMessage("Please enter a valid email address");
            return;
        }

        int ageValue;

        try {
            ageValue = Integer.parseInt(donorAge);
            if (ageValue <= 0 || ageValue > 120) {
                showMessage("Please enter a valid age");
                return;
            }
        } catch (NumberFormatException e) {
            showMessage("Please enter a valid age");
            return;
        }

        if (donorPassword.length() < 8) {
            showMessage("Password must contain at least 8 characters");
            return;
        }

        if (!donorPassword.equals(confirm)) {
            showMessage("Passwords do not match");
            return;
        }

        ArrayList<String> organs = new ArrayList<>();

        if (heart.isChecked()) organs.add("Heart");
        if (kidney.isChecked()) organs.add("Kidneys");
        if (liver.isChecked()) organs.add("Liver");
        if (lungs.isChecked()) organs.add("Lungs");
        if (pancreas.isChecked()) organs.add("Pancreas");
        if (cornea.isChecked()) organs.add("Corneas");
        if (skin.isChecked()) organs.add("Skin");
        if (bone.isChecked()) organs.add("Bone");

        if (organs.isEmpty()) {
            showMessage("Please select an organ or tissue");
            return;
        }

        if (!consent.isChecked()) {
            showMessage("Please acknowledge the consent information");
            return;
        }

        try {
            String[] passwordData =
                    PasswordUtils.hashPassword(donorPassword);

            ContentValues values = new ContentValues();

            values.put("name", donorName);
            values.put("age", ageValue);
            values.put("email", donorEmail);
            values.put("phone", donorPhone);
            values.put("city", donorCity);
            values.put("organs",
                    android.text.TextUtils.join(", ", organs));
            values.put("passwordHash", passwordData[0]);
            values.put("passwordSalt", passwordData[1]);

            SQLiteDatabase db = databaseHelper.getWritableDatabase();

            submit.setEnabled(false);

            long result = db.insert("Donors", null, values);

            db.close();
            submit.setEnabled(true);

            if (result != -1) {

                showMessage("Donor registered successfully!");

                name.setText("");
                age.setText("");
                email.setText("");
                phone.setText("");
                city.setText("");
                password.setText("");
                confirmPassword.setText("");

                heart.setChecked(false);
                kidney.setChecked(false);
                liver.setChecked(false);
                lungs.setChecked(false);
                pancreas.setChecked(false);
                cornea.setChecked(false);
                skin.setChecked(false);
                bone.setChecked(false);
                consent.setChecked(false);

            } else {
                showMessage("This email is already registered");
            }

        } catch (Exception e) {

            submit.setEnabled(true);
            showMessage("Registration error: " + e.getMessage());
        }
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
