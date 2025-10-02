package com.harak.honzikovamoudra.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.Switch
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.harak.honzikovamoudra.Common.Common
import com.harak.honzikovamoudra.Model.Moudro
import com.harak.honzikovamoudra.R
import com.harak.honzikovamoudra.Service.RetrofitService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class ListAdapter (
    private val context: Context,
    private var itemModelList: MutableList<Moudro>
):
RecyclerView.Adapter<ListAdapter.MyViewHolder>(), Filterable {

    private var filteredDataList: MutableList<Moudro> = itemModelList.toMutableList()
    private val switchStatesList: MutableList<Boolean> = MutableList(itemModelList.size) { false }
    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var moudroTextId: TextView = itemView.findViewById(R.id.modroListId)
        var moudroTextView: TextView = itemView.findViewById(R.id.modroListItem)

    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {

        return MyViewHolder(LayoutInflater.from(context).inflate(R.layout.single_item_list, parent, false))
    }

    override fun getItemCount(): Int {
        return filteredDataList.size
    }

    override fun onBindViewHolder( holder: MyViewHolder, position: Int) {
        val currentModel = filteredDataList[position]
        holder.moudroTextId.text = currentModel.ID + "."
        holder.moudroTextView.text = currentModel.MOUDRO

    }


    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults? {
                val filteredList: ArrayList<Moudro> = ArrayList()
                val query = constraint.toString().lowercase(Locale.getDefault()).trim()

                if (constraint == null || constraint.isEmpty()) {
                    filteredList.addAll(itemModelList)

                } else {
                    for (data in itemModelList) {
                        if (data.MOUDRO?.lowercase(Locale.getDefault())!!.contains(query)) {
                            filteredList.add(data)
                        }
                    }
                }
                val filterResults = FilterResults()
                filterResults.values = filteredList
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults) {
                filteredDataList.clear()
                filteredDataList = results.values as MutableList<Moudro>
                notifyDataSetChanged()
            }
        }
    }

}