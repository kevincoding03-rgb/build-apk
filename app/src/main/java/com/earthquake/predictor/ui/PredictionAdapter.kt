package com.earthquake.predictor.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.earthquake.predictor.R
import com.earthquake.predictor.data.model.PredictionResult

class PredictionAdapter : RecyclerView.Adapter<PredictionAdapter.ViewHolder>() {

    private var predictions: List<PredictionResult> = emptyList()

    fun submitList(data: List<PredictionResult>) {
        predictions = data
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_prediction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val prediction = predictions[position]

        holder.tvRegion.text = prediction.region
        holder.tvConfidence.text = "置信度: ${prediction.confidenceLevel}"
        holder.tvProbability.text = String.format("发生概率: %.0f%%", prediction.probability * 100)
        holder.tvEstimatedMag.text = String.format("预估震级: M%.1f", prediction.estimatedMagnitude)
        holder.tvTimeframe.text = "时间窗口: ${prediction.timeframe}"
        holder.tvDetails.text = prediction.analysisDetails

        // 进度条
        holder.progressProbability.progress = (prediction.probability * 100).toInt()

        // 置信度颜色
        val context = holder.itemView.context
        when (prediction.confidenceLevel) {
            "高" -> {
                holder.tvConfidence.setBackgroundColor(0xFFFFCDD2.toInt())
                holder.tvConfidence.setTextColor(0xFFB71C1C.toInt())
            }
            "中" -> {
                holder.tvConfidence.setBackgroundColor(0xFFFFECB3.toInt())
                holder.tvConfidence.setTextColor(0xFFE65100.toInt())
            }
            else -> {
                holder.tvConfidence.setBackgroundColor(0xFFE8F5E9.toInt())
                holder.tvConfidence.setTextColor(0xFF2E7D32.toInt())
            }
        }
    }

    override fun getItemCount() = predictions.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRegion: TextView = view.findViewById(R.id.tvRegion)
        val tvConfidence: TextView = view.findViewById(R.id.tvConfidence)
        val tvProbability: TextView = view.findViewById(R.id.tvProbability)
        val tvEstimatedMag: TextView = view.findViewById(R.id.tvEstimatedMag)
        val tvTimeframe: TextView = view.findViewById(R.id.tvTimeframe)
        val tvDetails: TextView = view.findViewById(R.id.tvDetails)
        val progressProbability: ProgressBar = view.findViewById(R.id.progressProbability)
    }
}
