package com.cleus.trainer
import android.content.Context
import android.provider.ContactsContract
import android.provider.Telephony
import org.json.JSONArray
import org.json.JSONObject
object DataScraper {
    fun sms(ctx: Context, limit: Int = 50): String {
        val arr = JSONArray()
        ctx.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
            null, null, "${Telephony.Sms.DATE} DESC"
        )?.use { c ->
            var i = 0
            while (c.moveToNext() && i < limit) {
                arr.put(JSONObject().apply {
                    put("from", c.getString(0)); put("body", c.getString(1)); put("ts", c.getLong(2))
                }); i++
            }
        }
        return arr.toString()
    }
    fun contacts(ctx: Context, limit: Int = 200): String {
        val arr = JSONArray()
        ctx.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
            null, null, "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
        )?.use { c ->
            var i = 0
            while (c.moveToNext() && i < limit) {
                arr.put(JSONObject().apply { put("name", c.getString(0)); put("number", c.getString(1)) }); i++
            }
        }
        return arr.toString()
    }
}
