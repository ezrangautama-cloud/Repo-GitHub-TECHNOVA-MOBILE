package com.technova.mobile

import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.technova.mobile.data.local.entity.CalculationHistoryEntity
import com.technova.mobile.data.model.ApplianceItem
import com.technova.mobile.data.model.ElectricalCalculationResult
import com.technova.mobile.data.repository.AuthRepository
import com.technova.mobile.data.repository.CalculatorRepository
import com.technova.mobile.databinding.ActivityMainBinding
import com.technova.mobile.databinding.ItemApplianceRowBinding
import com.technova.mobile.utils.ValidationUtils
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var authRepository: AuthRepository
    private lateinit var calculatorRepository: CalculatorRepository
    private lateinit var historyAdapter: CalculationHistoryAdapter

    private val applianceRows = mutableListOf<ApplianceRowHolder>()
    private var selectedTopicIndex = 0

    private data class ApplianceRowHolder(
        val binding: ItemApplianceRowBinding,
        var useVoltAmpereMode: Boolean = false
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        authRepository = AuthRepository(this)
        // Guard check: ensure valid user session
        if (authRepository.getCurrentSession() == null) {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
            return
        }

        calculatorRepository = CalculatorRepository(this)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupProductLists()
        setupNavigationTabs()
        setupHeroActions()
        setupConsultationForm()
        setupEngineeringCalculator()
        setupProfileMenu()
    }

    private fun setupProfileMenu() {
        binding.ivUserProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupProductLists() {
        val allProducts = ProductData.sampleProducts

        // Home shows first 3 products
        val homeProducts = allProducts.take(3)
        binding.rvHomeProducts.layoutManager = LinearLayoutManager(this)
        binding.rvHomeProducts.adapter = ProductAdapter(homeProducts) { product ->
            openProductDetail(product)
        }

        // Products tab shows all products
        binding.rvAllProducts.layoutManager = LinearLayoutManager(this)
        binding.rvAllProducts.adapter = ProductAdapter(allProducts) { product ->
            openProductDetail(product)
        }
    }

    private fun openProductDetail(product: Product) {
        val intent = Intent(this, ProductDetailActivity::class.java).apply {
            putExtra(ProductDetailActivity.EXTRA_PRODUCT, product)
        }
        startActivity(intent)
    }

    private fun setupHeroActions() {
        // "Explore Products →" switches to the Products tab
        binding.btnHomeExploreProducts.setOnClickListener {
            selectTab(1)
        }

        // "View All >" switches to the Products tab
        binding.tvHomeViewAllProducts.setOnClickListener {
            selectTab(1)
        }

        // "Consultation" switches to the Consultation tab
        binding.btnHomeConsultation.setOnClickListener {
            selectTab(2)
        }

        // "Open Calculator" switches to the Calculator tab
        binding.btnOpenCalculator.setOnClickListener {
            selectTab(3)
        }
    }

    private fun setupNavigationTabs() {
        binding.navHome.setOnClickListener { selectTab(0) }
        binding.navProducts.setOnClickListener { selectTab(1) }
        binding.navConsultation.setOnClickListener { selectTab(2) }
        binding.navCalculator.setOnClickListener { selectTab(3) }
    }

    private fun selectTab(tabIndex: Int) {
        val activeColor = ContextCompat.getColor(this, R.color.nav_active)
        val inactiveColor = ContextCompat.getColor(this, R.color.nav_inactive)

        // Reset visibility of content containers
        binding.scrollHome.visibility = if (tabIndex == 0) View.VISIBLE else View.GONE
        binding.scrollProducts.visibility = if (tabIndex == 1) View.VISIBLE else View.GONE
        binding.scrollConsultation.visibility = if (tabIndex == 2) View.VISIBLE else View.GONE
        binding.scrollCalculator.visibility = if (tabIndex == 3) View.VISIBLE else View.GONE

        // Update Nav Item 1: Home
        val isHome = tabIndex == 0
        binding.ivNavHome.imageTintList = ColorStateList.valueOf(if (isHome) activeColor else inactiveColor)
        binding.tvNavHome.setTextColor(if (isHome) activeColor else inactiveColor)
        binding.tvNavHome.paint.isFakeBoldText = isHome

        // Update Nav Item 2: Products
        val isProducts = tabIndex == 1
        binding.ivNavProducts.imageTintList = ColorStateList.valueOf(if (isProducts) activeColor else inactiveColor)
        binding.tvNavProducts.setTextColor(if (isProducts) activeColor else inactiveColor)
        binding.tvNavProducts.paint.isFakeBoldText = isProducts

        // Update Nav Item 3: Consultation
        val isConsultation = tabIndex == 2
        binding.ivNavConsultation.imageTintList = ColorStateList.valueOf(if (isConsultation) activeColor else inactiveColor)
        binding.tvNavConsultation.setTextColor(if (isConsultation) activeColor else inactiveColor)
        binding.tvNavConsultation.paint.isFakeBoldText = isConsultation

        // Update Nav Item 4: Calculator
        val isCalculator = tabIndex == 3
        binding.ivNavCalculator.imageTintList = ColorStateList.valueOf(if (isCalculator) activeColor else inactiveColor)
        binding.tvNavCalculator.setTextColor(if (isCalculator) activeColor else inactiveColor)
        binding.tvNavCalculator.paint.isFakeBoldText = isCalculator
    }

    // ================= CONSULTATION FORM LOGIC =================
    private fun setupConsultationForm() {
        val topics = listOf(binding.topic1, binding.topic2, binding.topic3, binding.topic4)
        topics.forEachIndexed { index, layout ->
            layout.setOnClickListener {
                updateSelectedTopic(index)
            }
        }

        binding.btnSubmitConsultation.setOnClickListener {
            val name = binding.etConsultName.text.toString().trim()
            val email = binding.etConsultEmail.text.toString().trim()
            val institution = binding.etConsultInstitution.text.toString().trim()
            val message = binding.etConsultMessage.text.toString().trim()

            if (name.isEmpty()) {
                binding.etConsultName.error = "Nama wajib diisi"
                binding.etConsultName.requestFocus()
                return@setOnClickListener
            }

            val emailValidation = ValidationUtils.validateEmail(email)
            if (!emailValidation.isValid) {
                binding.etConsultEmail.error = emailValidation.errorMessage
                binding.etConsultEmail.requestFocus()
                return@setOnClickListener
            }

            val topicName = when (selectedTopicIndex) {
                0 -> "IoT & Embedded System"
                1 -> "Renewable Energy / PLTS"
                2 -> "Electronics Prototyping"
                else -> "Curriculum & Training"
            }

            val waMessage = buildString {
                append("Halo Technova, saya $name")
                if (institution.isNotEmpty()) append(" dari $institution")
                append(".\nTopik: $topicName")
                if (message.isNotEmpty()) append("\nPesan: $message")
            }

            Toast.makeText(this, "Permintaan konsultasi berhasil diajukan!", Toast.LENGTH_SHORT).show()
            openWhatsApp(waMessage)
        }
    }

    private fun updateSelectedTopic(index: Int) {
        selectedTopicIndex = index
        val bgSelected = ContextCompat.getDrawable(this, R.drawable.bg_topic_selected)
        val bgUnselected = ContextCompat.getDrawable(this, R.drawable.bg_topic_unselected)
        val iconDark = ContextCompat.getDrawable(this, R.drawable.ic_radio_dark)
        val iconLight = ContextCompat.getDrawable(this, R.drawable.ic_radio_light)

        binding.topic1.background = if (index == 0) bgSelected else bgUnselected
        binding.radioTopic1.setImageDrawable(if (index == 0) iconDark else iconLight)

        binding.topic2.background = if (index == 1) bgSelected else bgUnselected
        binding.radioTopic2.setImageDrawable(if (index == 1) iconDark else iconLight)

        binding.topic3.background = if (index == 2) bgSelected else bgUnselected
        binding.radioTopic3.setImageDrawable(if (index == 2) iconDark else iconLight)

        binding.topic4.background = if (index == 3) bgSelected else bgUnselected
        binding.radioTopic4.setImageDrawable(if (index == 3) iconDark else iconLight)
    }

    // ================= ELECTRICAL CALCULATOR & ROOM HISTORY LOGIC =================
    private fun setupEngineeringCalculator() {
        historyAdapter = CalculationHistoryAdapter(
            onRestoreClick = { history -> restoreFromHistory(history) },
            onDeleteClick = { history -> confirmDeleteHistoryItem(history) }
        )
        binding.rvCalculationHistory.layoutManager = LinearLayoutManager(this)
        binding.rvCalculationHistory.adapter = historyAdapter

        // Start with one clean appliance row ready for input
        resetCalculatorForm()

        binding.btnAddAppliance.setOnClickListener {
            addApplianceRow()
        }

        binding.btnCalculate.setOnClickListener {
            performElectricalCalculation(saveToHistory = true)
        }

        binding.btnResetCalc.setOnClickListener {
            resetCalculatorForm()
            Toast.makeText(this, "Kalkulator direset.", Toast.LENGTH_SHORT).show()
        }

        binding.btnClearHistory.setOnClickListener {
            confirmClearAllHistory()
        }

        // Quick presets
        binding.presetContohRumah.setOnClickListener {
            loadPdfExampleAppliances()
        }
        binding.presetLampu.setOnClickListener {
            addPresetAppliance(ApplianceItem("Lampu LED", 10.0, 5, 10.0))
        }
        binding.presetAc.setOnClickListener {
            addPresetAppliance(ApplianceItem("AC 1/2 PK", 400.0, 1, 8.0))
        }
        binding.presetKulkas.setOnClickListener {
            addPresetAppliance(ApplianceItem("Kulkas", 150.0, 1, 24.0))
        }
        binding.presetTv.setOnClickListener {
            addPresetAppliance(ApplianceItem("TV LED", 80.0, 1, 5.0))
        }
        binding.presetKipas.setOnClickListener {
            addPresetAppliance(ApplianceItem("Kipas Angin", 50.0, 1, 8.0))
        }

        observeCalculationHistory()
    }

    private fun observeCalculationHistory() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                calculatorRepository.getCurrentUserHistory().collect { historyList ->
                    historyAdapter.submitList(historyList)
                    val isEmpty = historyList.isEmpty()
                    binding.layoutEmptyHistory.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    binding.rvCalculationHistory.visibility = if (isEmpty) View.GONE else View.VISIBLE
                    binding.btnClearHistory.visibility = if (isEmpty) View.GONE else View.VISIBLE
                }
            }
        }
    }

    private fun addPresetAppliance(preset: ApplianceItem) {
        if (applianceRows.size == 1 && isRowBlank(applianceRows.first())) {
            populateRow(applianceRows.first(), preset)
        } else {
            addApplianceRow(preset)
        }
    }

    private fun loadPdfExampleAppliances() {
        val sampleItems = listOf(
            ApplianceItem("Lampu LED", 10.0, 5, 10.0),
            ApplianceItem("AC 1/2 PK", 400.0, 1, 8.0),
            ApplianceItem("Kulkas", 150.0, 1, 24.0)
        )
        clearApplianceRows()
        binding.etCalcTitle.setText("Contoh Beban Rumah")
        sampleItems.forEach { addApplianceRow(it) }
        performElectricalCalculation(saveToHistory = false)
        Toast.makeText(
            this,
            "Contoh 3 peralatan dimuat. Tekan \"Hitung Daya Beban\" untuk menyimpan ke riwayat.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun resetCalculatorForm() {
        binding.etCalcTitle.text?.clear()
        clearApplianceRows()
        addApplianceRow()
        resetOutputDisplay()
    }

    private fun clearApplianceRows() {
        applianceRows.clear()
        binding.containerAppliances.removeAllViews()
    }

    private fun addApplianceRow(prefill: ApplianceItem? = null) {
        val rowBinding = ItemApplianceRowBinding.inflate(
            LayoutInflater.from(this),
            binding.containerAppliances,
            false
        )
        val holder = ApplianceRowHolder(binding = rowBinding, useVoltAmpereMode = false)

        rowBinding.btnModeWatt.setOnClickListener {
            setRowInputMode(holder, useVaMode = false)
        }
        rowBinding.btnModeVA.setOnClickListener {
            setRowInputMode(holder, useVaMode = true)
        }
        rowBinding.btnRemoveAppliance.setOnClickListener {
            if (applianceRows.size <= 1) {
                clearRowFields(holder)
                Toast.makeText(
                    this,
                    "Minimal 1 baris peralatan. Input telah dikosongkan.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                applianceRows.remove(holder)
                binding.containerAppliances.removeView(rowBinding.root)
                refreshRowIndices()
            }
        }

        applianceRows.add(holder)
        binding.containerAppliances.addView(rowBinding.root)

        if (prefill != null) {
            populateRow(holder, prefill)
        } else {
            setRowInputMode(holder, useVaMode = false)
        }
        refreshRowIndices()
    }

    private fun populateRow(holder: ApplianceRowHolder, item: ApplianceItem) {
        val rowBinding = holder.binding
        rowBinding.etApplianceName.setText(item.name)
        rowBinding.etQuantity.setText(item.quantity.toString())
        rowBinding.etDuration.setText(formatPlainNumber(item.durationHoursPerDay))

        val hasVoltageAndCurrent = item.voltageVolt != null && item.currentAmpere != null
        setRowInputMode(holder, useVaMode = hasVoltageAndCurrent)
        if (hasVoltageAndCurrent) {
            rowBinding.etApplianceVoltage.setText(formatPlainNumber(item.voltageVolt!!))
            rowBinding.etApplianceCurrent.setText(formatPlainNumber(item.currentAmpere!!))
            rowBinding.etPowerWatt.text?.clear()
        } else {
            rowBinding.etPowerWatt.setText(formatPlainNumber(item.effectivePowerWatt))
            rowBinding.etApplianceVoltage.text?.clear()
            rowBinding.etApplianceCurrent.text?.clear()
        }
    }

    private fun setRowInputMode(holder: ApplianceRowHolder, useVaMode: Boolean) {
        holder.useVoltAmpereMode = useVaMode
        val rowBinding = holder.binding
        val activeTextColor = ContextCompat.getColor(this, R.color.white)
        val inactiveTextColor = ContextCompat.getColor(this, R.color.text_slate_secondary)

        if (useVaMode) {
            rowBinding.btnModeWatt.background = null
            rowBinding.btnModeWatt.setTextColor(inactiveTextColor)
            rowBinding.btnModeVA.setBackgroundResource(R.drawable.bg_btn_navy_pill)
            rowBinding.btnModeVA.setTextColor(activeTextColor)
            rowBinding.layoutWattInput.visibility = View.GONE
            rowBinding.layoutVaInput.visibility = View.VISIBLE
        } else {
            rowBinding.btnModeWatt.setBackgroundResource(R.drawable.bg_btn_navy_pill)
            rowBinding.btnModeWatt.setTextColor(activeTextColor)
            rowBinding.btnModeVA.background = null
            rowBinding.btnModeVA.setTextColor(inactiveTextColor)
            rowBinding.layoutWattInput.visibility = View.VISIBLE
            rowBinding.layoutVaInput.visibility = View.GONE
        }
    }

    private fun clearRowFields(holder: ApplianceRowHolder) {
        holder.binding.etApplianceName.text?.clear()
        holder.binding.etPowerWatt.text?.clear()
        holder.binding.etApplianceVoltage.text?.clear()
        holder.binding.etApplianceCurrent.text?.clear()
        holder.binding.etQuantity.setText("1")
        holder.binding.etDuration.text?.clear()
        setRowInputMode(holder, useVaMode = false)
    }

    private fun isRowBlank(holder: ApplianceRowHolder): Boolean {
        val b = holder.binding
        return b.etApplianceName.text.isNullOrBlank() &&
            b.etPowerWatt.text.isNullOrBlank() &&
            b.etApplianceVoltage.text.isNullOrBlank() &&
            b.etApplianceCurrent.text.isNullOrBlank() &&
            b.etDuration.text.isNullOrBlank()
    }

    private fun refreshRowIndices() {
        applianceRows.forEachIndexed { index, holder ->
            holder.binding.tvApplianceIndex.text = "Peralatan #${index + 1}"
        }
    }

    private fun collectApplianceItems(): List<ApplianceItem> {
        return applianceRows.map { holder ->
            val b = holder.binding
            val name = b.etApplianceName.text?.toString()?.trim().orEmpty()
            val quantity = b.etQuantity.text?.toString()?.trim()?.toIntOrNull() ?: 0
            val duration = b.etDuration.text?.toString()?.trim()?.toDoubleOrNull() ?: -1.0

            if (holder.useVoltAmpereMode) {
                val voltage = b.etApplianceVoltage.text?.toString()?.trim()?.toDoubleOrNull() ?: 0.0
                val current = b.etApplianceCurrent.text?.toString()?.trim()?.toDoubleOrNull() ?: 0.0
                ApplianceItem.fromVoltageAndCurrent(
                    name = name,
                    voltageVolt = voltage,
                    currentAmpere = current,
                    quantity = quantity,
                    durationHoursPerDay = duration
                )
            } else {
                val powerWatt = b.etPowerWatt.text?.toString()?.trim()?.toDoubleOrNull() ?: 0.0
                ApplianceItem(
                    name = name,
                    powerWatt = powerWatt,
                    quantity = quantity,
                    durationHoursPerDay = duration
                )
            }
        }
    }

    private fun performElectricalCalculation(saveToHistory: Boolean) {
        val items = collectApplianceItems()
        val validation = calculatorRepository.validateInputs(items)
        if (!validation.isValid) {
            Toast.makeText(
                this,
                validation.errorMessage ?: "Periksa kembali data peralatan listrik.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val title = binding.etCalcTitle.text?.toString()?.trim().orEmpty()
            .ifEmpty { "Perhitungan Daya Rumah" }

        if (saveToHistory) {
            lifecycleScope.launch {
                val (result, _) = calculatorRepository.calculateAndSave(items, title)
                displayCalculationResult(result)
                Toast.makeText(
                    this@MainActivity,
                    "Perhitungan selesai & disimpan ke riwayat.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            val result = calculatorRepository.calculate(items)
            displayCalculationResult(result)
        }
    }

    private fun displayCalculationResult(result: ElectricalCalculationResult) {
        val idFormatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

        binding.tvOutputApplianceCount.text = "${result.items.size} Peralatan"
        binding.tvResultPowerWatts.text = "${formatPlainNumber(result.totalPowerWatt)} W"
        binding.tvResultPowerKiloWatts.text = "(${formatDecimal(result.totalPowerKw)} kW)"
        binding.tvResultEnergyKwh.text = "${formatDecimal(result.dailyEnergyKwh)} kWh/hari"
        binding.tvResultEnergyWh.text = "${idFormatter.format(result.dailyEnergyWh.toLong())} Wh/hari"
        binding.tvResultPln.text = result.recommendedPlnPower
        binding.tvResultSafetyVa.text = "Safety +20%: ${formatPlainNumber(result.safetyPowerVa)} VA"

        val plnCeiling = when (result.recommendedPlnPower) {
            "450 VA" -> 450.0
            "900 VA" -> 900.0
            "1300 VA" -> 1300.0
            else -> 2200.0
        }
        val rawPercent = ((result.safetyPowerVa / plnCeiling) * 100.0).toInt()
        val clampedPercent = rawPercent.coerceIn(0, 100)
        binding.pbLoadRatio.progress = clampedPercent
        binding.tvLoadStatus.text = if (result.safetyPowerVa > 2200.0) {
            "Beban Tinggi (> 2200 VA)"
        } else {
            "$clampedPercent% dari ${result.recommendedPlnPower}"
        }
    }

    private fun resetOutputDisplay() {
        binding.tvOutputApplianceCount.text = "0 Peralatan"
        binding.tvResultPowerWatts.text = "0 W"
        binding.tvResultPowerKiloWatts.text = "(0 kW)"
        binding.tvResultEnergyKwh.text = "0 kWh/hari"
        binding.tvResultEnergyWh.text = "0 Wh/hari"
        binding.tvResultPln.text = "-"
        binding.tvResultSafetyVa.text = "Safety +20%: 0 VA"
        binding.tvLoadStatus.text = "Siap Dihitung"
        binding.pbLoadRatio.progress = 0
    }

    private fun restoreFromHistory(history: CalculationHistoryEntity) {
        val restoredItems = calculatorRepository.restoreAppliances(history)
        if (restoredItems.isEmpty()) {
            Toast.makeText(this, "Data peralatan pada riwayat ini kosong.", Toast.LENGTH_SHORT).show()
            return
        }

        clearApplianceRows()
        binding.etCalcTitle.setText(history.title)
        restoredItems.forEach { addApplianceRow(it) }

        val previewResult = calculatorRepository.calculate(restoredItems)
        displayCalculationResult(previewResult)
        binding.scrollCalculator.smoothScrollTo(0, 0)
        Toast.makeText(this, "Riwayat \"${history.title}\" dimuat ulang.", Toast.LENGTH_SHORT).show()
    }

    private fun confirmDeleteHistoryItem(history: CalculationHistoryEntity) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Riwayat")
            .setMessage("Hapus riwayat \"${history.title}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    calculatorRepository.deleteHistory(history)
                    Toast.makeText(this@MainActivity, "Riwayat dihapus.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmClearAllHistory() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Semua Riwayat")
            .setMessage("Seluruh riwayat perhitungan daya listrik akan dihapus permanen. Lanjutkan?")
            .setPositiveButton("Hapus Semua") { _, _ ->
                lifecycleScope.launch {
                    calculatorRepository.clearAllHistory()
                    Toast.makeText(this@MainActivity, "Semua riwayat berhasil dihapus.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun formatPlainNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    private fun formatDecimal(value: Double): String {
        return String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
    }

    private fun openWhatsApp(message: String) {
        try {
            val url = "https://wa.me/$ADMIN_WHATSAPP_NUMBER?text=${Uri.encode(message)}"
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(waIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Membuka WhatsApp...", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val ADMIN_WHATSAPP_NUMBER = "62895609730123"
    }
}
