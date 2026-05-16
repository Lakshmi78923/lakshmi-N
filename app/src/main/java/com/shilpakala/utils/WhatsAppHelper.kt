package com.shilpakala.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder

object WhatsAppHelper {

    // ── Configuration ─────────────────────────────────────────────────────────
    private const val WHATSAPP_NUMBER = "916362467440"   // ← Replace with real number
    private const val WHATSAPP_PKG    = "com.whatsapp"
    private const val WHATSAPP_BIZ    = "com.whatsapp.w4b"

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Opens a pre-filled WhatsApp chat for a single product enquiry.
     */
    fun enquire(context: Context, productId: String) {
        val rawMessage = "Hello, I am interested in product ID: $productId"
        sendMessage(context, rawMessage)
    }

    /**
     * Sends a formatted order message for a single "Buy Now" purchase.
     */
    fun buyNow(context: Context, message: String) {
        sendMessage(context, message)
    }

    /**
     * Sends a formatted cart order message containing all cart items.
     */
    fun sendCartOrder(context: Context, message: String) {
        sendMessage(context, message)
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    private fun sendMessage(context: Context, rawMessage: String) {
        val encodedMessage = Uri.encode(rawMessage)
        val waUrl = "https://wa.me/$WHATSAPP_NUMBER?text=$encodedMessage"

        when {
            isPackageInstalled(context, WHATSAPP_PKG)  -> launchWhatsApp(context, waUrl, WHATSAPP_PKG)
            isPackageInstalled(context, WHATSAPP_BIZ)  -> launchWhatsApp(context, waUrl, WHATSAPP_BIZ)
            else                                        -> showFallbackDialog(context, waUrl, rawMessage)
        }
    }

    /** Check if a package is installed using PackageManager (API 30+ safe). */
    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /** Launch WhatsApp with the wa.me deep link, scoped to [packageName]. */
    private fun launchWhatsApp(context: Context, waUrl: String, packageName: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply {
            setPackage(packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            showFallbackDialog(context, waUrl, extractMessageFromUrl(waUrl))
        }
    }

    /**
     * Shown when neither WhatsApp nor WhatsApp Business is installed.
     */
    private fun showFallbackDialog(context: Context, waUrl: String, rawMessage: String) {
        MaterialAlertDialogBuilder(context)
            .setTitle("WhatsApp Not Found")
            .setMessage(
                "WhatsApp doesn't appear to be installed on this device.\n\n" +
                "You can still reach us via the web or copy the order message."
            )
            .setPositiveButton("Open in Browser") { _, _ ->
                openInBrowser(context, waUrl)
            }
            .setNeutralButton("Copy Message") { _, _ ->
                copyToClipboard(context, rawMessage)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** Open the wa.me URL in the system browser. */
    private fun openInBrowser(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "No browser found. Please visit wa.me manually.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /** Copy [message] to the system clipboard and confirm with a Toast. */
    private fun copyToClipboard(context: Context, message: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("ShilpaKala Order", message)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Message copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    /** Decode the raw text from a wa.me URL. */
    private fun extractMessageFromUrl(url: String): String {
        return try {
            Uri.decode(url.substringAfter("text="))
        } catch (e: Exception) {
            "Hello, I have an enquiry about a ShilpaKala sculpture."
        }
    }
}
