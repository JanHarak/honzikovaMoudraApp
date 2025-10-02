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

class MyUpdateListAdapter (
    private val context: Context,
    private var itemModelList: MutableList<Moudro>
):
RecyclerView.Adapter<MyUpdateListAdapter.MyViewHolder>(), Filterable {

    private var filteredDataList: MutableList<Moudro> = itemModelList.toMutableList()
    private val switchStatesList: MutableList<Boolean> = MutableList(itemModelList.size) { false }
    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var moudroTextId: TextView = itemView.findViewById(R.id.modroListId)
        var moudroTextView: TextView = itemView.findViewById(R.id.modroListItem)
        var switchButton: Switch = itemView.findViewById(R.id.switchButton)

    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {

        return MyViewHolder(LayoutInflater.from(context).inflate(R.layout.item_list, parent, false))
    }

    override fun getItemCount(): Int {
        return filteredDataList.size
    }

    override fun onBindViewHolder( holder: MyViewHolder, position: Int) {
        val currentModel = filteredDataList[position]
        holder.moudroTextId.text = currentModel.ID + "."
        holder.moudroTextView.text = currentModel.MOUDRO
        holder.switchButton.isChecked = currentModel.ACTIVE == 1

        holder.switchButton.setOnClickListener {
            if (currentModel.ACTIVE == 1){
                currentModel.ACTIVE = 0
                updateData(currentModel.ACTIVE!!, currentModel.ID.toString(), currentModel.MOUDRO)
            } else {
                currentModel.ACTIVE = 1
                updateData(currentModel.ACTIVE!!, currentModel.ID.toString(), currentModel.MOUDRO)
                }
            }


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


    private fun updateData(newState: Int, id: String, moudroText: String?) {
        val mService: RetrofitService = Common.retrofitService
        val myData = Moudro(newState, null, null, null, moudroText,null)

        val gson = GsonBuilder().setLenient().create()
        var jsonObject = gson.toJsonTree(myData).asJsonObject
        jsonObject = convertKeysToLowerCase(jsonObject)
        println("Id " + id + "Request body " + jsonObject)

        val call: Call<Moudro> = mService.updateData(id,Common.API_KEY, jsonObject)

        call.enqueue(object : Callback<Moudro> {
            override fun onResponse(call: Call<Moudro>, response: Response<Moudro>) {
                if (response.isSuccessful) {

                } else {
                    // Zpracování chyby
                    println("Chyba: ${response.code()}")
                }
            }
            override fun onFailure(call: Call<Moudro>, t: Throwable) {
                // Zpracování chyby v případě, že se nezdaří odeslat request
                println("Chyba při odesílání requestu: ${t.message}")
            }
        })

    }
    fun convertKeysToLowerCase(jsonObject: JsonObject): JsonObject {
        val resultObject = JsonObject()
        for ((key, value) in jsonObject.entrySet()) {
            val lowerCaseKey = key.toLowerCase()
            resultObject.add(lowerCaseKey, value)
        }
        return resultObject
    }

}