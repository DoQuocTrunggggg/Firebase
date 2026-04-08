package com.example.btcn_08_04

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var recyclerView: RecyclerView
    private val movieList = mutableListOf<Movie>()
    private lateinit var adapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Kiểm tra đăng nhập
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Lấy FCM Token
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FCM_TOKEN", "Token: ${task.result}")
            }
        }

        // Cách gọi ID an toàn để tránh lỗi Unresolved reference
        val logoutBtnId = resources.getIdentifier("logoutButton", "id", packageName)
        if (logoutBtnId != 0) {
            val btnLogout = findViewById<Button>(logoutBtnId)
            btnLogout?.setOnClickListener {
                auth.signOut()
                Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }

        recyclerView = findViewById(R.id.movieRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = MovieAdapter(movieList) { movie ->
            bookTicket(movie)
        }
        recyclerView.adapter = adapter

        loadMovies()
        addDummyMovies()
        addDummyTheaters()
    }

    private fun loadMovies() {
        db.collection("movies")
            .get()
            .addOnSuccessListener { result ->
                movieList.clear()
                for (document in result) {
                    val movie = document.toObject(Movie::class.java)
                    movieList.add(movie)
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun bookTicket(movie: Movie) {
        val intent = Intent(this, BookingActivity::class.java)
        intent.putExtra("MOVIE_ID", movie.id)
        intent.putExtra("MOVIE_TITLE", movie.title)
        startActivity(intent)
    }

    private fun addDummyMovies() {
        val dummyMovies = listOf(
            Movie("1", "Avengers: Endgame", "Kết thúc của một kỷ nguyên", "", 4.9, 181),
            Movie("2", "The Lion King", "Vua sư tử nhí", "", 4.5, 118),
            Movie("3", "Joker", "Nguồn gốc ác nhân", "", 4.7, 122)
        )
        for (movie in dummyMovies) {
            db.collection("movies").document(movie.id).set(movie)
        }
    }

    private fun addDummyTheaters() {
        val theaters = listOf(Theater("t1", "CGV Vincom", "Quận 1"))
        for (t in theaters) {
            db.collection("theaters").document(t.id).set(t)
        }
    }
}
