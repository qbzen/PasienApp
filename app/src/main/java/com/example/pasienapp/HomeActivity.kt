package com.example.pasienapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pasienapp.adapter.PasienAdapter
import com.example.pasienapp.network.RetrofitClient
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvUser: TextView
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        recyclerView = findViewById(R.id.recyclerView)
        tvUser = findViewById(R.id.tvUser)
        btnLogout = findViewById(R.id.btnLogout)

        recyclerView.layoutManager = LinearLayoutManager(this)

        val name = intent.getStringExtra("name")
        tvUser.text = "Selamat datang, $name"

        getPasien()

        btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun getPasien() {

        lifecycleScope.launch {

            try {

                val prefs = getSharedPreferences("auth", MODE_PRIVATE)
                val token = prefs.getString("token", "")

                val response = RetrofitClient.apiService
                    .getPasien("Bearer $token")

                if (response.isSuccessful) {

                    val dataPasien = response.body()?.data ?: emptyList()

                    recyclerView.adapter = PasienAdapter(dataPasien)

                } else {
                    Toast.makeText(
                        this@HomeActivity,
                        "Gagal mengambil data",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@HomeActivity,
                    e.message.toString(),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun logout() {

        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        prefs.edit().remove("token").apply()

        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}