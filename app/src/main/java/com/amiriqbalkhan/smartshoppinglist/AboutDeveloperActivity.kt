package com.amiriqbalkhan.smartshoppinglist

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class AboutDeveloperActivity : ComponentActivity() {

    companion object {
        private const val DEVELOPER_EMAIL =
            "iqbal.nabizada@uber.com"
    }

    private lateinit var aboutRoot: View
    private lateinit var heroCard: View

    private lateinit var btnBack: TextView
    private lateinit var btnEmailDeveloper: Button
    private lateinit var btnCopyEmail: Button
    private lateinit var btnBackToApp: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(
            window,
            false
        )

        setContentView(
            R.layout.activity_about_developer
        )

        connectViews()

        applySystemInsets()

        setupActions()

        animateEntrance()
    }

    private fun connectViews() {

        aboutRoot =
            findViewById(R.id.aboutRoot)

        heroCard =
            findViewById(R.id.developerHeroCard)

        btnBack =
            findViewById(R.id.btnAboutBack)

        btnEmailDeveloper =
            findViewById(R.id.btnEmailDeveloper)

        btnCopyEmail =
            findViewById(R.id.btnCopyEmail)

        btnBackToApp =
            findViewById(R.id.btnBackToApp)
    }

    private fun applySystemInsets() {

        val initialLeft =
            aboutRoot.paddingLeft

        val initialTop =
            aboutRoot.paddingTop

        val initialRight =
            aboutRoot.paddingRight

        val initialBottom =
            aboutRoot.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(
            aboutRoot
        ) { view, insets ->

            val systemInsets =
                insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() or
                            WindowInsetsCompat.Type.displayCutout()
                )

            view.setPadding(
                initialLeft + systemInsets.left,
                initialTop + systemInsets.top,
                initialRight + systemInsets.right,
                initialBottom + systemInsets.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(
            aboutRoot
        )
    }

    private fun setupActions() {

        btnBack.setOnClickListener {

            pulse(it)

            finish()
        }

        btnBackToApp.setOnClickListener {

            pulse(it)

            finish()
        }

        btnEmailDeveloper.setOnClickListener {

            pulse(it)

            openEmailClient()
        }

        btnCopyEmail.setOnClickListener {

            pulse(it)

            copyEmailAddress()
        }
    }

    private fun openEmailClient() {

        val intent = Intent(
            Intent.ACTION_SENDTO,
            Uri.parse(
                "mailto:$DEVELOPER_EMAIL"
            )
        ).apply {

            putExtra(
                Intent.EXTRA_SUBJECT,
                "Smart Shopping List"
            )
        }

        if (
            intent.resolveActivity(
                packageManager
            ) != null
        ) {

            startActivity(intent)

        } else {

            Toast.makeText(
                this,
                "No email application is available",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun copyEmailAddress() {

        val clipboard =
            getSystemService(
                Context.CLIPBOARD_SERVICE
            ) as ClipboardManager

        val clip =
            ClipData.newPlainText(
                "Developer email",
                DEVELOPER_EMAIL
            )

        clipboard.setPrimaryClip(
            clip
        )

        Toast.makeText(
            this,
            "Email address copied",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun animateEntrance() {

        aboutRoot.alpha = 0f

        aboutRoot.translationY =
            dp(12).toFloat()

        aboutRoot.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(280)
            .start()


        heroCard.alpha = 0f

        heroCard.scaleX = 0.97f
        heroCard.scaleY = 0.97f

        heroCard.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(70)
            .setDuration(320)
            .start()
    }

    private fun pulse(
        view: View
    ) {

        view.animate()
            .scaleX(0.97f)
            .scaleY(0.97f)
            .setDuration(60)
            .withEndAction {

                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(90)
                    .start()
            }
            .start()
    }

    private fun dp(
        value: Int
    ): Int {

        return (
                value *
                        resources.displayMetrics.density
                ).toInt()
    }
}