package com.earthquake.predictor

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.earthquake.predictor.data.db.EarthquakeEntity
import com.earthquake.predictor.data.model.PredictionResult
import com.earthquake.predictor.data.model.SeismicStats
import com.earthquake.predictor.databinding.ActivityMainBinding
import com.earthquake.predictor.ui.EarthquakeAdapter
import com.earthquake.predictor.ui.EarthquakeViewModel
import com.earthquake.predictor.ui.PredictionAdapter
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: EarthquakeViewModel by viewModels()
    private val earthquakeAdapter = EarthquakeAdapter()
    private val predictionAdapter = PredictionAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerViews()
        setupButtons()
        setupChipGroup()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupRecyclerViews() {
        // 地震列表
        binding.rvEarthquakes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = earthquakeAdapter
        }

        // 预测结果列表
        binding.rvPredictions.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = predictionAdapter
        }
    }

    private fun setupButtons() {
        // 同步数据按钮
        binding.btnSync.setOnClickListener {
            viewModel.syncFromApi(30)
        }

        // 生成预测按钮
        binding.btnPredict.setOnClickListener {
            viewModel.generatePredictions()
        }
    }

    private fun setupChipGroup() {
        binding.chipGroupMagnitude.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener

            val checkedChip = findViewById<Chip>(checkedIds[0])
            when (checkedChip?.id) {
                R.id.chipAll -> viewModel.loadAll()
                R.id.chip3 -> viewModel.filterByMagnitude(3.0)
                R.id.chip4 -> viewModel.filterByMagnitude(4.0)
                R.id.chip5 -> viewModel.filterByMagnitude(5.0)
            }
        }
    }

    private fun observeViewModel() {
        // 观察地震数据
        viewModel.earthquakes.observe(this) { earthquakes ->
            earthquakeAdapter.submitList(earthquakes)
            binding.tvEmptyView.visibility = if (earthquakes.isEmpty()) View.VISIBLE else View.GONE
        }

        // 观察预测结果
        viewModel.predictions.observe(this) { predictions ->
            if (predictions.isNotEmpty()) {
                binding.cardPredictions.visibility = View.VISIBLE
                predictionAdapter.submitList(predictions)
            }
        }

        // 观察统计数据
        viewModel.stats.observe(this) { stats ->
            updateStatsUI(stats)
        }

        // 观察加载状态
        viewModel.isLoading.observe(this) { isLoading ->
            binding.loadingOverlay.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // 观察错误信息
        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        // 观察同步结果
        viewModel.syncResult.observe(this) { result ->
            result?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearSyncResult()
            }
        }
    }

    private fun updateStatsUI(stats: SeismicStats) {
        binding.tvTotalCount.text = stats.totalEarthquakes.toString()
        binding.tvAvgMagnitude.text = String.format("%.1f", stats.averageMagnitude)
        binding.tvMaxMagnitude.text = String.format("%.1f", stats.maxMagnitude)
        binding.tvTrend.text = stats.recentTrend
        binding.tvSignificantCount.text = "显著地震(M≥4.5): ${stats.significantCount}"

        // 趋势颜色
        val trendColor = when (stats.recentTrend) {
            "活跃度上升" -> ContextCompat.getColor(this, R.color.red_500)
            "活跃度下降" -> ContextCompat.getColor(this, R.color.green_500)
            else -> ContextCompat.getColor(this, R.color.blue_700)
        }
        binding.tvTrend.setTextColor(trendColor)
    }
}
