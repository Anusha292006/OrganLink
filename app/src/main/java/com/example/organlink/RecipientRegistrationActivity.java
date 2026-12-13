
package com.example.organlink;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RecipientRegistrationActivity extends AppCompatActivity {

    EditText name, age, email, phone, city;
    EditText hospital, doctor;
    EditText password, confirmPassword;

    RadioGroup organGroup;
    CheckBox consent;
    Button submit;

    OrganLinkDatabase databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipient_registration);

        name = findViewById(R.id.etRecipientName);
        age = findViewById(R.id.etRecipientAge);
        email = findViewById(R.id.etRecipientEmail);
        phone = findViewById(R.id.etRecipientPhone);
        city = findViewById(R.id.etRecipientCity);

        password = findViewById(R.id.etRecipientPassword);
        confirmPassword =
                findViewById(R.id.etRecipientConfirmPassword);

        hospital = findViewById(R.id.etHospital);
        doctor = findViewById(R.id.etDoctor);

        organGroup = findViewById(R.id.rgRequiredOrgan);
        consent = findViewById(R.id.cbRecipientConsent);
        submit = findViewById(R.id.btnSubmitRecipient);

        databaseHelper = new OrganLinkDatabase(this);

        submit.setOnClickListener(v -> saveRecipient());
    }

    private void saveRecipient() {

        String nameValue = name.getText().toString().trim();
        String ageText = age.getText().toString().trim();
        String emailValue = email.getText().toString().trim();
        String phoneValue = phone.getText().toString().trim();
        String cityValue = city.getText().toString().trim();

        String passwordValue = password.getText().toString();
        String confirmValue = confirmPassword.getText().toString();

        String hospitalValue = hospital.getText().toString().trim();
        String doctorValue = doctor.getText().toString().trim();

        if (nameValue.isEmpty() || ageText.isEmpty()
                || emailValue.isEmpty() || phoneValue.isEmpty()
                || cityValue.isEmpty() || hospitalValue.isEmpty()
                || passwordValue.isEmpty() || confirmValue.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all required details",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(emailValue).matches()) {
            email.setError("Enter a valid email");
            return;
        }

        int ageValue;

        try {
            ageValue = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            age.setError("Enter a valid age");
            return;
        }

        if (ageValue <= 0 || ageValue > 120) {
            age.setError("Enter a valid age");
            return;
        }

        if (passwordValue.length() < 8) {
            password.setError("Password must have at least 8 characters");
            return;
        }

        if (!passwordValue.equals(confirmValue)) {
            confirmPassword.setError("Passwords do not match");
            return;
        }

        int selectedId = organGroup.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this,
                    "Please select the required organ",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!consent.isChecked()) {
            Toast.makeText(this,
                    "Please accept the consent information",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedOrgan = findViewById(selectedId);
        String organValue = selectedOrgan.getText().toString();

        SQLiteDatabase db = null;

        try {
            String[] passwordData =
                    PasswordUtils.hashPassword(passwordValue);

            ContentValues values = new ContentValues();

            values.put("name", nameValue);
            values.put("age", ageValue);
            values.put("email", emailValue);
            values.put("phone", phoneValue);
            values.put("city", cityValue);
            values.put("organNeeded", organValue);
            values.put("hospital", hospitalValue);
            values.put("doctor", doctorValue);
            values.put("passwordHash", passwordData[0]);
            values.put("passwordSalt", passwordData[1]);

            db = databaseHelper.getWritableDatabase();

            long result = db.insert("Recipients", null, values);

            if (result != -1) {

                Toast.makeText(this,
                        "Recipient registration successful!",
                        Toast.LENGTH_LONG).show();

                clearForm();

            } else {
                Toast.makeText(this,
                        "This email is already registered.",
                        Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "Registration error: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    private void clearForm() {
        name.setText("");
        age.setText("");
        email.setText("");
        phone.setText("");
        city.setText("");
        password.setText("");
        confirmPassword.setText("");
        hospital.setText("");
        doctor.setText("");

        organGroup.clearCheck();
        consent.setChecked(false);
    }
}
