package com.example.investarisq

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.investarisq.Barang
import com.example.investarisq.BarangAdapter
import com.google.firebase.database.*
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var adapter: BarangAdapter
    private val barangList = mutableListOf<Barang>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // ✅ Inisialisasi view
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val btnAdd = findViewById<Button>(R.id.btnAdd)

        // ✅ Inisialisasi Firebase
        database = FirebaseDatabase.getInstance().getReference("barang")

        // ✅ Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = BarangAdapter(barangList, ::openEditDialog, ::deleteBarang)
        recyclerView.adapter = adapter

        // ✅ Setup tombol Tambah
        btnAdd.setOnClickListener { openAddDialog() }

        // ✅ Ambil data dari Firebase
        fetchData()
    }

    private fun fetchData() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                barangList.clear()
                for (data in snapshot.children) {
                    val barang = data.getValue(Barang::class.java)
                    barang?.id = data.key ?: ""
                    barang?.let {
                        val it = null
                        it?.let { it1 -> barangList.add(it1) }
                    }
                }
                adapter.updateList(barangList)
            }

            fun <DatabaseError> onCancelled(error: DatabaseError) {
                // Handle error jika diperlukan
            }
        })
    }

    private fun openAddDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_form, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
            .setTitle("Tambah Barang")
            .setPositiveButton("Simpan") { _, _ ->
                saveBarang(dialogView, null)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun openEditDialog(barang: Barang) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_form, null)
        dialogView.edtNama.setText(barang.nama)
        dialogView.edtMerk.setText(barang.merk)
        dialogView.edtHarga.setText(barang.harga)
        dialogView.edtJumlah.setText(barang.jumlah)

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
            .setTitle("Edit Barang")
            .setPositiveButton("Update") { _, _ ->
                saveBarang(dialogView, barang)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun saveBarang(view: View, barang: Barang?) {
        val nama = view.edtNama.text.toString().trim()
        val merk = view.edtMerk.text.toString().trim()
        val harga = view.edtHarga.text.toString().trim()
        val jumlah = view.edtJumlah.text.toString().trim()

        if (TextUtils.isEmpty(nama) || TextUtils.isEmpty(merk) ||
            TextUtils.isEmpty(harga) || TextUtils.isEmpty(jumlah)) {
            // Tampilkan pesan error (opsional)
            return
        }

        if (barang == null) {
            // Tambah baru
            val id = database.push().key
            val newBarang = Barang(id!!, nama, merk, harga, jumlah)
            database.child(id).setValue(newBarang)
        } else {
            // Update
            val updatedBarang = Barang(barang.id, nama, merk, harga, jumlah)
            database.child(barang.id).setValue(updatedBarang)
        }
    }

    private fun deleteBarang(barang: Barang) {
        database.child(barang.id).removeValue()
    }
}