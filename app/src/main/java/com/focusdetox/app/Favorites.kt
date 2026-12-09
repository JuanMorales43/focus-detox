package com.focusdetox.app

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract.Contacts

data class Fav(val id: Long, val name: String)

/**
 * Las personas que pueden llamarte o escribirte en modo trabajo son tus contactos "favoritos"
 * (la estrella en la app Contactos). Aqui se leen y se marcan.
 */
object Favorites {
    fun hasPermission(c: Context) =
        c.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED &&
            c.checkSelfPermission(Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED

    fun list(c: Context): List<Fav> {
        if (!hasPermission(c)) return emptyList()
        val out = mutableListOf<Fav>()
        try {
            c.contentResolver.query(
                Contacts.CONTENT_URI,
                arrayOf(Contacts._ID, Contacts.DISPLAY_NAME_PRIMARY),
                "${Contacts.STARRED}=1",
                null,
                "${Contacts.DISPLAY_NAME_PRIMARY} ASC",
            )?.use { cur ->
                while (cur.moveToNext()) {
                    out += Fav(cur.getLong(0), cur.getString(1) ?: "(sin nombre)")
                }
            }
        } catch (_: Exception) {
        }
        return out
    }

    fun idFromUri(c: Context, uri: Uri): Long? = try {
        c.contentResolver.query(uri, arrayOf(Contacts._ID), null, null, null)?.use { cur ->
            if (cur.moveToFirst()) cur.getLong(0) else null
        }
    } catch (_: Exception) {
        null
    }

    fun setStarred(c: Context, id: Long, starred: Boolean) {
        try {
            val v = ContentValues().apply { put(Contacts.STARRED, if (starred) 1 else 0) }
            c.contentResolver.update(Contacts.CONTENT_URI, v, "${Contacts._ID}=?", arrayOf(id.toString()))
        } catch (_: Exception) {
        }
    }
}
