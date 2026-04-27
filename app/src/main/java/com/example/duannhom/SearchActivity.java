package com.example.duannhom;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private LinearLayout llSuggestions, llRecommendedList;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        apiService = RetrofitClient.getClient().create(ApiService.class);

        etSearch = findViewById(R.id.etSearchDetail);
        ImageView btnClose = findViewById(R.id.btnClearSearch);
        llSuggestions = findViewById(R.id.llSuggestions);
        llRecommendedList = findViewById(R.id.llRecommendedList);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> finish());
        }

        // Lấy dữ liệu thật từ API ngay khi mở màn hình
        fetchInitialData();

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() > 0) {
                        performSearch(s.toString());
                    } else {
                        fetchInitialData();
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void fetchInitialData() {
        // 1. Lấy danh sách Loại sữa gợi ý
        apiService.searchCategories("").enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displaySuggestions(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {}
        });

        // 2. Lấy danh sách sản phẩm "Dành cho bạn" từ API thật
        apiService.getRecommendedProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displayRecommended(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                // Nếu API gợi ý lỗi, gọi API danh sách sữa chung để lấp đầy dữ liệu
                fetchMilkProductsAsFallback();
            }
        });
    }

    private void fetchMilkProductsAsFallback() {
        apiService.getMilkProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Chỉ lấy 3 sản phẩm đầu tiên để hiển thị gợi ý
                    List<Product> products = response.body();
                    if (products.size() > 3) products = products.subList(0, 3);
                    displayRecommended(products);
                }
            }
            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {}
        });
    }

    private void performSearch(String query) {
        apiService.searchCategories(query).enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displaySuggestions(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {}
        });
    }

    private void displaySuggestions(List<Category> categories) {
        if (llSuggestions == null) return;
        llSuggestions.removeAllViews();
        for (Category cat : categories) {
            TextView tv = new TextView(this);
            tv.setText(cat.name);
            tv.setTextColor(android.graphics.Color.parseColor("#5C4A9C"));
            tv.setPadding(0, 20, 0, 20);
            tv.setTextSize(15);
            tv.setClickable(true);
            tv.setFocusable(true);
            
            tv.setOnClickListener(v -> {
                Intent intent = new Intent(SearchActivity.this, CategoryDetailActivity.class);
                intent.putExtra("MA_DANH_MUC", cat.ma_danh_muc);
                startActivity(intent);
            });
            
            llSuggestions.addView(tv);
        }
    }

    private void displayRecommended(List<Product> products) {
        if (llRecommendedList == null) return;
        llRecommendedList.removeAllViews();
        for (Product p : products) {
            View itemView = LayoutInflater.from(this).inflate(R.layout.item_search_recommend, llRecommendedList, false);
            ImageView iv = itemView.findViewById(R.id.ivRecommend);
            TextView tv = itemView.findViewById(R.id.tvRecommendName);
            
            if (tv != null) tv.setText(p.name);
            
            String imgUrl = p.imageUrl;
            if (imgUrl != null && !imgUrl.startsWith("http")) {
                imgUrl = "http://10.0.3.2:8000" + imgUrl;
            }
            
            if (iv != null) {
                Glide.with(this).load(imgUrl).placeholder(R.drawable.thtruemilk).into(iv);
            }
            
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(this, ProductDetailActivity.class);
                intent.putExtra("PRODUCT_ID", p.id);
                startActivity(intent);
            });
            
            llRecommendedList.addView(itemView);
        }
    }
}
