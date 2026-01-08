package com.performex.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.performex.app.data.PayrollEntry

class LocalPayrollRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ai_payroll_data", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val key = "local_payroll_v2"

    fun savePayrollEntry(entry: PayrollEntry) {
        val currentEntries = getPayrollEntries().toMutableList()
        // Check if entry already exists (by ID), update if so
        val index = currentEntries.indexOfFirst { it.id == entry.id }
        if (index != -1) {
            currentEntries[index] = entry
        } else {
            currentEntries.add(entry)
        }
        saveList(currentEntries)
    }

    fun getPayrollEntries(): List<PayrollEntry> {
        val json = prefs.getString(key, null) ?: return emptyList()
        val type = object : TypeToken<List<PayrollEntry>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getPayrollEntriesForUser(userId: String): List<PayrollEntry> {
        return getPayrollEntries().filter { it.userId == userId }
    }

    fun updatePayrollStatus(id: String, status: String) {
        val currentEntries = getPayrollEntries().toMutableList()
        val index = currentEntries.indexOfFirst { it.id == id }
        if (index != -1) {
            currentEntries[index] = currentEntries[index].copy(status = status)
            saveList(currentEntries)
        }
    }
    
    fun processAllPending() {
        val currentEntries = getPayrollEntries().toMutableList()
        val updatedEntries = currentEntries.map { 
            if (it.status == "Pending") it.copy(status = "Paid") else it 
        }
        saveList(updatedEntries)
    }

    private fun saveList(list: List<PayrollEntry>) {
        val json = gson.toJson(list)
        prefs.edit().putString(key, json).apply()
    }

    fun clearPayroll() {
        prefs.edit().remove(key).apply()
    }
    
    fun seedDemoData() {
        if (getPayrollEntries().isEmpty()) {
            val demoEntries = listOf(
                PayrollEntry("PAY-001", "John", "Software Engineer", "INR 1,31,200.00", "Pending", "December 2025", "user_alice"),
                PayrollEntry("PAY-002", "Bob Smith", "Product Manager", "INR 1,31,200.00", "Paid", "December 2025", "user_bob"),
                PayrollEntry("PAY-003", "Charlie Brown", "Designer", "INR 1,31,200.00", "Pending", "December 2025", "user_charlie"),
                PayrollEntry("PAY-004", "David Lee", "QA Engineer", "INR 1,31,200.00", "Pending", "December 2025", "user_david"),
                PayrollEntry("PAY-005", "Eve Wilson", "HR Associate", "INR 1,31,200.00", "Paid", "December 2025", "user_eve")
            )
            saveList(demoEntries)
        }
    }
}
