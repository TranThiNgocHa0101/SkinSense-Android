package com.example.skinsense.client;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.skinsense.Login.LoginSucess;
import com.example.skinsense.MainActivity;
import com.example.skinsense.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class morning_cycle extends AppCompatActivity {

    private TextView step1Text, step2Text, step3Text;
    private ImageView step1Image, step2Image, step3Image;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    ImageButton imageView6;
    FloatingActionButton btnMorning, btnGenki2, btnWeather,btn_special13,camera;

    private static final String TAG = "MorningCycle";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.morning_rout);
        // FloatingActionButtons từ layout
        btnMorning = findViewById(R.id.btn_morning1);
        if (btnMorning == null) {

            Toast.makeText(this, "Không tìm thấy nút ", Toast.LENGTH_LONG).show();
        } else {

            btnMorning.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(morning_cycle.this, "Đang chuyển sang ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(morning_cycle.this, morning_cycle.class);
                    startActivity(intent);
                }
            });
        }

        camera = findViewById(R.id.camera);
        if (camera == null) {

            Toast.makeText(this, "Không tìm thấy nút camera", Toast.LENGTH_LONG).show();
        } else {

            camera.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(morning_cycle.this, "Đang chuyển sang camera", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(morning_cycle.this, CamActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnGenki2 = findViewById(R.id.btn_genki2);
        if (btnGenki2 == null) {
            Toast.makeText(this, "Không tìm thấy nút buổi tối", Toast.LENGTH_LONG).show();
        } else {
            btnGenki2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(morning_cycle.this, "Đang chuyển sang routine buổi tối", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(morning_cycle.this, Evening_rout.class);
                    startActivity(intent);
                }
            });
        }

        btnWeather = findViewById(R.id.btn_weather1);
        if (btnWeather == null) {

            Toast.makeText(this, "Không tìm thấy nút thời tiết", Toast.LENGTH_LONG).show();
        } else {

            btnWeather.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(morning_cycle.this, "Đang chuyển sang routine thời tiết", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(morning_cycle.this, genki_rout.class);
                    startActivity(intent);
                }
            });
        }


        btn_special13 = findViewById(R.id.btn_special13);
        if (btn_special13 == null) {
            Toast.makeText(this, "Không tìm thấy nút đặc trị", Toast.LENGTH_LONG).show();
        } else {
            btn_special13.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(morning_cycle.this, "Đang chuyển sang routine đặc trị", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(morning_cycle.this, special_rout.class);
                    startActivity(intent);
                }
            });
        }
        new Handler().postDelayed(() -> {
            FirebaseUser currentUser = auth.getCurrentUser();

            if (currentUser == null) {
                Toast.makeText(this, "Vui lòng đăng nhập để tiếp tục", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            loadRoutine();
        }, 400);

        imageView6=findViewById(R.id.imageView6);
        imageView6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(morning_cycle.this, LoginSucess.class);
                startActivity(intent);
            }
        });


        // Ánh xạ view
        step1Text = findViewById(R.id.step1Text);
        step2Text = findViewById(R.id.step2Text);
        step3Text = findViewById(R.id.step3Text);

        step1Image = findViewById(R.id.step1Image);
        step2Image = findViewById(R.id.step2Image);
        step3Image = findViewById(R.id.step3Image);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Delay để đảm bảo Firebase đã khôi phục session
        new Handler().postDelayed(() -> {
            FirebaseUser currentUser = auth.getCurrentUser();

            if (currentUser == null) {
                Toast.makeText(this, "Vui lòng đăng nhập để tiếp tục", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            loadRoutine(); // Không cần truyền email nữa
        }, 400);
    }

    private void loadRoutine() {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Chưa đăng nhập!", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentEmail = currentUser.getEmail();
        Log.d(TAG, "Đang tải routine của: " + currentEmail);

        db.collection("Cycles")
                .whereEqualTo("cycleName", "morning")
                .whereEqualTo("userEmail", currentEmail) // 🔥 lọc đúng người dùng
                .get()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        String errMsg = "Lỗi khi truy vấn Firestore: " + task.getException();
                        Toast.makeText(this, errMsg, Toast.LENGTH_LONG).show();
                        Log.e(TAG, errMsg, task.getException());
                        clearUI(errMsg);
                        return;
                    }

                    QuerySnapshot snapshots = task.getResult();
                    if (snapshots == null || snapshots.isEmpty()) {
                        String msg = "Không tìm thấy routine buổi sáng của bạn.";
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        Log.d(TAG, msg);
                        clearUI(msg);
                        return;

                    }
                    Log.d(TAG, "Email người dùng hiện tại: " + currentEmail);


                    Log.d(TAG, "Tìm thấy routine buổi sáng, số lượng: " + snapshots.size());
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Log.d(TAG, "Routine dữ liệu: " + doc.getData());

                        String step1 = doc.getString("step1");
                        String step2 = doc.getString("step2");
                        String step3 = doc.getString("step3");

                        String step1Url = doc.getString("step1ImageUrl");
                        String step2Url = doc.getString("step2ImageUrl");
                        String step3Url = doc.getString("step3ImageUrl");

                        step1Text.setText(  (step1 != null ? step1 : "Không có"));
                        step2Text.setText( (step2 != null ? step2 : "Không có"));
                        step3Text.setText( (step3 != null ? step3 : "Không có"));

                        loadImage(step1Url, step1Image);
                        loadImage(step2Url, step2Image);
                        loadImage(step3Url, step3Image);

                        break; // chỉ xử lý document đầu tiên
                    }
                });
    }

    private void loadImage(String url, ImageView imageView) {
        if (url != null && !url.isEmpty()) {
            Glide.with(this).load(url).into(imageView);
        } else {
            imageView.setImageResource(android.R.color.transparent);
        }
    }

    private void clearUI(String message) {
        step1Text.setText(message);
        step2Text.setText("");
        step3Text.setText("");
        step1Image.setImageResource(android.R.color.transparent);
        step2Image.setImageResource(android.R.color.transparent);
        step3Image.setImageResource(android.R.color.transparent);
    }
}
