package com.example.gpstracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.widget.TextView
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity(), LocationListener {

    private lateinit var text: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        text = TextView(this)
        text.text = "Menunggu GPS..."
        setContentView(text)

        val locationManager =
            getSystemService(LOCATION_SERVICE) as LocationManager

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1
            )
            return
        }

        locationManager.requestLocationUpdates(
            LocationManager.GPS_PROVIDER,
            5000,
            5f,
            this
        )
    }

    override fun onLocationChanged(location: Location) {

        val lat = location.latitude
        val lon = location.longitude

        text.text =
            "Latitude: $lat\nLongitude: $lon"

        kirimKeServer(lat, lon)
    }

    private fun kirimKeServer(lat: Double, lon: Double) {

        Thread {
            try {
                val url =
                    URL("http://IP_SERVER_ANDA:5000/update")

                val conn =
                    url.openConnection() as HttpURLConnection

                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                val data =
                    """{"latitude":$lat,"longitude":$lon}"""

                conn.outputStream.write(
                    data.toByteArray()
                )

                conn.disconnect()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
}
