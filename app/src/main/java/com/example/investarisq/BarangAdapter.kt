package com.example.investarisq

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BarangAdapter(
    private val barangList: MutableList<Barang>,
    private val onEdit: (Barang) -> Unit,
    private val onDelete: (Barang) -> Unit
) : RecyclerView.Adapter<BarangAdapter.BarangViewHolder>() {

    inner class BarangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        val tvMerk: TextView = itemView.findViewById(R.id.tvMerk)
        val tvHarga: TextView = itemView.findViewById(R.id.tvHarga)
        val tvJumlah: TextView = itemView.findViewById(R.id.tvJumlah)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_barang, parent, false)
        return BarangViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        val barang = barangList[position]
        holder.tvNama.text = "Nama: ${barang.nama}"
        holder.tvMerk.text = "Merk: ${barang.merk}"
        holder.tvHarga.text = "Harga: Rp${barang.harga}"
        holder.tvJumlah.text = "Jumlah: ${barang.jumlah}"

        holder.btnEdit.setOnClickListener { onEdit(barang) }
        holder.btnDelete.setOnClickListener { onDelete(barang) }
    }

    override fun getItemCount() = barangList.size

    fun updateList(newList: List<Barang>) {
        barangList.clear()
        barangList.addAll(newList)
        notifyDataSetChanged()
    }
}