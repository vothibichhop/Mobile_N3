package com.example.duannhom;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartManager {
    private static CartManager instance;
    private List<CartItem> cartItems;
    private int totalCount = 0;

    private CartManager() {
        cartItems = new ArrayList<>();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // Phương thức dùng chung để cập nhật Badge cho bất kỳ Activity nào
    public void updateBadgeFromServer(Context context, TextView tvBadge) {
        SharedPreferences prefs = context.getSharedPreferences("CartPrefs", Context.MODE_PRIVATE);
        String cartId = prefs.getString("cart_id", null);

        if (cartId == null || tvBadge == null) {
            if (tvBadge != null) tvBadge.setVisibility(View.GONE);
            return;
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getCartDetails(cartId).enqueue(new Callback<Cart>() {
            @Override
            public void onResponse(Call<Cart> call, Response<Cart> response) {
                if (response.isSuccessful() && response.body() != null) {
                    totalCount = response.body().getRealTotalQuantity();
                    if (totalCount > 0) {
                        tvBadge.setVisibility(View.VISIBLE);
                        tvBadge.setText(String.valueOf(totalCount));
                    } else {
                        tvBadge.setVisibility(View.GONE);
                    }
                }
            }
            @Override
            public void onFailure(Call<Cart> call, Throwable t) {}
        });
    }

    public int getCachedCount() {
        return totalCount;
    }

    public void addToCart(CartItem item) {
        // Cập nhật tạm thời list cục bộ nếu cần
        totalCount += item.quantity;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }
}
