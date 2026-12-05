
package com.example.apex;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etFullName, etEmail, etPhone;
    EditText etPassword, etConfirmPassword;

    Button btnCreateAccount;
    TextView tvLogin;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        databaseHelper = new DatabaseHelper(this);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        tvLogin = findViewById(R.id.tvLogin);

        tvLogin.setOnClickListener(v -> finish());

        btnCreateAccount.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // STUDENT 3 - Validate registration inputs
        String error = InputValidator.validateRegistration(
                name,
                email,
                phone,
                password,
                confirmPassword
        );
        if (error != null) {
            showError(error);
            return;
        }

        // STUDENT 3 - Check duplicate email
        if (databaseHelper.emailExists(email)) {
            showError("This email is already registered");
            return;
        }

        // Existing registration query
        boolean inserted = databaseHelper.registerUser(
                name,
                email,
                password,
                phone
        );

        if (inserted) {
            new AlertDialog.Builder(this)
                    .setTitle("Success!")
                    .setMessage("Your account has been created successfully.")
                    .setPositiveButton("OK", (dialog, which) -> finish())
                    .show();
        } else {
            showError("Email already exists or registration failed");
        }
    }

    // Error dialog
    private void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Registration Error")
                .setMessage(message)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Try Again", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }
}
