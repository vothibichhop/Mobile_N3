package com.example.duannhom;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Cart {
    @SerializedName("ma_gio_hang")
    public String maGioHang;

    @SerializedName("tong_so_luong")
    public int totalQuantity;

    @SerializedName("tong_tien")
    public long totalPrice;

    @SerializedName("items")
    public List<CartItem> items;

    public int getRealTotalQuantity() {
        if (totalQuantity > 0) return totalQuantity;
        int count = 0;
        if (items != null) {
            for (CartItem item : items) {
                count += item.quantity;
            }
        }
        return count;
    }
}
