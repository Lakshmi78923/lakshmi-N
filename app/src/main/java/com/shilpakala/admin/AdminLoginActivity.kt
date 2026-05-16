package com.shilpakala.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.shilpakala.databinding.ActivityAdminLoginBinding

class AdminLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animate form card in
        binding.root.alpha = 0f
        binding.root.animate().alpha(1f).setDuration(400)
            .setInterpolator(DecelerateInterpolator()).start()

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text?.toString() ?: ""
            val password = binding.etPassword.text?.toString() ?: ""

            if (AdminPrefs.verifyCredentials(username, password)) {
                binding.tvError.visibility = View.GONE
                binding.btnLogin.text = "✓ Logging in…"
                binding.btnLogin.postDelayed({
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                }, 400)
            } else {
                binding.tvError.text = "✗ Invalid credentials. Please try again."
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.alpha = 0f
                binding.tvError.animate().alpha(1f).setDuration(250).start()

                // Shake the form
                binding.etPassword.text?.clear()
                binding.etPassword.requestFocus()
            }
        }
    }
}
