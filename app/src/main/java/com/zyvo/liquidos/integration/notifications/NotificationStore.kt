package com.zyvo.liquidos.integration.notifications

import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class LiquidNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val time: Long,
    val isClearable: Boolean,
    val category: String?
)

object NotificationStore {
    private val _items = MutableStateFlow<List<LiquidNotification>>(emptyList())
    val items: StateFlow<List<LiquidNotification>> = _items

    fun refresh(active: Array<StatusBarNotification>?) {
        val mapped = (active ?: emptyArray())
            .filter { !it.packageName.isNullOrBlank() }
            .sortedByDescending { it.postTime }
            .map { sbn ->
                val extras = sbn.notification.extras
                val title = extras?.getCharSequence("android.title")?.toString()?.takeIf { it.isNotBlank() }
                    ?: sbn.packageName.substringAfterLast('.')
                val text = (extras?.getCharSequence("android.text")
                    ?: extras?.getCharSequence("android.bigText")
                    ?: extras?.getCharSequence("android.subText"))?.toString() ?: ""
                LiquidNotification(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = title,
                    text = text,
                    time = sbn.postTime,
                    isClearable = sbn.isClearable,
                    category = sbn.notification.category
                )
            }
        _items.value = mapped
    }

    fun remove(key: String) {
        _items.update { list -> list.filterNot { it.key == key } }
    }

    fun clear() { _items.value = emptyList() }
}
