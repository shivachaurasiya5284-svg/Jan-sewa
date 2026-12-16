package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ShopProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shopDataStore: DataStore<Preferences> by preferencesDataStore(name = "jansewa_shop_prefs")

class ShopPreferencesRepository(private val context: Context) {

    private object Keys {
        val SHOP_NAME = stringPreferencesKey("shop_name")
        val OWNER_NAME = stringPreferencesKey("owner_name")
        val SHOP_PHONE = stringPreferencesKey("shop_phone")
        val SHOP_ADDRESS = stringPreferencesKey("shop_address")
        val CSC_ID = stringPreferencesKey("csc_id")
        val LANGUAGE = stringPreferencesKey("app_language")
    }

    val shopProfileFlow: Flow<ShopProfile> = context.shopDataStore.data.map { prefs ->
        ShopProfile(
            shopName = prefs[Keys.SHOP_NAME]?.takeIf { it.isNotBlank() } ?: "Super Computer",
            ownerName = prefs[Keys.OWNER_NAME] ?: "",
            phone = prefs[Keys.SHOP_PHONE] ?: "",
            address = prefs[Keys.SHOP_ADDRESS] ?: "",
            cscId = prefs[Keys.CSC_ID] ?: "",
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        )
    }

    suspend fun updateShopProfile(profile: ShopProfile) {
        context.shopDataStore.edit { prefs ->
            prefs[Keys.SHOP_NAME] = profile.shopName.trim().ifEmpty { "Jan Sewa Kendra" }
            prefs[Keys.OWNER_NAME] = profile.ownerName.trim()
            prefs[Keys.SHOP_PHONE] = profile.phone.trim()
            prefs[Keys.SHOP_ADDRESS] = profile.address.trim()
            prefs[Keys.CSC_ID] = profile.cscId.trim()
            prefs[Keys.LANGUAGE] = profile.language.code
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.shopDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }
}
