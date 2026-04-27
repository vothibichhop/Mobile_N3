package com.example.duannhom

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)

        val rvOrders = findViewById<RecyclerView>(R.id.rvOrders)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        
        btnBack.setOnClickListener { finish() }

        rvOrders.layoutManager = LinearLayoutManager(this)
        fetchOrderHistory(rvOrders)
    }

    private fun fetchOrderHistory(recyclerView: RecyclerView) {
        val apiService = RetrofitClient.getClient().create(ApiService::class.java)
        apiService.orderHistory.enqueue(object : Callback<List<OrderResponse>> {
            override fun onResponse(call: Call<List<OrderResponse>>, response: Response<List<OrderResponse>>) {
                if (response.isSuccessful && response.body() != null) {
                    recyclerView.adapter = OrderAdapter(response.body()!!) { order ->
                        showOrderDetail(order)
                    }
                } else {
                    Toast.makeText(this@OrderHistoryActivity, "Không thể lấy dữ liệu đơn hàng", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<OrderResponse>>, t: Throwable) {
                Toast.makeText(this@OrderHistoryActivity, "Lỗi kết nối: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showOrderDetail(order: OrderResponse) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.dialog_order_detail, null)

        view.findViewById<TextView>(R.id.tvDetailOrderId).text = order.id
        view.findViewById<TextView>(R.id.tvDetailDate).text = order.ngayDat
        view.findViewById<TextView>(R.id.tvDetailStatus).text = order.trangThai
        view.findViewById<TextView>(R.id.tvDetailTotal).text = String.format("%,.0fđ", order.tongTien)
        view.findViewById<TextView>(R.id.tvDetailSubtotal).text = String.format("%,.0fđ", order.tongTien)

        val productListContainer = view.findViewById<LinearLayout>(R.id.llDetailProductList)
        order.sanPham.forEach { product ->
            val pView = layoutInflater.inflate(R.layout.item_order_detail_product, null)
            pView.findViewById<TextView>(R.id.tvDetailProductName).text = product.tenSp
            pView.findViewById<TextView>(R.id.tvDetailProductQtyPrice).text =
                "Số lượng: ${product.soLuong} × ${String.format("%,.0fđ", product.giaBan)}"

            val ivProductImage = pView.findViewById<ImageView>(R.id.ivDetailProductImage)
            Glide.with(this).load(product.hinhAnh).into(ivProductImage)

            productListContainer.addView(pView)
        }

        val timelineContainer = view.findViewById<LinearLayout>(R.id.llDetailTimeline)
        // Dữ liệu timeline tạm thời (có thể lấy từ API nếu Backend hỗ trợ)
        addTimelineItem(timelineContainer, order.ngayDat, "Đơn hàng đã đặt", "Đơn hàng của bạn đã được tạo thành công", true, false)
        addTimelineItem(timelineContainer, "Vừa xong", "Đang xử lý", "Đơn hàng đang được chuẩn bị", false, true)

        dialog.setContentView(view)
        dialog.show()
    }

    private fun addTimelineItem(container: LinearLayout, time: String, title: String, desc: String, isFirst: Boolean, isLast: Boolean) {
        val tView = layoutInflater.inflate(R.layout.item_order_timeline, null)
        tView.findViewById<TextView>(R.id.tvTimelineTime).text = time
        tView.findViewById<TextView>(R.id.tvTimelineTitle).text = title
        tView.findViewById<TextView>(R.id.tvTimelineDesc).text = desc

        if (isFirst) tView.findViewById<View>(R.id.viewTopLine).visibility = View.INVISIBLE
        if (isLast) tView.findViewById<View>(R.id.viewBottomLine).visibility = View.INVISIBLE

        container.addView(tView)
    }

    class OrderAdapter(
        private val orders: List<OrderResponse>,
        private val onDetailClick: (OrderResponse) -> Unit
    ) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

        class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDateTime: TextView = view.findViewById(R.id.tvOrderDateTime)
            val tvStatus: TextView = view.findViewById(R.id.tvOrderStatus)
            val tvTotal: TextView = view.findViewById(R.id.tvTotalPrice)
            val llProductContainer: LinearLayout = view.findViewById(R.id.llProductContainer)
            val btnAction: View = view.findViewById(R.id.btnAction)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order_card, parent, false)
            return OrderViewHolder(view)
        }

        override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
            val order = orders[position]
            holder.tvDateTime.text = order.ngayDat
            holder.tvStatus.text = order.trangThai
            holder.tvTotal.text = String.format("%,.0fđ", order.tongTien)

            when (order.trangThai) {
                "Đang giao" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_status_delivering)
                    holder.tvStatus.setTextColor(holder.itemView.context.getColor(android.R.color.holo_blue_dark))
                }
                "Hoàn thành" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_status_completed)
                    holder.tvStatus.setTextColor(holder.itemView.context.getColor(android.R.color.holo_green_dark))
                }
                "Đã hủy" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled)
                    holder.tvStatus.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
                }
            }

            holder.llProductContainer.removeAllViews()
            order.sanPham.forEach { product ->
                val productView = LayoutInflater.from(holder.itemView.context).inflate(R.layout.item_order_product, holder.llProductContainer, false)
                productView.findViewById<TextView>(R.id.tvProductName).text = product.tenSp
                productView.findViewById<TextView>(R.id.tvProductQuantity).text = "Số lượng: ${product.soLuong}"
                
                val ivProductImage = productView.findViewById<ImageView>(R.id.ivProductImage)
                Glide.with(holder.itemView.context).load(product.hinhAnh).into(ivProductImage)
                
                holder.llProductContainer.addView(productView)
            }
            
            holder.btnAction.setOnClickListener { onDetailClick(order) }
        }

        override fun getItemCount() = orders.size
    }
}