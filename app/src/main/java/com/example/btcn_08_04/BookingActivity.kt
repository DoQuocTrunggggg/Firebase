package com.example.btcn_08_04

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class BookingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        val movieId = intent.getStringExtra("MOVIE_ID") ?: ""
        val movieTitle = intent.getStringExtra("MOVIE_TITLE") ?: ""
        
        findViewById<TextView>(R.id.bookingMovieTitle).text = movieTitle

        val theaterSpinner = findViewById<Spinner>(R.id.theaterSpinner)
        val showtimeSpinner = findViewById<Spinner>(R.id.showtimeSpinner)
        val seatEditText = findViewById<EditText>(R.id.seatEditText)
        val confirmBtn = findViewById<Button>(R.id.confirmBookingButton)

        // Mock data for Theaters and Showtimes
        val theaters = listOf("Lotte Cinema Cantavil", "CGV Vincom Center", "Galaxy Nguyễn Du", "BHD Star Thảo Điền")
        val showtimes = listOf("09:00 AM", "12:30 PM", "15:45 PM", "19:00 PM", "21:30 PM")

        theaterSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, theaters)
        showtimeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, showtimes)

        confirmBtn.setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            val seat = seatEditText.text.toString().trim()
            val theaterName = theaterSpinner.selectedItem.toString()
            val showtime = showtimeSpinner.selectedItem.toString()

            if (user == null) {
                Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (seat.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số ghế", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val ticket = Ticket(
                id = UUID.randomUUID().toString(),
                userId = user.uid,
                movieId = movieId,
                movieTitle = movieTitle,
                theaterName = theaterName,
                showtime = showtime,
                seatNumber = seat,
                timestamp = System.currentTimeMillis()
            )

            FirebaseFirestore.getInstance().collection("tickets")
                .document(ticket.id)
                .set(ticket)
                .addOnSuccessListener {
                    // Hẹn giờ thông báo sau khi đặt vé thành công
                    scheduleReminder(movieTitle, theaterName)
                    
                    Toast.makeText(this, "Đặt vé thành công cho phim $movieTitle!", Toast.LENGTH_LONG).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun scheduleReminder(movieTitle: String, theaterName: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, NotificationReceiver::class.java).apply {
            putExtra("MOVIE_TITLE", movieTitle)
            putExtra("THEATER_NAME", theaterName)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Demo: Nhắc sau 10 giây
        val triggerTime = System.currentTimeMillis() + 10000 
        
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
    }
}
