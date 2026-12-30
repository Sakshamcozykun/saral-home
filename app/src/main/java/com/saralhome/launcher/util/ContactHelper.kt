package com.saralhome.launcher.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Toast
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.saralhome.launcher.data.LauncherPrefs
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class PickedContact(
    val name: String,
    val phoneNumber: String,
    val photoPath: String
)

object ContactHelper {

    fun createContactPickerIntent(): Intent {
        return Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
    }

    fun hasCallPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasPhoneStatePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasOverlayPermission(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            AppHelper.openSystemSettings(context)
        }
    }

    /**
     * Places a direct call immediately using ACTION_CALL (never opens the dialer keypad).
     * Returns true if the call was started, false if CALL_PHONE permission is missing.
     */
    fun placeDirectCall(context: Context, rawNumber: String): Boolean {
        val cleaned = rawNumber.trim()
        if (cleaned.isEmpty()) {
            Toast.makeText(context, "No phone number saved.", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!hasCallPermission(context)) {
            return false
        }
        return try {
            LauncherPrefs(context).markCallStartedFromSaral()
            val uri = Uri.parse("tel:${Uri.encode(cleaned)}")
            val intent = Intent(Intent.ACTION_CALL, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: SecurityException) {
            LauncherPrefs(context).clearCallTracking()
            false
        } catch (_: Exception) {
            LauncherPrefs(context).clearCallTracking()
            Toast.makeText(context, "Unable to place call.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun readPickedContact(context: Context, contactUri: Uri): PickedContact? {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
        )
        return try {
            context.contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)

                val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty().trim() else ""
                val number = if (numIdx >= 0) cursor.getString(numIdx).orEmpty().trim() else ""
                val photoUriStr = if (photoIdx >= 0) cursor.getString(photoIdx) else null
                val savedPhoto = if (!photoUriStr.isNullOrBlank()) {
                    copyPhotoToPrivateStorage(context, Uri.parse(photoUriStr))
                } else {
                    ""
                }

                if (number.isBlank()) {
                    Toast.makeText(context, "That contact has no phone number.", Toast.LENGTH_SHORT).show()
                    null
                } else {
                    PickedContact(
                        name = if (name.isNotBlank()) name else number,
                        phoneNumber = number,
                        photoPath = savedPhoto
                    )
                }
            }
        } catch (_: Exception) {
            Toast.makeText(context, "Could not read contact.", Toast.LENGTH_SHORT).show()
            null
        }
    }

    fun loadSavedPhoto(path: String): ImageBitmap? {
        if (path.isBlank()) return null
        return try {
            val file = File(path)
            if (!file.exists()) return null
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun deleteSavedPhoto(path: String) {
        if (path.isBlank()) return
        try {
            File(path).delete()
        } catch (_: Exception) {
            // ignore
        }
    }

    private fun copyPhotoToPrivateStorage(context: Context, photoUri: Uri): String {
        return try {
            val dir = File(context.filesDir, "contacts")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "c_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(photoUri)?.use { input ->
                val raw = BitmapFactory.decodeStream(input) ?: return ""
                val scaled = Bitmap.createScaledBitmap(raw, 192, 192, true)
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                }
            }
            if (outFile.exists() && outFile.length() > 0L) outFile.absolutePath else ""
        } catch (_: Exception) {
            ""
        }
    }
}
