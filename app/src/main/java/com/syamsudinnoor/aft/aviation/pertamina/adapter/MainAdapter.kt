package com.syamsudinnoor.aft.aviation.pertamina.adapter

import android.content.res.ColorStateList
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.syamsudinnoor.aft.aviation.pertamina.R
import com.syamsudinnoor.aft.aviation.pertamina.databinding.MainHolderBinding
import com.syamsudinnoor.aft.aviation.pertamina.utility.UtilityMenus

class MainAdapter(private var menuList: ArrayList<ItemMenu>) : RecyclerView.Adapter<MainAdapter.MenuViewHolder>() {
    private var onItemClickCallback: setOnItemClickCallback? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder =
        MenuViewHolder(MainHolderBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = menuList[position]
        holder.bind(item, usesFullRow(position), isFeatured(position))
        holder.itemView.setOnClickListener { onItemClickCallback?.setOnItemClick(item) }
    }

    override fun getItemCount() = menuList.size

    fun usesFullRow(position: Int): Boolean =
        menuList[position].code in UtilityMenus.operational || menuList[position].code.startsWith("HISTORY_")

    fun isFeatured(position: Int): Boolean = menuList[position].code == UtilityMenus.RECEIVING_BRIDGER

    fun setFilteredList(filteredList: ArrayList<ItemMenu>) {
        menuList = filteredList
        notifyDataSetChanged()
    }

    fun adapterPassItemCallback(setCallback: setOnItemClickCallback) {
        onItemClickCallback = setCallback
    }

    class MenuViewHolder(val binding: MainHolderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ItemMenu, wide: Boolean, featured: Boolean) = with(binding) {
            val context = root.context
            fun color(id: Int) = ContextCompat.getColor(context, id)
            val foreground = color(if (featured) R.color.white else R.color.pmath_text)
            root.setCardBackgroundColor(color(if (featured) R.color.colorPrimary else R.color.pmath_surface))
            root.strokeColor = color(if (wide) R.color.colorPrimary else R.color.pmath_outline)
            holderImg.setImageResource(item.icon)
            holderImg.imageTintList = ColorStateList.valueOf(color(if (featured) R.color.white else R.color.colorPrimary))
            holderText.text = item.name
            holderText.setTextColor(foreground)
            holderText.gravity = if (wide) Gravity.START else Gravity.CENTER
            holderSubtitle.text = when (item.code) {
                UtilityMenus.RECEIVING_BRIDGER -> "Quality & Volume Control"
                UtilityMenus.CHECK_STOCK -> "Tangki dan refueller"
                UtilityMenus.TOPPING_UP -> "Pengisian refueller"
                UtilityMenus.AIRCRAFT_FUEL_REMAIN -> "Estimasi kebutuhan bahan bakar"
                else -> ""
            }
            holderSubtitle.setTextColor(color(if (featured) R.color.white else R.color.pmath_text_secondary))
            holderSubtitle.visibility = if (wide && holderSubtitle.text.isNotEmpty()) View.VISIBLE else View.GONE
            holderChevron.visibility = if (wide) View.VISIBLE else View.GONE
            holderChevron.imageTintList = ColorStateList.valueOf(color(if (featured) R.color.white else R.color.colorPrimary))
            menuContent.orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            menuContent.gravity = if (wide) Gravity.CENTER_VERTICAL else Gravity.CENTER
            menuContent.minimumHeight = ((if (wide) 88 else 132) * context.resources.displayMetrics.density).toInt()
            val textContainer = holderText.parent as LinearLayout
            textContainer.layoutParams = LinearLayout.LayoutParams(
                if (wide) 0 else ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                if (wide) 1f else 0f
            ).apply {
                marginStart = if (wide) (16 * context.resources.displayMetrics.density).toInt() else 0
                topMargin = if (wide) 0 else (12 * context.resources.displayMetrics.density).toInt()
            }
        }
    }

}

fun interface setOnItemClickCallback {
    fun setOnItemClick(itemMenu: ItemMenu)
}
