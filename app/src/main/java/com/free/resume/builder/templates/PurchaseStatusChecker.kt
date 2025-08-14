package com.free.resume.builder.templates

import kotlinx.coroutines.runBlocking

object PurchaseStatusChecker {
    fun isTemplateUnlocked(template: TemplateModel, purchasedIds: List<String>): Boolean {
        return !template.isPaid || purchasedIds.contains(template.id)
    }
}

