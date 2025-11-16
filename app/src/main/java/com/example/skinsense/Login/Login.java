package com.example.skinsense.Login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.skinsense.R;
import com.example.skinsense.admin.admin;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Login extends AppCompatActivity {

    EditText editTextEmail, editTextPassword;
    Button buttonLogin, buttonToSignUp;
    FirebaseAuth mAuth;
    DatabaseReference userRef;

    // Tài khoản admin cố định
    private static final String ADMIN_EMAIL = "ha@gmail.com"; // email admin 1
    private static final String ADMIN_PASSWORD = "123456789"; // mật khẩu admin 1
    private static final String ADMIN_EMAIL2 = "phuong@gmail.com"; // email admin 2
    private static final String ADMIN_PASSWORD2 = "123456789"; // mật khẩu admin 2

    @Override
    protected void onCreate(Bundle saveInstanceState) {
        super.onCreate(saveInstanceState);
        setContentView(R.layout.login);

        mAuth = FirebaseAuth.getInstance();
        userRef = FirebaseDatabase.getInstance().getReference("Users");

        editTextEmail = findViewById(R.id.emailLogin);
        editTextPassword = findViewById(R.id.passLogin);
        buttonLogin = findViewById(R.id.Lo_Login);
        buttonToSignUp = findViewById(R.id.Si_Login);

        // 👉 Xử lý đăng nhập
        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = editTextEmail.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();

                // Kiểm tra email và mật khẩu không rỗng
                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(Login.this, "Nhập email", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(Login.this, "Nhập mật khẩu", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Kiểm tra nếu là tài khoản admin
                if (email.equals(ADMIN_EMAIL) && password.equals(ADMIN_PASSWORD) || email.equals(ADMIN_EMAIL2) && password.equals(ADMIN_PASSWORD2)) {
                    Toast.makeText(Login.this, "Đăng nhập Admin thành công", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Login.this, admin.class));
                    finish();
                    return;
                }

                // Nếu không phải admin, thực hiện đăng nhập thông qua Firebase Authentication
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    FirebaseUser currentUser = mAuth.getCurrentUser();
                                    if (currentUser != null) {
                                        String uid = currentUser.getUid();
                                        userRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
                                            @Override
                                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                                if (snapshot.exists()) {
                                                    String role = snapshot.child("role").getValue(String.class);
                                                    if ("admin".equalsIgnoreCase(role)) {
                                                        Toast.makeText(Login.this, "Đăng nhập Admin thành công", Toast.LENGTH_SHORT).show();
                                                        startActivity(new Intent(Login.this, admin.class));
                                                    } else {
                                                        Toast.makeText(Login.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                                                        startActivity(new Intent(Login.this, LoginSucess.class));
                                                    }
                                                    finish();
                                                } else {
                                                    Toast.makeText(Login.this, "Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
                                                }
                                            }

                                            @Override
                                            public void onCancelled(@NonNull DatabaseError error) {
                                                Toast.makeText(Login.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                    }
                                } else {
                                    String errorMessage = task.getException() != null ? task.getException().getMessage() : "Lỗi không xác định";
                                    Toast.makeText(Login.this, "Đăng nhập thất bại: " + errorMessage, Toast.LENGTH_LONG).show();
                                    Log.e("LOGIN_ERROR", "Error: ", task.getException());
                                }
                            }
                        });
            }
        });

        // 👉 Chuyển sang màn hình Đăng ký nếu người dùng chưa có tài khoản
        buttonToSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Login.this, sign.class));
            }
        });
    }
}
