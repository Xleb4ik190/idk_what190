package com.example.zoomagazin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ClientAdapter(
    private val items: MutableList<Client>,
    private val listener: OnItemClick
) : RecyclerView.Adapter<ClientAdapter.ClientViewHolder>() {

    interface OnItemClick {
        fun onClick(c: Client)
        fun onLongClick(c: Client)
    }

    class ClientViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPhone: TextView = view.findViewById(R.id.tvPhone)
        val tvAddress: TextView = view.findViewById(R.id.tvAddress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_client, parent, false)
        return ClientViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClientViewHolder, position: Int) {
        val c = items[position]
        val fullName = "${c.lastName} ${c.firstName}" +
                (if (!c.patronymic.isNullOrEmpty()) " ${c.patronymic}" else "")
        holder.tvName.text = fullName
        holder.tvPhone.text = c.phoneNumber
        holder.tvAddress.text = c.address ?: ""
        holder.tvAddress.visibility = if (c.address.isNullOrEmpty()) View.GONE else View.VISIBLE

        holder.itemView.setOnClickListener { listener.onClick(c) }
        holder.itemView.setOnLongClickListener {
            listener.onLongClick(c)
            true
        }
    }

    override fun getItemCount() = items.size
}