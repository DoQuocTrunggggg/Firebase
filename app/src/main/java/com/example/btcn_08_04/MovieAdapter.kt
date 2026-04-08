package com.example.btcn_08_04

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MovieAdapter(
    private val movies: List<Movie>,
    private val onBookClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.movieTitle)
        val duration: TextView = view.findViewById(R.id.movieDuration)
        val poster: ImageView = view.findViewById(R.id.moviePoster)
        val bookBtn: Button = view.findViewById(R.id.bookButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.title.text = movie.title
        holder.duration.text = "${movie.duration} mins"
        // In a real app, use Glide or Picasso to load image from posterUrl
        // holder.poster.load(movie.posterUrl) 
        
        holder.bookBtn.setOnClickListener { onBookClick(movie) }
    }

    override fun getItemCount() = movies.size
}
