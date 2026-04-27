package com.example.duannhom;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    private int quantity = 1;
    private long currentPriceValue = 0;
    private String currentSpecification = "";
    private TextView tvQuantity, tvProductName, tvProductPrice, tvProductDesc, tvSpecification, tvToolbarTitle, tvCartBadge;
    private ImageView ivProduct;
    private Button btnAddToCart;
    
    private View layoutOption1, layoutOption2;
    private TextView tvOption1Name, tvOption1Price, tvOption2Name, tvOption2Price;
    private RadioButton rbOption1, rbOption2;

    private Product currentProduct;
    private ApiService apiService;
    private static final String PREFS_NAME = "CartPrefs";
    private static final String KEY_CART_ID = "cart_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        apiService = RetrofitClient.getClient().create(ApiService.class);

        // Ánh xạ View cơ bản
        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView imgCart = findViewById(R.id.imgCartDetail);
        tvCartBadge = findViewById(R.id.tvCartBadgeDetail);
        TextView btnPlus = findViewById(R.id.btnPlus);
        TextView btnMinus = findViewById(R.id.btnMinus);
        tvQuantity = findViewById(R.id.tvQuantity);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        ivProduct = findViewById(R.id.ivProductDetail);
        tvProductName = findViewById(R.id.tvProductNameDetail);
        tvProductPrice = findViewById(R.id.tvProductPriceDetail);
        tvProductDesc = findViewById(R.id.tvDescriptionDetail);
        tvSpecification = findViewById(R.id.tvSpecificationDetail);

        // Ánh xạ View lựa chọn (Options)
        layoutOption1 = findViewById(R.id.option1);
        layoutOption2 = findViewById(R.id.option2);
        tvOption1Name = findViewById(R.id.tvOption1Name);
        tvOption1Price = findViewById(R.id.tvOption1Price);
        tvOption2Name = findViewById(R.id.tvOption2Name);
        tvOption2Price = findViewById(R.id.tvOption2Price);
        
        // Tìm RadioButton bên trong các Layout
        if (layoutOption1 instanceof android.view.ViewGroup) {
            rbOption1 = (RadioButton) ((android.view.ViewGroup) layoutOption1).getChildAt(0);
        }
        if (layoutOption2 instanceof android.view.ViewGroup) {
            rbOption2 = (RadioButton) ((android.view.ViewGroup) layoutOption2).getChildAt(0);
        }

        String productId = getIntent().getStringExtra("PRODUCT_ID");
        if (productId != null) {
            fetchProductDetail(productId);
        }

        btnBack.setOnClickListener(v -> finish());
        if (imgCart != null) {
            imgCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        }
        
        btnPlus.setOnClickListener(v -> { quantity++; updateCartButton(); });
        btnMinus.setOnClickListener(v -> { if (quantity > 1) { quantity--; updateCartButton(); } });

        btnAddToCart.setOnClickListener(v -> {
            if (currentProduct != null) {
                checkAndAddToCart();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        CartManager.getInstance().updateBadgeFromServer(this, tvCartBadge);
    }

    private void fetchProductDetail(String maSP) {
        apiService.getProductDetail(maSP).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentProduct = response.body();
                    displayProductData(currentProduct);
                }
            }
            @Override
            public void onFailure(Call<Product> call, Throwable t) {}
        });
    }

    private void displayProductData(Product product) {
        tvProductName.setText(product.name);
        tvToolbarTitle.setText(product.name);
        tvProductDesc.setText(product.description);
        tvSpecification.setText(product.specification);
        currentSpecification = product.specification;

        // Xử lý Lựa chọn mua (Options) từ Server
        List<Product.ProductOption> options = product.options;
        if (options != null && !options.isEmpty()) {
            // Hiển thị lựa chọn 1
            Product.ProductOption opt1 = options.get(0);
            tvOption1Name.setText(opt1.optionName);
            tvOption1Price.setText(opt1.displayPrice);
            
            layoutOption1.setOnClickListener(v -> selectOption(1, opt1));

            // Hiển thị lựa chọn 2 (Nếu server có trả về)
            if (options.size() > 1) {
                layoutOption2.setVisibility(View.VISIBLE);
                Product.ProductOption opt2 = options.get(1);
                tvOption2Name.setText(opt2.optionName);
                tvOption2Price.setText(opt2.displayPrice);
                layoutOption2.setOnClickListener(v -> selectOption(2, opt2));
            } else {
                layoutOption2.setVisibility(View.GONE);
            }

            // TỰ ĐỘNG CHỌN LỰA CHỌN ĐẦU TIÊN KHI MỞ MÀN HÌNH
            selectOption(1, opt1);

        } else {
            // Nếu không có options, lấy giá mặc định của sản phẩm
            try {
                currentPriceValue = Long.parseLong(product.price.replaceAll("[^0-9]", ""));
            } catch (Exception e) { currentPriceValue = 0; }
            if (layoutOption1 != null) layoutOption1.setVisibility(View.GONE);
            if (layoutOption2 != null) layoutOption2.setVisibility(View.GONE);
        }

        String imgUrl = product.imageUrl;
        if (imgUrl != null && !imgUrl.startsWith("http")) {
            imgUrl = "http://10.0.3.2:8000" + imgUrl;
        }
        Glide.with(this).load(imgUrl).placeholder(R.drawable.thtruemilk).into(ivProduct);
        
        updateCartButton();
    }

    private void selectOption(int index, Product.ProductOption option) {
        currentPriceValue = option.priceValue;
        currentSpecification = option.optionName;
        
        if (index == 1) {
            if (rbOption1 != null) rbOption1.setChecked(true);
            if (rbOption2 != null) rbOption2.setChecked(false);
            if (layoutOption1 != null) {
                layoutOption1.setAlpha(1.0f);
                layoutOption1.setBackgroundResource(R.drawable.bg_option_selected); // Cần có drawable này
            }
            if (layoutOption2 != null) {
                layoutOption2.setAlpha(0.6f);
                layoutOption2.setBackgroundResource(R.drawable.bg_button_outline);
            }
        } else {
            if (rbOption1 != null) rbOption1.setChecked(false);
            if (rbOption2 != null) rbOption2.setChecked(true);
            if (layoutOption1 != null) {
                layoutOption1.setAlpha(0.6f);
                layoutOption1.setBackgroundResource(R.drawable.bg_button_outline);
            }
            if (layoutOption2 != null) {
                layoutOption2.setAlpha(1.0f);
                layoutOption2.setBackgroundResource(R.drawable.bg_option_selected);
            }
        }
        updateCartButton();
    }

    private void updateCartButton() {
        if (tvQuantity != null) tvQuantity.setText(String.valueOf(quantity));
        long totalPrice = quantity * currentPriceValue;
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formattedPrice = formatter.format(totalPrice).replace(",", ".") + "đ";
        
        if (tvProductPrice != null) tvProductPrice.setText(formattedPrice);
        if (btnAddToCart != null) {
            btnAddToCart.setText(formattedPrice + " | Thêm vào giỏ");
        }
    }

    private void checkAndAddToCart() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String cartId = prefs.getString(KEY_CART_ID, null);

        if (cartId == null) {
            apiService.createCart().enqueue(new Callback<CartResponse>() {
                @Override
                public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String newCartId = response.body().getCartId();
                        prefs.edit().putString(KEY_CART_ID, newCartId).apply();
                        addToCartOnServer(newCartId);
                    }
                }
                @Override
                public void onFailure(Call<CartResponse> call, Throwable t) {}
            });
        } else {
            addToCartOnServer(cartId);
        }
    }

    private void addToCartOnServer(String cartId) {
        CartItem item = new CartItem(
                currentProduct.id,
                currentProduct.imageUrl,
                currentProduct.name,
                currentSpecification,
                currentPriceValue,
                quantity
        );

        apiService.addProductToCart(cartId, item).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
                    intent.putExtra("show_success", true);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {}
        });
    }
}
