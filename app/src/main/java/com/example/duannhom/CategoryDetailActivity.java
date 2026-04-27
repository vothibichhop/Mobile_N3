package com.example.duannhom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvDescription, tvCartBadge;
    private RecyclerView rv;
    private List<Product> productList;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_detail);

        // 1. Ánh xạ View
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        rv = findViewById(R.id.rvCategoryProducts);
        ImageView btnBack = findViewById(R.id.btnBack);
        
        // GIỎ HÀNG
        View btnCart = findViewById(R.id.btnCartDetail); 
        tvCartBadge = findViewById(R.id.tvCartBadgeDetail);

        // 2. Thiết lập RecyclerView
        rv.setLayoutManager(new GridLayoutManager(this, 1)); // Chuyển sang 1 cột để giống ảnh bạn gửi
        productList = new ArrayList<>();
        adapter = new ProductAdapter(productList);
        rv.setAdapter(adapter);

        // 3. Xử lý nút quay lại
        btnBack.setOnClickListener(v -> finish());

        // 4. Xử lý click Giỏ hàng
        if (btnCart != null) {
            btnCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        }

        // 5. Nhận mã danh mục và lấy dữ liệu
        String maDanhMuc = getIntent().getStringExtra("MA_DANH_MUC");
        if (maDanhMuc != null) {
            fetchCategoryDetail(maDanhMuc);
        }

        // 6. Nút tìm kiếm
        ImageView ivSearch = findViewById(R.id.ivSearchCategoryDetail);
        if (ivSearch != null) {
            ivSearch.setOnClickListener(v -> startActivity(new Intent(this, SearchActivity.class)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // LUÔN CẬP NHẬT BADGE TỪ SERVER KHI QUAY LẠI
        CartManager.getInstance().updateBadgeFromServer(this, tvCartBadge);
    }

    private void fetchCategoryDetail(String maLoai) {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getCategoryDetail(maLoai).enqueue(new Callback<Category>() {
            @Override
            public void onResponse(Call<Category> call, Response<Category> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Category category = response.body();
                    if (tvTitle != null) tvTitle.setText(category.name);
                    if (tvDescription != null) tvDescription.setText(category.mo_ta);
                    if (category.san_pham != null) {
                        productList.clear();
                        productList.addAll(category.san_pham);
                        adapter.notifyDataSetChanged();
                    }
                }
            }
            @Override
            public void onFailure(Call<Category> call, Throwable t) {}
        });
    }
}
