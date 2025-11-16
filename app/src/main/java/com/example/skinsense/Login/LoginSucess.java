package com.example.skinsense.Login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.Toast;

import com.example.skinsense.client.CamActivity;
import com.example.skinsense.client.Evening_rout;
import com.example.skinsense.R;
import com.example.skinsense.client.FragmentToday;
import com.example.skinsense.client.genki_rout;
import com.example.skinsense.client.morning_cycle;
import com.example.skinsense.client.special_rout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import androidx.appcompat.app.AppCompatActivity;

public class LoginSucess extends AppCompatActivity {
    FirebaseAuth auth;
    FirebaseUser user;
    ImageButton btnExitCycle;
    ImageButton imageButton2, btn_evening, btn_genki;
    Button btn_cycle_base
            ;
    FloatingActionButton btnMorning, btnGenki2, btnWeather,btn_special13,camera;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cycle);

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        btnExitCycle = findViewById(R.id.btnexit_cycle);
        imageButton2 = findViewById(R.id.imageButton2);
        btn_evening = findViewById(R.id.btn_evening);
        btn_genki = findViewById(R.id.btn_genki);

        btnExitCycle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(LoginSucess.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });

        imageButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginSucess.this, "Chuển qua home ", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginSucess.this, FragmentToday.class);
                startActivity(intent);
            }
        });

        btn_evening.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginSucess.this, "Chuyển sang chu trình buổi tối", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginSucess.this, Evening_rout.class);
                startActivity(intent);
            }
        });

        btn_genki.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginSucess.this, "Chuyển sang chu trình thời tiết", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginSucess.this, genki_rout.class);
                startActivity(intent);
            }
        });

        // FloatingActionButtons từ layout
        ScrollView layoutCycle = findViewById(R.id.cycle);
        FrameLayout fragmentContainer = findViewById(R.id.fragment_container);
        btnMorning = findViewById(R.id.btn_morning1);

        btnMorning.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ẩn layout hiện tại
                layoutCycle.setVisibility(View.GONE);

                // Hiện vùng fragment
                fragmentContainer.setVisibility(View.VISIBLE);

                // Thêm fragment vào vùng frame
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new FragmentToday())
                        .commit();
            }
        });



        camera = findViewById(R.id.camera);
        if (camera == null) {

            Toast.makeText(this, "Không tìm thấy nút camera", Toast.LENGTH_LONG).show();
        } else {

            camera.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(LoginSucess.this, "Đang chuyển sang camera", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginSucess.this, CamActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnGenki2 = findViewById(R.id.btn_genki2);
        if (btnGenki2 == null) {
            Toast.makeText(this, "Không tìm thấy chu trình ", Toast.LENGTH_LONG).show();
        } else {
            btnGenki2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(LoginSucess.this, "Đang chuyển sang routine chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginSucess.this, Evening_rout.class);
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

                    Toast.makeText(LoginSucess.this, "Đang chuyển sang routine thời tiết", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginSucess.this, genki_rout.class);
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
                    Toast.makeText(LoginSucess.this, "Đang chuyển sang routine đặc trị", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginSucess.this, special_rout.class);
                    startActivity(intent);
                }
            });
        }

        btn_cycle_base = findViewById(R.id.btn_cycle_base);
        if (btn_cycle_base == null) {
            Toast.makeText(this, "Không tìm thấy nut", Toast.LENGTH_LONG).show();
        } else {
            btn_cycle_base.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(LoginSucess.this, "Đang chuyển sang routine đặc trị", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginSucess.this, special_rout.class);
                    startActivity(intent);
                }
            });
        }

    }
}
