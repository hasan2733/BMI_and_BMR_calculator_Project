package bd.edu.seu;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import bd.edu.seu.models.User;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseDatabase mDatabase;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance();

        EditText etEmail = findViewById(R.id.loginEmail);
        EditText etPass = findViewById(R.id.loginPass);
        btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        Button btnGoToRegister = findViewById(R.id.btnGoToRegister);

        tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        btnGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString();
            if (email.isEmpty()) {
                etEmail.setError("Email is required");
                etEmail.requestFocus();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email address");
                etEmail.requestFocus();
                return;
            }
            if (pass.isEmpty()) {
                etPass.setError("Password is required");
                etPass.requestFocus();
                return;
            }
            btnLogin.setEnabled(false);
            mAuth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(res -> checkRole(mAuth.getUid()))
                    .addOnFailureListener(e -> {
                        btnLogin.setEnabled(true);
                        Toast.makeText(LoginActivity.this,
                                "Login failed. Check your email and password.",
                                Toast.LENGTH_SHORT).show();
                    });
        });

        if (mAuth.getCurrentUser() != null) {
            btnLogin.setEnabled(false);
            checkRole(mAuth.getUid());
        }
    }

    private void checkRole(String uid) {
        if (uid == null) {
            btnLogin.setEnabled(true);
            return;
        }
        mDatabase.getReference("users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        User user = snapshot.getValue(User.class);
                        if (user == null) {
                            btnLogin.setEnabled(true);
                            Toast.makeText(LoginActivity.this,
                                    "User profile not found. Please register again.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Intent intent = new Intent(LoginActivity.this,
                                "admin".equalsIgnoreCase(user.getRole())
                                        ? AdminActivity.class : MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        btnLogin.setEnabled(true);
                        Toast.makeText(LoginActivity.this,
                                "Could not load your profile. Try again.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
