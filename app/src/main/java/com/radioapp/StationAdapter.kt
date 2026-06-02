package com.radioapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.radioapp.databinding.ItemStationBinding

class StationAdapter(
    private val onClick: (RadioStation) -> Unit
) : ListAdapter<RadioStation, StationAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val b: ItemStationBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(station: RadioStation) {
            b.tvStationName.text = station.name
            b.tvFrequency.text   = station.frequency
            b.tvGenre.text       = station.genre
            b.root.setOnClickListener { onClick(station) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemStationBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<RadioStation>() {
            override fun areItemsTheSame(a: RadioStation, b: RadioStation) = a.tuneInQuery == b.tuneInQuery
            override fun areContentsTheSame(a: RadioStation, b: RadioStation) = a == b
        }
    }
}