package com.harak.honzikovamoudra

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.harak.honzikovamoudra.Common.Common
import com.harak.honzikovamoudra.Model.Moudro
import com.harak.honzikovamoudra.Service.RetrofitService
import com.squareup.picasso.Picasso
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.util.Objects


class MainActivity : AppCompatActivity() {

    lateinit var mService: RetrofitService
    private lateinit var moudroId:TextView
    private lateinit var moudro:TextView
    private lateinit var author:TextView
    private lateinit var fbIcon: ImageView
    private lateinit var adminlistIcon: ImageView
    private lateinit var listIcon: ImageView
    private lateinit var shareIcon: ImageView
    private lateinit var moudroImg: ImageView
    lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var progressBar:ProgressBar

    private lateinit var fabAddButton: FloatingActionButton

    private lateinit var rotationAnimator: ObjectAnimator

    private var isConnected: Boolean = false

    lateinit var file: File
    lateinit var fileUri: Uri

    private val CHANNEL_ID = "your_channel_id"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        //setSupportActionBar(findViewById(R.id.toolbar))
        mService = Common.retrofitService
        moudro = findViewById(R.id.moudroTextview)
        moudroId = findViewById(R.id.moudroIdLabel)
        author = findViewById(R.id.authorTextView)
        fbIcon = findViewById(R.id.fbIconImageView)
        listIcon = findViewById(R.id.listIcon)
        adminlistIcon = findViewById(R.id.adminListIcon)
        shareIcon = findViewById(R.id.shareIcon)
        progressBar = findViewById(R.id.progressBar)
        progressBar.visibility = View.VISIBLE
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        fabAddButton = findViewById(R.id.addFabButton)
        moudroImg= findViewById(R.id.moudroImg)

        rotationAnimator = ObjectAnimator.ofFloat(moudroImg,"rotationY", 0f, 360f)


        if (!areNotificationsEnabled()) {
            showPermisionDialog()
        }

        val sharedPreferences = getSharedPreferences("MyPreferences", MODE_PRIVATE)
        val message  = sharedPreferences.getString("dailyMoudro", null).toString()
        val messageId  = sharedPreferences.getString("dailyId", null).toString()
        if (message == "null"){getData() }
        else {moudro.text = message
            moudroId.text = getString(R.string.MoudroIdLabel)+messageId

            progressBar.visibility = View.GONE}

        swipeRefreshLayout.setOnRefreshListener {
            getData()
            swipeRefreshLayout.isRefreshing = false
        }

        fabAddButton.setOnClickListener{
            showAddDialog()
        }

        listIcon.setOnClickListener {
            val intent = Intent(this, ListActivity::class.java)
            startActivity(intent)
        }

        adminlistIcon.setOnClickListener {
        showLoginDialog()
        }

        shareIcon.setOnClickListener {
            val screenBitmap = captureScreen(window.decorView.rootView)
            shareBitmap(screenBitmap)
        }

        fbIcon.setOnClickListener {
            openWebsite(Common.FACEBOOK_GROUP)
        }

        author.setOnClickListener {
            openWebsite(Common.LINKED_IN_ACCOUNT)
        }

    }
    private fun areNotificationsEnabled(): Boolean {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Pro Android Oreo a novější verze potřebujeme vytvořit notifikační kanál
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Channel Name",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }
        // Zkontrolujeme, zda jsou notifikace povoleny
        return NotificationManagerCompat.from(this).areNotificationsEnabled()
    }

    private fun showPermisionDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Povolit notifikace")
            .setIcon(R.drawable.baseline_notifications_24)
            .setMessage("Tato aplikace potřebuje povolení notifikací pro správné fungování. Povolit notifikace?")
            .setPositiveButton("Ano") { dialog, which ->
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                startActivity(intent)
            }
            .setNegativeButton("Ne") { dialog, which ->
                dialog.cancel()
            }
            .show()
    }




    private fun isNetworkConnected(): Boolean {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)

        return networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }

    private fun getData() {
        isConnected = isNetworkConnected()
        if (isConnected) {

            mService.getRandomData(Common.API_KEY).enqueue(object : Callback<Moudro> {
                override fun onResponse(
                    call: Call<Moudro>,
                    response: Response<Moudro>
                ) {

                    if (response.isSuccessful) {
                        val detail: Moudro? = response.body()
                        if (detail != null) {
                            moudroId.setTypeface(Typeface.SERIF, Typeface.BOLD)
                            moudroId.text = getString(R.string.MoudroIdLabel)+detail.ID

                            moudro.text = detail.MOUDRO
                            println("hodnota response je " + detail)
                            println("Hodnota obrazku je " + detail.IMAGE)
                            println("hodnota url img je " + Common.IMAGE_SRC+detail.IMAGE)

                            if(detail.IMAGE !=null){
                                stopFlipAnimation()
                                Picasso.get().load(Common.IMAGE_SRC+detail.IMAGE).into(moudroImg)
                            }else{
                                moudroImg.setImageResource(R.drawable.app_icon)
                                startFlipAnimation()
                            }

                            progressBar.visibility = View.GONE
                        }
                    } else {
                        // Handle unsuccessful response
                    }
                }
                override fun onFailure(call: Call<Moudro>, t: Throwable) {
                    Log.e(ContentValues.TAG, "onResponse: " + t.message)
                }


            })
        } else {
            Toast.makeText(this, "Internetové připojení není k dispozici", Toast.LENGTH_SHORT)
                .show()
            progressBar.visibility = View.GONE

        }
    }

    private fun captureScreen(view: View): Bitmap {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.draw(canvas)
        return bitmap
    }

    private fun shareBitmap(bitmap: Bitmap) {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "image/PNG"
        val bitmapUri = getBitmapUri(bitmap,this)
        shareIntent.putExtra(Intent.EXTRA_STREAM, bitmapUri)
        shareIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(Intent.createChooser(shareIntent, "Sdílet pomocí: "))
    }

    private fun getBitmapUri(bitmap: Bitmap,context: Context): Uri? {

        val imageFolder = File(externalCacheDir, "qrImage.png")

        try {
            imageFolder.mkdir()
            file = File(imageFolder, "Honzikova moudra.png")
            val fileOutputStream = FileOutputStream(file)
            bitmap?.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream)
            fileOutputStream.flush()
            fileOutputStream.close()
            fileUri = FileProvider.getUriForFile(
                Objects.requireNonNull(this),
                "com.harak.honzikovamoudra"+".fileprovider",
                file
            )
            return fileUri
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun openWebsite(url: String?) {
    if (url != null || url != "null") {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    } else {
        Toast.makeText(this, "Produkt není k dispozici", Toast.LENGTH_SHORT).show()
    }
}

    private fun showLoginDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_login, null)

        val usernameEditText: EditText = dialogView.findViewById(R.id.editTextUsername)
        val passwordEditText: EditText = dialogView.findViewById(R.id.editTextPassword)
        val switchRemember : SwitchCompat = dialogView.findViewById(R.id.switchRemember)


        val sharedLoginPreferences = getSharedPreferences("MyLogin", Context.MODE_PRIVATE)
        val login  = sharedLoginPreferences.getString("login", null).toString()
        val pass  = sharedLoginPreferences.getString("pass", null).toString()
        val switch  = sharedLoginPreferences.getString("switch", false.toString()).toString()
        switchRemember.isChecked = switch.toBoolean()
        println("sharedLoginPreferences " +login +" "+pass +" "+switch)
        if (login != "null" &&  pass != "null"){
            usernameEditText.setText(login)
            passwordEditText.setText(pass)
        }


        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        builder.setTitle("Přihlášení")
        builder.setPositiveButton("Přihlásit") { dialog, which ->
            val username = usernameEditText.text.toString()
            val password = passwordEditText.text.toString()



            switchRemember.setOnCheckedChangeListener{_, isChecked ->
                switchRemember.isChecked = switchRemember.isChecked
            }
            // Validate username and password (you can replace this with your own validation logic)
            if (isValidCredentials(username, password)) {
                if (switchRemember.isChecked){
                    val editor = sharedLoginPreferences.edit()
                    editor.putString("login", username)
                    editor.putString("pass", password)
                    editor.putString("switch", true.toString())
                    editor.apply()
                } else{
                    val editor = sharedLoginPreferences.edit()
                    editor.putString("login", null)
                    editor.putString("pass", null)
                    editor.putString("switch", false.toString())
                    editor.apply()
                }
                showToast("Příhlášení úspěšné")
                dialog.dismiss()
                // Successful login
                val intent = Intent(this, UpdateListActivity::class.java)
                startActivity(intent)


            } else {
                // Failed login
                showToast("Neplatné příhlašovací údaje")
            }
        }
        builder.setNegativeButton("Zrušit") { dialog, which ->
            // User canceled the login
            dialog.cancel()
        }
            .setCancelable(false)
        val dialog = builder.create()
        dialog.show()
    }

    private fun isValidCredentials(username: String, password: String): Boolean {
        // Replace this with your own authentication logic
        return username == Common.ADMIN_LOGIN && password == Common.ADMIN_PASSWORD

    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }


    private fun showAddDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.add_layout, null)

        val newMoudroEditText: EditText = dialogView.findViewById(R.id.editTextNewMoudro)

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        builder.setTitle("Přidat moudro")
        builder.setPositiveButton("Přidat") { dialog, which ->
            val newMoudro = newMoudroEditText.text.toString()



            if (!newMoudro.isNullOrEmpty()) {
                // Successful login

                postData(newMoudro)
                dialog.dismiss()
            } else {
                // Failed login
                showToast("Vyplň moudro")

            }
        }
        builder.setNegativeButton("Zrušit") { dialog, which ->
            dialog.cancel()

        }
            .setCancelable(false)
        val dialog = builder.create()
        dialog.show()
    }


    private fun postData(newMoudro:String) {
        val myData = Moudro(null, null,null,null,newMoudro,null)

        val gson = GsonBuilder().setLenient().create()
        var jsonObject = gson.toJsonTree(myData).asJsonObject
        jsonObject = convertKeysToLowerCase(jsonObject)
        println("Request body " + jsonObject)

        val call: Call<Moudro> = mService.postData(Common.API_KEY,jsonObject)

        call.enqueue(object : Callback<Moudro> {
            override fun onResponse(call: Call<Moudro>, response: Response<Moudro>) {
                if (response.isSuccessful) {
                    showToast( "Přidáno moudro " + newMoudro)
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

    private fun startFlipAnimation(){
        rotationAnimator.duration = 3000
        rotationAnimator.repeatCount = ValueAnimator.INFINITE // Opakování animace nekonečněkrát
        rotationAnimator.interpolator = LinearInterpolator()
        rotationAnimator.start()
        }
    private fun stopFlipAnimation() {
        if (rotationAnimator.isRunning) { // Zastavit animaci jen, pokud běží
            rotationAnimator.end()
        }

    }

    }



