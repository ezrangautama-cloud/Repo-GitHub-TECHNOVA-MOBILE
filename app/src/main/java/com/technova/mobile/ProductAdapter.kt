package com.technova.mobile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.technova.mobile.databinding.ItemProductCardBinding

class ProductAdapter(
    private val products: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        with(holder.binding) {
            ivProductThumb.setImageResource(product.imageRes)
            tvCategoryBadge.text = product.categoryBadge
            tvProductTitle.text = product.title
            tvProductDesc.text = product.description
            tvProductPrice.text = product.price

            btnViewDetails.setOnClickListener { onItemClick(product) }
            root.setOnClickListener { onItemClick(product) }
        }
    }

    override fun getItemCount(): Int = products.size
}
