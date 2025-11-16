package com.example.skinsense.admin;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.skinsense.Login.Login;
import com.example.skinsense.R;
import com.example.skinsense.data.uploadImg;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cycle_mana extends AppCompatActivity {
    ImageButton btn_exit_manaCycle;

    private TableLayout tableLayout;
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mana_cycle);
        ImageButton home = findViewById(R.id.home);
        if (home == null) {

            Toast.makeText(this, "Không tìm thấy nút thêm chu trình ", Toast.LENGTH_LONG).show();
        } else {

            home.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(Cycle_mana.this, "Đang chuyển sang thêm chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Cycle_mana.this, admin.class);
                    startActivity(intent);

                }
            });
        }


        ImageButton btngenki = findViewById(R.id.genki_add);
        if (btngenki == null) {

            Toast.makeText(this, "Không tìm thấy thêm thời tiết ", Toast.LENGTH_LONG).show();
        } else {

            btngenki.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(Cycle_mana.this, "Đang chuyển sang quản lí thời tiết", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Cycle_mana.this, genki_add.class);
                    startActivity(intent);
                }
            });
        }

        ImageButton btncycle = findViewById(R.id.cycle_add);
        if (btncycle == null) {

            Toast.makeText(this, "Không tìm thấy quản lí chu trình ", Toast.LENGTH_LONG).show();
        } else {

            btncycle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(Cycle_mana.this, "Đang chuyển sang quản lí chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Cycle_mana.this, uploadImg.class);
                    startActivity(intent);
                }
            });
        }

        ImageButton btncyclemana = findViewById(R.id.cycle_mana);
        if (btncycle == null) {

            Toast.makeText(this, "Không tìm thấy nút buổi sáng", Toast.LENGTH_LONG).show();
        } else {

            btncyclemana.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(Cycle_mana.this, "Đang chuyển sang quản lí chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Cycle_mana.this, Cycle_mana.class);
                    startActivity(intent);
                }
            });
        }


        tableLayout = findViewById(R.id.tableLayout);
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        ImageButton btnExit = findViewById(R.id.btnExit_Cyclemana);


        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auth.signOut();
                startActivity(new Intent(Cycle_mana.this, Login.class)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
            }
        });

        btn_exit_manaCycle=findViewById(R.id.btn_exit_manaCycle);
        btn_exit_manaCycle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(Cycle_mana.this, admin.class);
                startActivity(intent);
            }
        });

        loadCycleData();
    }



    // Load dữ liệu từ Firestore, gom theo email, hiển thị
    private void loadCycleData() {
        firestore.collection("Cycles")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Map<String, List<DocumentSnapshot>> emailGroup = new HashMap<>();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String email = doc.getString("userEmail");
                        if (email == null) email = "Unknown";

                        emailGroup.putIfAbsent(email, new ArrayList<>());
                        emailGroup.get(email).add(doc);
                    }

                    for (String email : emailGroup.keySet()) {
                        List<DocumentSnapshot> cycles = emailGroup.get(email);
                        for (int i = 0; i < cycles.size(); i++) {
                            DocumentSnapshot doc = cycles.get(i);
                            String cycle = doc.getString("cycleName");
                            String timestamp = doc.getTimestamp("timestamp") != null ?
                                    doc.getTimestamp("timestamp").toDate().toString() : "N/A";
                            String documentId = doc.getId();

                            boolean isFirstRowForEmail = (i == 0);
                            addRowToTable(isFirstRowForEmail ? email : "", cycle, timestamp, isFirstRowForEmail, documentId);
                        }
                    }
                })
                .addOnFailureListener(Throwable::printStackTrace);
    }

    // Tạo cell (TextView) cho bảng
    private TextView createCell(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(16, 16, 16, 16);
        textView.setGravity(Gravity.CENTER);
        textView.setTextSize(14);
        return textView;
    }

    // Tạo nút theo style chung: nền xanh, chữ trắng, đỏ khi nhấn
    private Button createStyledButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(12); // Kích thước chữ nhỏ hơn
        button.setTextColor(Color.WHITE);
        button.setBackgroundResource(R.drawable.button_bg);
        button.setAllCaps(false); // Không in hoa
        button.setPadding(8, 4, 8, 4); // Padding trong nút nhỏ
        button.setMinWidth(0);
        button.setMinHeight(0);
        button.setMinimumWidth(0);  // tránh giới hạn tối thiểu
        button.setMinimumHeight(0);

        // Layout params: kích thước vừa nội dung + margin không bị dính nhau
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(8, 4, 8, 4); // margin đều các phía
        button.setLayoutParams(params);

        return button;
    }
    // Thêm một dòng vào bảng
    private void addRowToTable(String email, String cycle, String timestamp, boolean isFirstRowForEmail, String documentId) {
        TableRow tableRow = new TableRow(this);
        tableRow.setLayoutParams(new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT,
                TableRow.LayoutParams.WRAP_CONTENT
        ));

        // Cột Email
        TextView emailCell = createCell(email);
        emailCell.setGravity(isFirstRowForEmail ? Gravity.START : Gravity.CENTER);
        tableRow.addView(emailCell);

        // Cột Cycle
        tableRow.addView(createCell(cycle));

        // Cột Timestamp
        tableRow.addView(createCell(timestamp));

        // Cột Action chứa 3 nút Thêm, Sửa, Xóa
        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);

        Button btnAdd = createStyledButton("Edit");

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(Cycle_mana.this, Edit_cycle.class);
            intent.putExtra("documentId", documentId);
            intent.putExtra("cycleName", cycle);
            startActivity(intent);
        });


        Button btnEdit = createStyledButton("Add");
        btnEdit.setOnClickListener(v -> {
            if ("weather".equalsIgnoreCase(cycle)) {
                Intent intent = new Intent(Cycle_mana.this, genki_add.class);
                intent.putExtra("cycleName", cycle);
                intent.putExtra("documentId", documentId);
                startActivity(intent);
            } else {
                Intent intent = new Intent(Cycle_mana.this, uploadImg.class);
                intent.putExtra("cycleName", cycle);
                intent.putExtra("documentId", documentId);
                startActivity(intent);
            }
        });


        Button btnDelete = createStyledButton("Xóa");
        btnDelete.setOnClickListener(v -> {
            firestore.collection("Cycles").document(documentId)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        tableLayout.removeView(tableRow);
                    })
                    .addOnFailureListener(Throwable::printStackTrace);
        });

        // Thêm nút vào layout hành động
        actionLayout.addView(btnAdd);
        actionLayout.addView(btnEdit);
        actionLayout.addView(btnDelete);

        tableRow.addView(actionLayout);

        // Thêm dòng vào bảng
        tableLayout.addView(tableRow);
    }
}
