package com.example.skinsense.data;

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

import androidx.activity.ComponentActivity;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.skinsense.Login.Login;
import com.example.skinsense.Login.LoginSucess;
import com.example.skinsense.R;
import com.example.skinsense.admin.Cycle_mana;
import com.example.skinsense.admin.admin;
import com.example.skinsense.admin.genki_add;
import com.example.skinsense.client.genki_rout;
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
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class uploadImg extends AppCompatActivity {

    private static final String CLOUDINARY_UPLOAD_URL = "https://api.cloudinary.com/v1_1/dkogrqsdw/image/upload";
    private static final String CLOUDINARY_UPLOAD_PRESET = "skinsense";

    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;
    private static final int PICK_IMAGE_REQUEST_3 = 3;

    private Uri imageUri1, imageUri2, imageUri3;
    private ImageView imageView1, imageView2, imageView3;
    private FirebaseFirestore db;
    private AutoCompleteTextView userDropdown, editCycle;
    private EditText step3Text, step2Text, step1Text;
    ImageButton exit_cycle;
    private FirebaseAuth auth;

    private final Executor backgroundExecutor = Executors.newFixedThreadPool(3);

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_cycle);

        ImageButton home = findViewById(R.id.home);
        if (home == null) {

            Toast.makeText(this, "Không tìm thấy nút thêm chu trình ", Toast.LENGTH_LONG).show();
        } else {

            home.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(uploadImg.this, "Đang chuyển sang thêm chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(uploadImg.this, admin.class);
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

                    Toast.makeText(uploadImg.this, "Đang chuyển sang quản lí thời tiết", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(uploadImg.this, genki_add.class);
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

                    Toast.makeText(uploadImg.this, "Đang chuyển sang quản lí chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(uploadImg.this, uploadImg.class);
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

                    Toast.makeText(uploadImg.this, "Đang chuyển sang quản lí chu trình ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(uploadImg.this, Cycle_mana.class);
                    startActivity(intent);
                }
            });
        }


        db = FirebaseFirestore.getInstance();
        exit_cycle=findViewById(R.id.btn_exit_addcycle);
        exit_cycle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(uploadImg.this, admin.class);
                startActivity(intent);
            }
        });

        auth = FirebaseAuth.getInstance();
        ImageButton btnExit = findViewById(R.id.btnExit_cycleadd);


        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auth.signOut();
                startActivity(new Intent(uploadImg.this, Login.class)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
            }
        });

        // Liên kết view
        userDropdown = findViewById(R.id.user);
        editCycle = findViewById(R.id.editCycle);
        step3Text = findViewById(R.id.step3Text);
        step2Text = findViewById(R.id.step2Text);
        step1Text = findViewById(R.id.step1Text);
        Button saveCycle = findViewById(R.id.saveCycle);
        imageView1 = findViewById(R.id.imageView);
        imageView2 = findViewById(R.id.imageView2);
        imageView3 = findViewById(R.id.imageView5);
        Button btnUpload1 = findViewById(R.id.btnUpload1);
        Button btnUpload2 = findViewById(R.id.btnUpload2);
        Button btnUpload3 = findViewById(R.id.btnUpload3);

        // Thiết lập dropdown cycle
        String[] cycles = {"morning", "everning", "weather", "special_treatment", "basic"};
        ArrayAdapter<String> cycleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cycles);
        editCycle.setAdapter(cycleAdapter);
        editCycle.setOnClickListener(v -> editCycle.showDropDown());

        // Thiết lập dropdown email người dùng
        setupUserDropdown();

        // Sự kiện chọn ảnh
        btnUpload1.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_1));
        btnUpload2.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_2));
        btnUpload3.setOnClickListener(v -> openGallery(PICK_IMAGE_REQUEST_3));

        // Sự kiện lưu chu trình
        saveCycle.setOnClickListener(v -> {

            String selectedCycle = editCycle.getText().toString().trim();
            String selectedEmail = userDropdown.getText().toString().trim();
            String step3Value = step3Text.getText().toString().trim();
            String step2Value = step2Text.getText().toString().trim();
            String step1Value = step1Text.getText().toString().trim(); // Corrected value

            if (selectedCycle.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn chu trình!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedEmail.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn email người dùng!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (step3Value.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập bước 3!", Toast.LENGTH_SHORT).show();
                return;
            }

            uploadAllImages(selectedCycle, selectedEmail, step3Value, step2Value, step1Value);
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
                Toast.makeText(uploadImg.this, "Không thể tải danh sách email!", Toast.LENGTH_SHORT).show();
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
            switch (requestCode) {
                case PICK_IMAGE_REQUEST_1:
                    imageUri1 = imageUri;
                    imageView1.setImageURI(imageUri);
                    break;
                case PICK_IMAGE_REQUEST_2:
                    imageUri2 = imageUri;
                    imageView2.setImageURI(imageUri);
                    break;
                case PICK_IMAGE_REQUEST_3:
                    imageUri3 = imageUri;
                    imageView3.setImageURI(imageUri);
                    break;
            }
        }
    }

    private void uploadAllImages(String cycleName, String userEmail, String step3Value, String step2Value, String step1Value) {
        Map<String, Object> cycleData = new HashMap<>();
        cycleData.put("cycleName", cycleName);
        cycleData.put("timestamp", new Date());
        cycleData.put("userEmail", userEmail);
        cycleData.put("step3", step3Value);
        cycleData.put("step2", step2Value);
        cycleData.put("step1", step1Value);

        String docId = UUID.randomUUID().toString();
        List<Task<Uri>> uploadTasks = new ArrayList<>();

        if (imageUri1 != null) uploadTasks.add(uploadImageAndGetUrl(imageUri1, "step1ImageUrl", cycleData));
        if (imageUri2 != null) uploadTasks.add(uploadImageAndGetUrl(imageUri2, "step2ImageUrl", cycleData));
        if (imageUri3 != null) uploadTasks.add(uploadImageAndGetUrl(imageUri3, "step3ImageUrl", cycleData));

        Tasks.whenAll(uploadTasks)
                .addOnSuccessListener(result -> {
                    db.collection("Cycles").document(docId)
                            .set(cycleData)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Đã lưu đầy đủ chu trình!", Toast.LENGTH_SHORT).show();

                                // Reset các trường nhập liệu
                                editCycle.setText("");
                                userDropdown.setText("");
                                step1Text.setText("");
                                step2Text.setText("");
                                step3Text.setText("");

                                // Reset ảnh và biến Uri
                                imageView1.setImageResource(0); // hoặc ảnh mặc định
                                imageView2.setImageResource(0);
                                imageView3.setImageResource(0);
                                imageUri1 = null;
                                imageUri2 = null;
                                imageUri3 = null;
                            })
                            .addOnFailureListener(e -> {
                                Log.e("Firestore", "Lỗi ghi dữ liệu: ", e);
                                Toast.makeText(this, "Lỗi Firestore: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e("Upload", "Lỗi upload ảnh: ", e);
                    Toast.makeText(this, "Lỗi upload ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    private Task<Uri> uploadImageAndGetUrl(Uri imageUri, String key, Map<String, Object> dataMap) {
        return Tasks.call(backgroundExecutor, () -> {
            try (InputStream inputStream = getContentResolver().openInputStream(imageUri)) {
                byte[] imageBytes = IOUtils.toByteArray(inputStream);

                MultipartBody.Builder builder = new MultipartBody.Builder().setType(MultipartBody.FORM)
                        .addFormDataPart("file", "image.jpg",
                                RequestBody.create(imageBytes, MediaType.parse("image/*")))
                        .addFormDataPart("upload_preset", CLOUDINARY_UPLOAD_PRESET);

                Request request = new Request.Builder()
                        .url(CLOUDINARY_UPLOAD_URL)
                        .post(builder.build())
                        .build();

                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                        .build();

                Response response = client.newCall(request).execute();

                if (!response.isSuccessful()) {
                    String errorResponse = response.body().string();
                    Log.e("Cloudinary", "Upload thất bại: " + errorResponse);
                    throw new IOException("Upload thất bại: " + errorResponse);
                }

                JSONObject jsonResponse = new JSONObject(response.body().string());
                String imageUrl = jsonResponse.getString("secure_url");
                dataMap.put(key, imageUrl);

                return Uri.parse(imageUrl);
            } catch (Exception e) {
                Log.e("Cloudinary", "Lỗi upload", e);
                throw e;
            }
        });
    }
}
