package com.dsige.dominion.lectura.presentation.activities

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import com.dsige.dominion.lectura.helper.setupEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.databinding.ActivityPreviewCameraBinding
import com.dsige.dominion.lectura.helper.Util
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class PreviewCameraActivity : AppCompatActivity(), View.OnClickListener {
    private val binding by lazy {
        ActivityPreviewCameraBinding.inflate(layoutInflater)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.imgClose -> finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        setContentView(binding.root)
        val b = intent.extras
        if (b != null) {
            bindUI(b.getString("nameImg", ""))
        }
    }

    private fun bindUI(nameImg: String) {
        binding.imgClose.setOnClickListener(this)
        binding.textTile.text = nameImg
        Looper.myLooper()?.let {
            Handler(it).postDelayed({
                val f = File(Util.getFolder(this), nameImg)
                Picasso.get()
                    .load(f)
                    .into(binding.imageView, object : Callback {
                        override fun onError(e: Exception?) {}
                        override fun onSuccess() {
                            binding.progressBar.visibility = View.GONE
                        }
                    })
            }, 800)
        }
    }
}