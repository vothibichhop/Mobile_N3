package com.example.duannhom;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryActivity extends AppCompatActivity {
    private RecyclerView rvCategories;
    private CategoryAdapter adapter;
    private List<Category> categoryList;
    private ImageView ivBannerProduct;
    private TextView tvBannerDesc, tvBannerProductName, tvCartBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        // 1. Ánh xạ các View
        rvCategories = findViewById(R.id.rvCategories);
        ivBannerProduct = findViewById(R.id.ivBannerProduct);
        tvBannerDesc = findViewById(R.id.tvBannerDesc);
        tvBannerProductName = findViewById(R.id.tvBannerProductName);
        tvCartBadge = findViewById(R.id.tvCartBadgeCategory);
        View btnCart = findViewById(R.id.btnCartCategory);
        View btnSearch = findViewById(R.id.btnSearchCategory); // Đã sửa ID ở đây

        // 2. Xử lý click Giỏ hàng
        if (btnCart != null) {
            btnCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        }

        // 2.1 Xử lý click Tìm kiếm
        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> startActivity(new Intent(this, SearchActivity.class)));
        }

        // 3. Thiết lập RecyclerView
        categoryList = new ArrayList<>();
        adapter = new CategoryAdapter(categoryList);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.setHasFixedSize(true);
        rvCategories.setAdapter(adapter);

        // 4. Xử lý Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavCategory);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.menu_category);
            bottomNav.setItemIconTintList(null);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.menu_home) {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                    return true;
                }
                return id == R.id.menu_category;
            });
        }

        // 5. Lấy dữ liệu
        fetchCategories();
        fetchBannerData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        CartManager.getInstance().updateBadgeFromServer(this, tvCartBadge);
    }

    private void fetchBannerData() {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getBanners().enqueue(new Callback<List<Banner>>() {
            @Override
            public void onResponse(Call<List<Banner>> call, Response<List<Banner>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Banner banner = response.body().get(0);
                    if (tvBannerProductName != null) tvBannerProductName.setText(banner.productName);
                    if (tvBannerDesc != null) tvBannerDesc.setText(banner.description);
                    if (ivBannerProduct != null && banner.imageUrl != null) {
                        Glide.with(CategoryActivity.this).load(banner.imageUrl).into(ivBannerProduct);
                    }
                }
            }
            @Override
            public void onFailure(Call<List<Banner>> call, Throwable t) {}
        });
    }

    private void fetchCategories() {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getCategories().enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoryList.clear();
                    categoryList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Log.e("API_ERROR", "Lỗi tải danh mục: " + response.code());
                    loadDummyDataIfEmpty();
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                Log.e("API_FAILURE", "Lỗi kết nối: " + t.getMessage());
                loadDummyDataIfEmpty();
            }
        });
    }

    private void loadDummyDataIfEmpty() {
        if (categoryList.isEmpty()) {
            categoryList.add(new Category("DM01", "Sữa bột trẻ em", 20));
            categoryList.add(new Category("DM02", "Bột ăn dặm", 25));
            categoryList.add(new Category("DM03", "Sữa bột người lớn", 24));
            categoryList.add(new Category("DM04", "Sữa chua ăn", 50));
            categoryList.add(new Category("DM05", "Sữa tươi nguyên chất", 50));
            categoryList.add(new Category("DM06", "Sữa đặc nguyên chất", 40));
            categoryList.add(new Category("DM07", "Sữa thực vật", 30));
            adapter.notifyDataSetChanged();
        }
    }
}
