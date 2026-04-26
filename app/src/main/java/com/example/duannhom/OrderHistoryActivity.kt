package com.example.duannhom

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

class OrderHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)

        val rvOrders = findViewById<RecyclerView>(R.id.rvOrders)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val orders = listOf(
            Order(
                "DH01234", "04/02/2026 14:30", "Đang giao", "199,000đ", "Chi tiết",
                listOf(
                    Product("Sữa tươi nguyên chất", 1, 45000, R.drawable.suatuoi),
                    Product("Sữa đặc có đường", 2, 35000, R.drawable.ongtho),
                    Product("Sữa chua việt quất", 3, 35000, R.drawable.suachua)
                )
            ),
            Order(
                "DH05678", "01/02/2026 8:00", "Hoàn thành", "356,000đ", "Đánh giá",
                listOf(
                    Product("Sữa chua việt quất", 2, 35000, R.drawable.suachua),
                    Product("Sữa bột trẻ em", 1, 286000, R.drawable.suabot)
                )
            ),
            Order(
                "DH09999", "28/01/2026 15:45", "Đã huỷ", "490,000đ", "Chi tiết",
                listOf(
                    Product("Sữa bột người lớn", 1, 490000, R.drawable.ensure)
                )
            )
        )

        rvOrders.layoutManager = LinearLayoutManager(this)
        rvOrders.adapter = OrderAdapter(orders) { order ->
            showOrderDetail(order)
        }
    }

    private fun showOrderDetail(order: Order) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.dialog_order_detail, null)

        view.findViewById<TextView>(R.id.tvDetailOrderId).text = order.orderId
        view.findViewById<TextView>(R.id.tvDetailDate).text = order.dateTime
        view.findViewById<TextView>(R.id.tvDetailStatus).text = order.status
        view.findViewById<TextView>(R.id.tvDetailTotal).text = order.total
        view.findViewById<TextView>(R.id.tvDetailSubtotal).text = order.total

        val productList = view.findViewById<LinearLayout>(R.id.llDetailProductList)
        order.products.forEach { product ->
            val pView = layoutInflater.inflate(R.layout.item_order_detail_product, null)
            pView.findViewById<TextView>(R.id.tvDetailProductName).text = product.name
            pView.findViewById<TextView>(R.id.tvDetailProductQtyPrice).text = "Số lượng: ${product.quantity} × ${String.format("%,d", product.price)}đ"
            pView.findViewById<ImageView>(R.id.ivDetailProductImage).setImageResource(product.imageRes)
            productList.addView(pView)
        }

        val timelineContainer = view.findViewById<LinearLayout>(R.id.llDetailTimeline)
        addTimelineItem(timelineContainer, "04/02/2026 15:00", "Đơn hàng đã đặt", "Đơn hàng của bạn đã được tạo thành công", true, true)
        addTimelineItem(timelineContainer, "05/02/2026 08:00", "Đang giao hàng", "Đơn hàng đang trên đường tới bạn", false, false)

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

    data class Product(val name: String, val quantity: Int, val price: Int, val imageRes: Int)
    data class Order(val orderId: String, val dateTime: String, val status: String, val total: String, val actionText: String, val products: List<Product>)

    class OrderAdapter(private val orders: List<Order>, private val onItemClick: (Order) -> Unit) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

        class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDateTime: TextView = view.findViewById(R.id.tvOrderDateTime)
            val tvStatus: TextView = view.findViewById(R.id.tvOrderStatus)
            val tvTotal: TextView = view.findViewById(R.id.tvTotalPrice)
            val btnAction: View = view.findViewById(R.id.btnAction)
            val llProductContainer: LinearLayout = view.findViewById(R.id.llProductContainer)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order_card, parent, false)
            return OrderViewHolder(view)
        }

        override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
            val order = orders[position]
            holder.tvDateTime.text = order.dateTime
            holder.tvStatus.text = order.status
            holder.tvTotal.text = order.total
            
            holder.btnAction.setOnClickListener { onItemClick(order) }

            when (order.status) {
                "Đang giao" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_status_delivering)
                    holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.status_delivering_text))
                }
                "Hoàn thành" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_status_completed)
                    holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.status_completed_text))
                }
                "Đã huỷ" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled)
                    holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.status_cancelled_text))
                }
            }

            holder.llProductContainer.removeAllViews()
            order.products.take(2).forEach { product ->
                val productView = LayoutInflater.from(holder.itemView.context).inflate(R.layout.item_order_product, holder.llProductContainer, false)
                productView.findViewById<TextView>(R.id.tvProductName).text = product.name
                productView.findViewById<TextView>(R.id.tvProductQuantity).text = "Số lượng: ${product.quantity}"
                productView.findViewById<ImageView>(R.id.ivProductImage).setImageResource(product.imageRes)
                holder.llProductContainer.addView(productView)
            }
        }

        override fun getItemCount() = orders.size
    }
}