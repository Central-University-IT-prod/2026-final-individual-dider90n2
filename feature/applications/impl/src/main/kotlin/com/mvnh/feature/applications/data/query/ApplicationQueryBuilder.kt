package com.mvnh.feature.applications.data.query

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.mvnh.feature.applications.domain.model.LoanApplicationFilter

/**
 * Builds a dynamic [SupportSQLiteQuery] from a [LoanApplicationFilter].
 * Uses parameterised arguments (?) to prevent SQL injection.
 */
internal object ApplicationQueryBuilder {

    fun build(filter: LoanApplicationFilter): SupportSQLiteQuery {
        val sql = StringBuilder("SELECT * FROM loan_application_drafts WHERE 1=1")
        val args = mutableListOf<Any>()

        filter.statuses?.takeIf { it.isNotEmpty() }?.let { statuses ->
            val placeholders = statuses.joinToString(",") { "?" }
            sql.append(" AND status IN ($placeholders)")
            statuses.forEach { args.add(it.name) }
        }

        filter.loanTypes?.takeIf { it.isNotEmpty() }?.let { types ->
            val placeholders = types.joinToString(",") { "?" }
            sql.append(" AND loanType IN ($placeholders)")
            types.forEach { args.add(it.name) }
        }

        filter.amountMin?.let {
            sql.append(" AND CAST(REPLACE(amount, ' ', '') AS INTEGER) >= ?")
            args.add(it)
        }
        filter.amountMax?.let {
            sql.append(" AND CAST(REPLACE(amount, ' ', '') AS INTEGER) <= ?")
            args.add(it)
        }

        filter.termMin?.let {
            sql.append(" AND termInMonths >= ?")
            args.add(it)
        }
        filter.termMax?.let {
            sql.append(" AND termInMonths <= ?")
            args.add(it)
        }

        if (!filter.showImported) {
            sql.append(" AND isImported = 0")
        }

        // Sorting is always appended to produce deterministic output
        sql.append(" ORDER BY ${filter.sortBy.columnName} ${filter.sortBy.direction}")

        return SimpleSQLiteQuery(sql.toString(), args.toTypedArray())
    }
}
