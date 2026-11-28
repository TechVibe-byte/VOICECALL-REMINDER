package com.pocketdev.voicecall_reminder.util

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import android.widget.Toast
import java.net.URLEncoder

object ContactActionHelper {

    private const val TAG = "ContactActionHelper"

    /**
     * Builds an Intent to pick a contact directly from the system Contacts app,
     * specifically focusing on phone contacts so DISPLAY_NAME and NUMBER are returned.
     */
    fun createContactPickerIntent(): Intent {
        return Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
    }

    /**
     * Extracts Contact Name and Phone Number from the URI returned by the Contacts picker.
     */
    fun extractContactFromUri(context: Context, contactUri: Uri): Pair<String, String>? {
        return try {
            val cursor: Cursor? = context.contentResolver.query(
                contactUri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val phoneIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                    val name = if (nameIndex >= 0) it.getString(nameIndex) ?: "" else ""
                    val phone = if (phoneIndex >= 0) it.getString(phoneIndex) ?: "" else ""

                    if (name.isNotBlank() || phone.isNotBlank()) {
                        Pair(name.trim(), phone.trim())
                    } else null
                } else null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error extracting contact details from URI $contactUri", e)
            null
        }
    }

    /**
     * Initiates a phone call / launches Phone dialer with the phone number pre-filled.
     * Uses ACTION_DIAL so it is 100% safe, requires no dangerous runtime permission,
     * and works seamlessly across all Android versions.
     */
    fun callContact(context: Context, phoneNumber: String?) {
        if (phoneNumber.isNullOrBlank()) {
            Toast.makeText(context, "No phone number available to call", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val cleanNumber = phoneNumber.replace(Regex("[^0-9+*#]"), "")
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$cleanNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(dialIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch dialer for number: $phoneNumber", e)
            Toast.makeText(context, "Unable to open phone dialer", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Opens WhatsApp chat with the specified contact.
     * Strips formatting to international digits-only format required by WhatsApp API.
     * Supports opening in WhatsApp app, WhatsApp Business, or browser fallback (wa.me).
     */
    fun openWhatsApp(
        context: Context,
        phoneNumber: String?,
        prefilledMessage: String? = null
    ) {
        if (phoneNumber.isNullOrBlank()) {
            Toast.makeText(context, "No phone number available for WhatsApp", Toast.LENGTH_SHORT).show()
            return
        }

        // WhatsApp requires digits only (country code + number, no + sign, no spaces, no dashes)
        val cleanDigits = phoneNumber.replace(Regex("[^0-9]"), "")
        if (cleanDigits.isBlank()) {
            Toast.makeText(context, "Invalid phone number format for WhatsApp", Toast.LENGTH_SHORT).show()
            return
        }

        val encodedMessage = if (!prefilledMessage.isNullOrBlank()) {
            try {
                "&text=" + URLEncoder.encode(prefilledMessage, "UTF-8")
            } catch (_: Exception) {
                ""
            }
        } else ""

        val urlString = "https://api.whatsapp.com/send?phone=$cleanDigits$encodedMessage"
        val waMeUrl = "https://wa.me/$cleanDigits" + if (!prefilledMessage.isNullOrBlank()) {
            "?text=" + URLEncoder.encode(prefilledMessage, "UTF-8")
        } else ""

        // Try standard WhatsApp package first
        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(urlString)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            setPackage("com.whatsapp")
        }

        try {
            context.startActivity(waIntent)
            return
        } catch (_: Exception) {
            // Standard WhatsApp not installed or not resolving
        }

        // Try WhatsApp Business package
        val waBizIntent = Intent(Intent.ACTION_VIEW, Uri.parse(urlString)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            setPackage("com.whatsapp.w4b")
        }

        try {
            context.startActivity(waBizIntent)
            return
        } catch (_: Exception) {
            // WhatsApp Business not installed
        }

        // Fallback to browser or system handler (wa.me)
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waMeUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(browserIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open WhatsApp or browser link for $cleanDigits", e)
            Toast.makeText(context, "Could not open WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }
}
