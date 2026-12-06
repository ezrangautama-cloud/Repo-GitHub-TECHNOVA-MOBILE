package com.technova.mobile

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.technova.mobile.databinding.ActivityProductDetailBinding
import java.io.Serializable

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private var product: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        product = getProductExtra() ?: ProductData.sampleProducts.first()

        bindProductData()
        setupListeners()
    }

    private fun getProductExtra(): Product? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_PRODUCT, Product::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_PRODUCT) as? Product
        }
    }

    private fun bindProductData() {
        product?.let { p ->
            binding.tvDetailTitle.text = p.title
            binding.tvDetailDesc.text = p.description
            binding.tvDetailPrice.text = p.price
            binding.tvDetailedCategory.text = p.detailedCategory
            binding.tvSyllabusTag.text = p.syllabusTag
            binding.tvEditionBadge.text = p.edition

            binding.tvFeature1Title.text = p.feature1Title
            binding.tvFeature1Desc.text = p.feature1Desc

            binding.tvFeature2Title.text = p.feature2Title
            binding.tvFeature2Desc.text = p.feature2Desc

            binding.tvFeature3Title.text = p.feature3Title
            binding.tvFeature3Desc.text = p.feature3Desc
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnBackCatalog.setOnClickListener {
            finish()
        }

        binding.ivDetailProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        binding.btnBuyProduct.setOnClickListener {
            val productName = product?.title ?: "Produk Technova"
            val message = "Halo Technova, saya ingin membeli modul: $productName."
            try {
                val url = "https://wa.me/$ADMIN_WHATSAPP_NUMBER?text=${Uri.encode(message)}"
                val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(waIntent)
            } catch (e: Exception) {
                Toast.makeText(this, "Membuka WhatsApp untuk: $productName", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val EXTRA_PRODUCT = "EXTRA_PRODUCT"
        private const val ADMIN_WHATSAPP_NUMBER = "62895609730123"
    }
}
