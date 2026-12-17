package com.ibrahimdalxa.volumetoggle

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial

class MainActivity : AppCompatActivity() {

    private lateinit var soundSwitch: SwitchMaterial
    private lateinit var statusText: TextView
    private lateinit var permissionButton: Button
    private var updatingSwitch = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        soundSwitch = findViewById(R.id.soundSwitch)
        statusText = findViewById(R.id.statusText)
        permissionButton = findViewById(R.id.permissionButton)

        permissionButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }

        soundSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (updatingSwitch) return@setOnCheckedChangeListener
            // Switch ON = sound on, switch OFF = silent.
            val changed = RingerControl.setSilent(this, silent = !isChecked)
            if (!changed) {
                Toast.makeText(
                    this,
                    R.string.permission_needed_toast,
                    Toast.LENGTH_LONG
                ).show()
            } else {
                VolumeToggleWidgetProvider.updateAllWidgets(this)
            }
            refresh()
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val silent = RingerControl.isSilent(this)
        updatingSwitch = true
        soundSwitch.isChecked = !silent
        updatingSwitch = false

        statusText.setText(if (silent) R.string.status_silent else R.string.status_sound_on)
        permissionButton.visibility =
            if (RingerControl.hasPolicyAccess(this)) View.GONE else View.VISIBLE
    }
}
