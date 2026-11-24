package com.technova.mobile

import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.technova.mobile.data.repository.AuthRepository
import com.technova.mobile.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var authRepository: AuthRepository
    private var selectedTopicIndex = 0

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

            if (email.isEmpty()) {
                binding.etConsultEmail.error = "Email wajib diisi"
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

    // ================= ENGINEERING CALCULATOR LOGIC =================
    private fun setupEngineeringCalculator() {
        binding.btnCalculate.setOnClickListener {
            performCalculation()
        }

        binding.btnResetCalc.setOnClickListener {
            binding.etVoltage.setText("220")
            binding.etCurrent.setText("2.5")
            performCalculation()
        }

        binding.presetUsb.setOnClickListener {
            binding.etVoltage.setText("5")
            binding.etCurrent.setText("0.5")
            performCalculation()
        }

        binding.preset12V.setOnClickListener {
            binding.etVoltage.setText("12")
            binding.etCurrent.setText("2.0")
            performCalculation()
        }

        binding.presetMains.setOnClickListener {
            binding.etVoltage.setText("220")
            binding.etCurrent.setText("2.5")
            performCalculation()
        }

        // Initial default calculation
        performCalculation()
    }

    private fun performCalculation() {
        val vStr = binding.etVoltage.text.toString().trim()
        val iStr = binding.etCurrent.text.toString().trim()

        val voltage = vStr.toDoubleOrNull() ?: 0.0
        val current = iStr.toDoubleOrNull() ?: 0.0

        val powerWatts = voltage * current
        val powerKiloWatts = powerWatts / 1000.0
        val resistance = if (current > 0.0) voltage / current else 0.0
        val energyKwh = powerKiloWatts * 1.0

        // Display results
        binding.tvResultPowerWatts.text = if (powerWatts % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f W", powerWatts)
        } else {
            String.format(Locale.US, "%.1f W", powerWatts)
        }

        binding.tvResultPowerKiloWatts.text = String.format(Locale.US, "(%.2f kW)", powerKiloWatts)
        binding.tvResultResistance.text = String.format(Locale.US, "%.1f Ω", resistance)
        binding.tvResultEnergy.text = String.format(Locale.US, "%.2f kWh", energyKwh)

        // Thermal Load Level
        when {
            powerWatts < 50.0 -> {
                binding.tvThermalStatus.text = "Nominal Low"
                binding.pbThermalLoad.progress = 20
            }
            powerWatts <= 1000.0 -> {
                binding.tvThermalStatus.text = "Nominal Active"
                binding.pbThermalLoad.progress = 50
            }
            else -> {
                binding.tvThermalStatus.text = "High Thermal Load"
                binding.pbThermalLoad.progress = 85
            }
        }
    }

    private fun openWhatsApp(message: String) {
        try {
            val url = "https://wa.me/?text=${Uri.encode(message)}"
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(waIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Membuka WhatsApp...", Toast.LENGTH_SHORT).show()
        }
    }
}
