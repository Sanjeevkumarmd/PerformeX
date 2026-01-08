package com.performex.app.data

import android.content.Context
import io.appwrite.Client
import io.appwrite.services.Account
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AppwriteClient {
    private const val APPWRITE_PROJECT_ID = "695026550028f56de664"
    private const val APPWRITE_PUBLIC_ENDPOINT = "https://nyc.cloud.appwrite.io/v1"
    
    private var client: Client? = null
    private var account: Account? = null
    
    fun initialize(context: Context) {
        if (client == null) {
            client = Client(context)
                .setEndpoint(APPWRITE_PUBLIC_ENDPOINT)
                .setProject(APPWRITE_PROJECT_ID)
            
            account = Account(client!!)
        }
    }
    
    fun getClient(): Client {
        return client ?: throw IllegalStateException("Appwrite client not initialized. Call initialize() first.")
    }
    
    fun getAccount(): Account {
        return account ?: throw IllegalStateException("Appwrite account not initialized. Call initialize() first.")
    }
    
    fun ping() {
        client?.let { clientInstance ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    clientInstance.ping()
                } catch (e: Exception) {
                    // Handle error silently or log it
                    e.printStackTrace()
                }
            }
        }
    }
}

