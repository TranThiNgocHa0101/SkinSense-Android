package com.example.skinsense.Login;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.skinsense.data.User;
import com.example.skinsense.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class sign extends AppCompatActivity {

    EditText editTextmobiphone, editTextemail, editTextusername, editTextpassword;
    Button buttonReg_sign, buttonSi_sign;
    FirebaseAuth mAuth;
    DatabaseReference databaseRef;

    @Override
    protected void onCreate(Bundle saveInstanceState) {
        super.onCreate(saveInstanceState);
        setContentView(R.layout.sign);

        // Ánh xạ view
        editTextmobiphone = findViewById(R.id.phoneSign);
        editTextemail = findViewById(R.id.emailSign);
        editTextusername = findViewById(R.id.UserSign);
        editTextpassword = findViewById(R.id.passSign);

        buttonReg_sign = findViewById(R.id.btnlo_sign);
        buttonSi_sign = findViewById(R.id.btnsi_sign);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference("Users");

        buttonReg_sign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String phone = editTextmobiphone.getText().toString().trim();
                String email = editTextemail.getText().toString().trim();
                String username = editTextusername.getText().toString().trim();
                String password = editTextpassword.getText().toString().trim();

                // Kiểm tra dữ liệu đầu vào
                if (TextUtils.isEmpty(phone) || TextUtils.isEmpty(email) ||
                        TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                    Toast.makeText(sign.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(sign.this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(sign.this, "Mật khẩu phải ≥ 6 ký tự", Toast.LENGTH_SHORT).show();
                    return;
                }

                Log.d("DEBUG", "Bắt đầu đăng ký Firebase...");
                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                // Lấy userId
                                String userId = mAuth.getCurrentUser().getUid();
                                // Mã hóa mật khẩu để lưu
                                String hashedPassword = hashPassword(password);

                                // Tạo đối tượng User để lưu vào Realtime DB
                                User user = new User(username, email, phone, hashedPassword);
                                databaseRef.child(userId).setValue(user);

                                Toast.makeText(sign.this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(sign.this, Login.class));
                                finish();
                            } else {
                                Toast.makeText(sign.this, "Lỗi: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                Log.e("DEBUG", "Đăng ký thất bại", task.getException());
                            }
                        });
            }
        });

        buttonSi_sign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "Button clicked, navigating to Login Activity");
                Intent intent = new Intent(sign.this, signbutton.class);
                startActivity(intent);
            }
        });
    }


    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
}
