package bd.edu.seu;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import bd.edu.seu.models.User;

public class RegisterActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    // Demo-only client-side check: anyone with the app can read this value,
    // so it is not real security. Production admin access needs Firebase
    // custom claims plus Realtime Database rules enforced on the server.
    private static final String ADMIN_SECRET_KEY = "TEACHER123";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        mAuth = FirebaseAuth.getInstance();
        EditText etName = findViewById(R.id.regName);
        EditText etPass = findViewById(R.id.regPass);
        EditText etEmail = findViewById(R.id.regEmail);
        RadioGroup rgGender = findViewById(R.id.regGenderGroup);
        CheckBox cbAdmin = findViewById(R.id.cbAdmin);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoToLogin = findViewById(R.id.tvGoToLogin);
        EditText etAdminSecret = findViewById(R.id.etAdminKey);

        cbAdmin.setOnCheckedChangeListener((buttonView, isChecked) ->
                etAdminSecret.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        tvGoToLogin.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString();
            int genderId = rgGender.getCheckedRadioButtonId();
            if (name.isEmpty()) {
                etName.setError("Name is required");
                etName.requestFocus();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email address");
                etEmail.requestFocus();
                return;
            }
            if (pass.length() < 6) {
                etPass.setError("Password must be at least 6 characters");
                etPass.requestFocus();
                return;
            }
            if (genderId == -1) {
                Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show();
                return;
            }
            String role = "user";
            if (cbAdmin.isChecked()) {
                if (etAdminSecret.getText().toString().trim()
                        .equalsIgnoreCase(ADMIN_SECRET_KEY)) {
                    role = "admin";
                } else {
                    etAdminSecret.setError("Incorrect admin key");
                    etAdminSecret.requestFocus();
                    return;
                }
            }
            RadioButton selectedGender = findViewById(genderId);
            String gender = selectedGender.getText().toString();
            String finalRole = role;
            btnRegister.setEnabled(false);
            mAuth.createUserWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(res -> {
                        String uid = mAuth.getUid();
                        if (uid == null) {
                            btnRegister.setEnabled(true);
                            Toast.makeText(this, "Registration failed. Try again.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        User user = new User(uid, name, email, gender, finalRole);
                        FirebaseDatabase.getInstance().getReference("users").child(uid)
                                .setValue(user)
                                .addOnSuccessListener(c -> {
                                    Toast.makeText(RegisterActivity.this,
                                            "Successfully registered", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(RegisterActivity.this,
                                            "admin".equals(finalRole)
                                                    ? AdminActivity.class : MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(a -> {
                                    btnRegister.setEnabled(true);
                                    Toast.makeText(RegisterActivity.this,
                                            "Account created, but profile save failed. Try logging in.",
                                            Toast.LENGTH_LONG).show();
                                });
                    })
                    .addOnFailureListener(b -> {
                        btnRegister.setEnabled(true);
                        Toast.makeText(RegisterActivity.this,
                                "Registration failed: " + b.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
