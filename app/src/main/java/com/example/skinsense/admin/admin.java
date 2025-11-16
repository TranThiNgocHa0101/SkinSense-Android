package com.example.skinsense.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.skinsense.Login.Login;
import com.example.skinsense.R;
import com.example.skinsense.data.uploadImg;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class admin extends AppCompatActivity {

    private FirebaseAuth auth;
    private DatabaseReference usersRef;
    private TableLayout tableLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin);

        ImageButton home = findViewById(R.id.home);
        if (home == null) {

            Toast.makeText(this, "Không tìm thấy nút buổi sáng", Toast.LENGTH_LONG).show();
        } else {

            home.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(admin.this, "Đang chuyển sang quản lí thời tiết", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(admin.this, admin.class);
                    startActivity(intent);

                }
            });
        }


        ImageButton btngenki = findViewById(R.id.genki_add);
        if (btngenki == null) {

            Toast.makeText(this, "Không tìm thấy thêm thời tiết", Toast.LENGTH_LONG).show();
        } else {

            btngenki.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(admin.this, "Đang chuyển sang home", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(admin.this, genki_add.class);
                    startActivity(intent);
                }
            });
        }

        ImageButton btncycle = findViewById(R.id.cycle_add);
        if (btncycle == null) {

            Toast.makeText(this, "Không tìm thấy nút thêm chu trình ", Toast.LENGTH_LONG).show();
        } else {

            btncycle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(admin.this, "Đang chuyển sang  thêm chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(admin.this, uploadImg.class);
                    startActivity(intent);
                }
            });
        }

        ImageButton btncyclemana = findViewById(R.id.cycle_mana);
        if (btncycle == null) {

            Toast.makeText(this, "Không tìm thấy nút quản lí chu trình ", Toast.LENGTH_LONG).show();
        } else {

            btncyclemana.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(admin.this, "Đang chuyển sang quản lí chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(admin.this, Cycle_mana.class);
                    startActivity(intent);
                }
            });
        }



        // Khởi tạo Firebase
        auth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        // Ánh xạ view
        tableLayout = findViewById(R.id.tableLayout);
        ImageButton btnExit = findViewById(R.id.btnExit_admin);

        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auth.signOut();
                startActivity(new Intent(admin.this, Login.class)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
            }
        });

        // Thêm header cho bảng trước khi load dữ liệu
        addHeaderRow();

        // Nạp bảng ngay khi Activity mở
        loadUsersFromRealtimeDB();
    }

    /** Đọc toàn bộ node Users và hiển thị vào TableLayout */
    private void loadUsersFromRealtimeDB() {
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snap) {

                // Xóa tất cả hàng (trừ hàng đầu tiên là header)
                int childCount = tableLayout.getChildCount();
                if (childCount > 1) {
                    tableLayout.removeViews(1, childCount - 1);
                }

                for (DataSnapshot userSnap : snap.getChildren()) {
                    String uid = userSnap.getKey();
                    String email = userSnap.child("email").getValue(String.class);
                    String phone = userSnap.child("phone").getValue(String.class);
                    String username = userSnap.child("username").getValue(String.class);
                    String password = userSnap.child("passwordHash").getValue(String.class);

                    TableRow row = new TableRow(admin.this);
                    row.setShowDividers(TableRow.SHOW_DIVIDER_MIDDLE);
                    row.setDividerDrawable(ContextCompat.getDrawable(admin.this, R.drawable.table_row));
                    row.setDividerPadding(4);

                    row.addView(cell(uid));
                    row.addView(cell(email));
                    row.addView(cell(phone));
                    row.addView(cell(username));
                    row.addView(cell(password));
                    tableLayout.addView(row);
                }
            }

            @Override
            public void onCancelled(DatabaseError err) {
                Log.e("admin", "Lỗi đọc Realtime DB: " + err.getMessage());
            }
        });
    }

    /* Tạo hàng tiêu đề */
    private void addHeaderRow() {
        TableRow header = new TableRow(this);

        header.addView(cellBold("ID"));
        header.addView(cellBold("Email"));
        header.addView(cellBold("Mobile"));
        header.addView(cellBold("Username"));
        header.addView(cellBold("Password"));
        tableLayout.addView(header);
    }

    private TextView cell(String text) {
        TextView tv = new TextView(this);
        tv.setText(text == null ? "" : text);
        tv.setPadding(16, 16, 16, 16);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private TextView cellBold(String text) {
        TextView tv = cell(text);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        return tv;
    }
}
