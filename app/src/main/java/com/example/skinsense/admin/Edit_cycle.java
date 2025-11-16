package com.example.skinsense.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.skinsense.Login.Login;
import com.example.skinsense.R;
import com.example.skinsense.data.uploadImg;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONException;
import org.json.JSONObject;

public class Edit_cycle extends AppCompatActivity {

    private FirebaseFirestore db;

    private AutoCompleteTextView editCycle, user;
    private EditText step1Text, step2Text, step3Text;
    private ImageView imageView1, imageView2, imageView3;
    private Button btnSave;


    private String documentId;

    private Uri newImageUri1 = null, newImageUri2 = null, newImageUri3 = null;

    private final ActivityResultLauncher<String> imagePickerLauncher1 =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> handleImageSelected(uri, 1));
    private final ActivityResultLauncher<String> imagePickerLauncher2 =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> handleImageSelected(uri, 2));
    private final ActivityResultLauncher<String> imagePickerLauncher3 =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> handleImageSelected(uri, 3));


    private static final String CLOUDINARY_UPLOAD_URL = "https://api.cloudinary.com/v1_1/dkogrqsdw/image/upload";
    private static final String CLOUDINARY_UPLOAD_PRESET = "skinsense";

    private OkHttpClient httpClient = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_cycle);
        ImageButton btn_exit_addcycle = findViewById(R.id.btn_exit_addcycle);
        if (btn_exit_addcycle == null) {
        } else {

            btn_exit_addcycle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Toast.makeText(Edit_cycle.this, "Đang chuyển sang quản lí chu trình  ", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Edit_cycle.this, Cycle_mana.class);
                    startActivity(intent);
                }
            });
        }

        db = FirebaseFirestore.getInstance();

        initViews();

        Intent intent = getIntent();
        documentId = intent.getStringExtra("documentId");
        String cycleName = intent.getStringExtra("cycleName");
        editCycle.setText(cycleName);

        loadCycleData(documentId);
        setupImageClickListeners();

        btnSave.setOnClickListener(v -> saveCycleData());
    }


    private void initViews() {
        editCycle = findViewById(R.id.editCycle);
        user = findViewById(R.id.user);
        step1Text = findViewById(R.id.step1Text);
        step2Text = findViewById(R.id.step2Text);
        step3Text = findViewById(R.id.step3Text);
        imageView1 = findViewById(R.id.imageView);
        imageView2 = findViewById(R.id.imageView2);
        imageView3 = findViewById(R.id.imageView5);
        btnSave = findViewById(R.id.saveCycle);
    }

    private void setupImageClickListeners() {
        imageView1.setOnClickListener(v -> imagePickerLauncher1.launch("image/*"));
        imageView2.setOnClickListener(v -> imagePickerLauncher2.launch("image/*"));
        imageView3.setOnClickListener(v -> imagePickerLauncher3.launch("image/*"));
    }

    private void handleImageSelected(Uri uri, int step) {
        if (uri != null) {
            switch (step) {
                case 1:
                    newImageUri1 = uri;
                    Glide.with(this).load(uri).into(imageView1);
                    break;
                case 2:
                    newImageUri2 = uri;
                    Glide.with(this).load(uri).into(imageView2);
                    break;
                case 3:
                    newImageUri3 = uri;
                    Glide.with(this).load(uri).into(imageView3);
                    break;
            }
        }
    }

    private void loadCycleData(String docId) {
        db.collection("Cycles").document(docId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        user.setText(documentSnapshot.getString("userEmail"));
                        step1Text.setText(documentSnapshot.getString("step1"));
                        step2Text.setText(documentSnapshot.getString("step2"));
                        step3Text.setText(documentSnapshot.getString("step3"));

                        loadImage(documentSnapshot.getString("step1ImageUrl"), imageView1);
                        loadImage(documentSnapshot.getString("step2ImageUrl"), imageView2);
                        loadImage(documentSnapshot.getString("step3ImageUrl"), imageView3);
                    } else {
                        showToast("Không tìm thấy dữ liệu chu trình!");
                    }
                })
                .addOnFailureListener(e -> showToast("Lỗi khi tải dữ liệu: " + e.getMessage()));
    }

    private void loadImage(String imageUrl, ImageView imageView) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this).load(imageUrl).into(imageView);
        }
    }

    private void saveCycleData() {
        String newCycleName = editCycle.getText().toString().trim();
        String newUser = user.getText().toString().trim();
        String newStep1 = step1Text.getText().toString().trim();
        String newStep2 = step2Text.getText().toString().trim();
        String newStep3 = step3Text.getText().toString().trim();

        if (newCycleName.isEmpty() || newUser.isEmpty()) {
            showToast("Vui lòng điền đầy đủ tên chu trình và email!");
            return;
        }

        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("cycleName", newCycleName);
        updatedData.put("userEmail", newUser);
        updatedData.put("step1", newStep1);
        updatedData.put("step2", newStep2);
        updatedData.put("step3", newStep3);

        uploadImagesThenUpdate(updatedData);
    }

    private void uploadImagesThenUpdate(Map<String, Object> updatedData) {
        final int totalUploads = (newImageUri1 != null ? 1 : 0) +
                (newImageUri2 != null ? 1 : 0) +
                (newImageUri3 != null ? 1 : 0);

        final int[] completedUploads = {0};

        if (totalUploads == 0) {
            updateFirestore(updatedData);
            return;
        }

        if (newImageUri1 != null) {
            uploadImageToCloudinary(newImageUri1, "step1ImageUrl", updatedData, completedUploads, totalUploads);
        }

        if (newImageUri2 != null) {
            uploadImageToCloudinary(newImageUri2, "step2ImageUrl", updatedData, completedUploads, totalUploads);
        }

        if (newImageUri3 != null) {
            uploadImageToCloudinary(newImageUri3, "step3ImageUrl", updatedData, completedUploads, totalUploads);
        }
    }

    private void uploadImageToCloudinary(Uri imageUri, String fieldKey,
                                         Map<String, Object> updatedData,
                                         int[] completedUploads, int totalUploads) {
        try {
            // Đọc stream từ Uri
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            byte[] imageBytes = new byte[inputStream.available()];
            inputStream.read(imageBytes);
            inputStream.close();

            // Tạo Multipart request body
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", "image.jpg",
                            RequestBody.create(imageBytes, MediaType.parse("image/*")))
                    .addFormDataPart("upload_preset", CLOUDINARY_UPLOAD_PRESET)
                    .build();

            Request request = new Request.Builder()
                    .url(CLOUDINARY_UPLOAD_URL)
                    .post(requestBody)
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> showToast("Lỗi tải ảnh lên Cloudinary: " + e.getMessage()));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        runOnUiThread(() -> showToast("Lỗi tải ảnh lên Cloudinary: " + response.message()));
                        return;
                    }
                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonObject = new JSONObject(responseBody);
                        String imageUrl = jsonObject.getString("secure_url");
                        updatedData.put(fieldKey, imageUrl);

                        if (++completedUploads[0] == totalUploads) {
                            runOnUiThread(() -> updateFirestore(updatedData));
                        }
                    } catch (JSONException e) {
                        runOnUiThread(() -> showToast("Lỗi phân tích dữ liệu trả về từ Cloudinary"));
                    }
                }
            });

        } catch (Exception e) {
            showToast("Lỗi xử lý ảnh: " + e.getMessage());
        }
    }

    private void updateFirestore(Map<String, Object> data) {
        db.collection("Cycles").document(documentId)
                .update(data)
                .addOnSuccessListener(unused -> {
                    showToast("Cập nhật thành công!");
                    finish();
                })
                .addOnFailureListener(e -> showToast("Lỗi cập nhật Firestore: " + e.getMessage()));
    }

    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(Edit_cycle.this, message, Toast.LENGTH_SHORT).show());
    }
}
