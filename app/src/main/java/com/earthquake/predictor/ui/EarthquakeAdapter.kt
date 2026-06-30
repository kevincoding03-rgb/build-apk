package com.earthquake.predictor.ui

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.earthquake.predictor.R
import com.earthquake.predictor.data.db.EarthquakeEntity
import java.text.SimpleDateFormat
import java.util.*

class EarthquakeAdapter : RecyclerView.Adapter<EarthquakeAdapter.ViewHolder>() {

    private var earthquakes: List<EarthquakeEntity> = emptyList()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    fun submitList(data: List<EarthquakeEntity>) {
        earthquakes = data
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_earthquake, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val earthquake = earthquakes[position]
        val context = holder.itemView.context

        // 震级
        holder.tvMagnitude.text = String.format("%.1f", earthquake.magnitude)

        // 震级颜色
        val magnitudeColor = getMagnitudeColor(earthquake.magnitude)
        val bgDrawable = holder.magnitudeIndicator.background as? GradientDrawable
        bgDrawable?.setColor(magnitudeColor)

        // 位置
        holder.tvPlace.text = earthquake.place

        // 时间
        holder.tvTime.text = if (earthquake.time > 0) {
            dateFormat.format(Date(earthquake.time))
        } else {
            "--"
        }

        // 深度
        holder.tvDepth.text = String.format("深度: %.1fkm", earthquake.depth)

        // 坐标
        holder.tvCoordinates.text = String.format(
            "%.2f°%s, %.2f°%s",
            kotlin.math.abs(earthquake.latitude),
            if (earthquake.latitude >= 0) "N" else "S",
            kotlin.math.abs(earthquake.longitude),
            if (earthquake.longitude >= 0) "E" else "W"
        )

        // 警报级别
        if (earthquake.alertLevel != "none" && earthquake.alertLevel.isNotEmpty()) {
            holder.tvAlertBadge.visibility = View.VISIBLE
            holder.tvAlertBadge.text = earthquake.alertLevel.uppercase()
            val alertColor = when (earthquake.alertLevel) {
                "green" -> ContextCompat.getColor(context, R.color.green_500)
                "yellow" -> ContextCompat.getColor(context, R.color.yellow_500)
                "orange" -> ContextCompat.getColor(context, R.color.orange_500)
                "red" -> ContextCompat.getColor(context, R.color.red_500)
                else -> ContextCompat.getColor(context, R.color.gray_500)
            }
            holder.tvAlertBadge.setBackgroundColor(alertColor)
        } else {
            holder.tvAlertBadge.visibility = View.GONE
        }
    }

    override fun getItemCount() = earthquakes.size

    private fun getMagnitudeColor(magnitude: Double): Int {
        val contextRef = earthquakes.firstOrNull()?.let { null }
        return when {
            magnitude < 3.0 -> 0xFF4CAF50.toInt()  // 绿色
            magnitude < 4.0 -> 0xFFFFC107.toInt()  // 黄色
            magnitude < 5.0 -> 0xFFFF9800.toInt()  // 橙色
            magnitude < 6.0 -> 0xFFF44336.toInt()  // 红色
            magnitude < 7.0 -> 0xFF9C27B0.toInt()  // 紫色
            else -> 0xFFB71C1C.toInt()              // 深红
        }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val magnitudeIndicator: LinearLayout = view.findViewById(R.id.magnitudeIndicator)
        val tvMagnitude: TextView = view.findViewById(R.id.tvMagnitude)
        val tvPlace: TextView = view.findViewById(R.id.tvPlace)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvDepth: TextView = view.findViewById(R.id.tvDepth)
        val tvCoordinates: TextView = view.findViewById(R.id.tvCoordinates)
        val tvAlertBadge: TextView = view.findViewById(R.id.tvAlertBadge)
    }
}
