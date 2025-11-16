package com.example.skinsense.admin;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.skinsense.Login.Login;
import com.example.skinsense.R;
import com.example.skinsense.data.uploadImg;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class genki_add extends AppCompatActivity {

    private static final String CLOUDINARY_UPLOAD_URL = "https://api.cloudinary.com/v1_1/dkogrqsdw/image/upload";
    private static final String CLOUDINARY_UPLOAD_PRESET = "skinsense";
    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;

    private Uri imageUri1, imageUri2;
    private ImageView imageView1, imageView2;
    private AutoCompleteTextView userDropdown, editCycle;
    private EditText step1Text, step2Text;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private final Executor backgroundExecutor = Executors.newFixedThreadPool(3);

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.genki_add);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        ImageButton exitGenki = findViewById(R.id.btn_exit_addgenki);
        ImageButton btnExit = findViewById(R.id.btnExit_genkiadd);
        ImageButton btnHome = findViewById(R.id.home);
        ImageButton btnGenki = findViewById(R.id.genki_add);
        ImageButton btnCycleAdd = findViewById(R.id.cycle_add);
        ImageButton btnCycleMana = findViewById(R.id.cycle_mana);

        userDropdown = findViewById(R.id.user);
        editCycle = findViewById(R.id.editCycle);
        step1Text = findViewById(R.id.step1Text);
        step2Text = findViewById(R.id.step2Text);
        imageView1 = findViewById(R.id.imageView);
        imageView2 = findViewById(R.id.imageView2);
        Button btnUpload1 = findViewById(R.id.btnUpload1);
        Button btnUpload2 = findViewById(R.id.btnUpload2);
        Button btnSaveCycle = findViewById(R.id.saveCycle);

        // Exit to admin
        exitGenki.setOnClickListener(v -> {
            startActivity(new Intent(genki_add.this, admin.class));
        });

        // Sign out
        btnExit.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(genki_add.this, Login.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
            finish();
        });

        // Điều hướng
        btnHome.setOnClickListener(v -> {
            Toast.makeText(this, "Chuyển đến trang quản lý thời tiết", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(genki_add.this, admin.class));
        });

        btnGenki.setOnClickListener(v -> {
            Toast.makeText(this, "Chuyển đến quản lý thời tiết", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(genki_add.this, genki_add.class));
        });

        btnCycleAdd.setOnClickListener(v -> {
            Toast.makeText(this, "Chuyển đến thêm chu trình", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(genki_add.this, uploadImg.class));
        });

        btnCycleMana.setOnClickListener(v -> {
            Toast.makeText(this, "Chuyển đến quản lý chu trình", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(genki_add.this, Cycle_mana.class));
        });

        // Dropdown cycle
        String[] cycles = {"weather"};
        ArrayAdapter<String> cycleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cycles);
        editCycle.setAdapter(cycleAdapter);
        editCycle.setOnClickListener(v -> editCycle.showDropDown());

        // Dropdown user email
        setupUserDropdown();

        // Upload ảnh
        btnUpload1.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_1));
        btnUpload2.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_2));

        // Lưu chu trình
        btnSaveCycle.setOnClickListener(v -> {
            String cycleName = editCycle.getText().toString().trim();
            String userEmail = userDropdown.getText().toString().trim();
            String step1Value = step1Text.getText().toString().trim();
            String step2Value = step2Text.getText().toString().trim();

            if (cycleName.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn chu trình!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userEmail.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn email người dùng!", Toast.LENGTH_SHORT).show();
                return;
            }

            uploadAllImages(cycleName, userEmail, step1Value, step2Value);
        });
    }

    private void setupUserDropdown() {
        List<String> emailList = new ArrayList<>();
        ArrayAdapter<String> userAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, emailList);
        userDropdown.setAdapter(userAdapter);
        userDropdown.setOnClickListener(v -> userDropdown.showDropDown());

        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("Users");
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                emailList.clear();
                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    String email = userSnap.child("email").getValue(String.class);
                    if (email != null) emailList.add(email);
                }
                userAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(genki_add.this, "Không thể tải danh sách email!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openGallery(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Chọn ảnh"), requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            if (requestCode == PICK_IMAGE_REQUEST_1) {
                imageUri1 = imageUri;
                imageView1.setImageURI(imageUri);
            } else if (requestCode == PICK_IMAGE_REQUEST_2) {
                imageUri2 = imageUri;
                imageView2.setImageURI(imageUri);
            }
        }
    }

    private void uploadAllImages(String cycleName, String userEmail, String step1, String step2) {
        Map<String, Object> cycleData = new HashMap<>();
        cycleData.put("cycleName", cycleName);
        cycleData.put("userEmail", userEmail);
        cycleData.put("timestamp", new Date());
        cycleData.put("step1", step1);
        cycleData.put("step2", step2);

        String docId = UUID.randomUUID().toString();
        List<Task<Uri>> uploadTasks = new ArrayList<>();

        if (imageUri1 != null) uploadTasks.add(uploadImageAndGetUrl(imageUri1, "step1ImageUrl", cycleData));
        if (imageUri2 != null) uploadTasks.add(uploadImageAndGetUrl(imageUri2, "step2ImageUrl", cycleData));

        Tasks.whenAllSuccess(uploadTasks)
                .addOnSuccessListener(result -> {
                    db.collection("Cycles").document(docId)
                            .set(cycleData)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Đã lưu đầy đủ chu trình!", Toast.LENGTH_SHORT).show();
                                resetForm();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Lỗi Firestore: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi upload ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private Task<Uri> uploadImageAndGetUrl(Uri imageUri, String fieldName, Map<String, Object> cycleData) {
        return Tasks.call(backgroundExecutor, () -> {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .build();

            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            byte[] imageBytes = IOUtils.toByteArray(inputStream);
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("file", "image.jpg",
                            RequestBody.create(MediaType.parse("image/*"), imageBytes))
                    .addFormDataPart("upload_preset", CLOUDINARY_UPLOAD_PRESET)
                    .build();

            Request request = new Request.Builder()
                    .url(CLOUDINARY_UPLOAD_URL)
                    .post(requestBody)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Upload thất bại: " + response);

                String responseBody = response.body().string();
                JSONObject json = new JSONObject(responseBody);
                String imageUrl = json.getString("secure_url");

                cycleData.put(fieldName, imageUrl);
                return Uri.parse(imageUrl);
            }
        });
    }

    private void resetForm() {
        editCycle.setText("");
        userDropdown.setText("");
        step1Text.setText("");
        step2Text.setText("");
        imageView1.setImageResource(0);
        imageView2.setImageResource(0);
        imageUri1 = null;
        imageUri2 = null;
    }
}
