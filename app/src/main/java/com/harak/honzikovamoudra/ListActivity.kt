package com.harak.honzikovamoudra

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

import android.util.Log
import android.view.Menu
import android.view.MenuItem

import android.widget.SearchView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBar
import androidx.appcompat.view.menu.MenuBuilder

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.harak.honzikovamoudra.Adapter.ListAdapter
import com.harak.honzikovamoudra.Adapter.MyUpdateListAdapter
import com.harak.honzikovamoudra.Common.Common
import com.harak.honzikovamoudra.Model.Moudro
import com.harak.honzikovamoudra.Service.RetrofitService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ListActivity : AppCompatActivity() {

    lateinit var mService: RetrofitService
    lateinit var listAdapter: ListAdapter
    lateinit var recyclerView: RecyclerView
    lateinit var toolbarTitle: TextView

    lateinit var moudroList: MutableList<Moudro>

    private var isConnected: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)
        setSupportActionBar(findViewById(R.id.toolbar))
        toolbarTitle = findViewById(R.id.toolbar_title)

        val actionBar: ActionBar? = supportActionBar
        actionBar?.setDisplayHomeAsUpEnabled(true)

        mService = Common.retrofitService
        listAdapter = ListAdapter(baseContext, mutableListOf())
        recyclerView = findViewById(R.id.recyclerViewList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)
        getAllListData()

        }


    private fun isNetworkConnected(): Boolean {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)

        return networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }

    private fun getAllListData() {
        isConnected = isNetworkConnected()
        if (isConnected) {

            mService.getListActiveData(Common.API_KEY).enqueue(object : Callback<MutableList<Moudro>> {
                override fun onResponse(
                    call: Call<MutableList<Moudro>>,
                    response: Response<MutableList<Moudro>>
                ) {
                    val listDataIn = response.body()!!
                    listAdapter = ListAdapter(baseContext, listDataIn)
                    listAdapter.notifyDataSetChanged()
                    recyclerView.adapter = listAdapter
                  //  listProgressBar.visibility = View.GONE
                    println("DATA " + listDataIn)

                }


                override fun onFailure(call: Call<MutableList<Moudro>>, t: Throwable) {
                    Log.e(ContentValues.TAG, "onResponse: " + t.message)
                }
            })
        } else {
            Toast.makeText(this, "Internetové připojení není k dispozici", Toast.LENGTH_SHORT)
                .show()
            //listProgressBar.visibility = View.GONE
        }
    }


    @SuppressLint("RestrictedApi")
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)

        if (menu is MenuBuilder) {
            menu.setOptionalIconsVisible(true)
        }
        val searchView: SearchView? = menu?.findItem(R.id.search)!!.actionView as SearchView?
        searchView?.queryHint = resources.getString(R.string.search_hint
        )


        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                listAdapter.filter.filter(query)
                searchView.clearFocus()
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                listAdapter.filter.filter(newText)
                return false
            }
        })
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {



            else -> super.onOptionsItemSelected(item)
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onBackPressed() {
        super.onBackPressed()
        super.onBackPressedDispatcher.onBackPressed()

    }


}