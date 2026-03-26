package com.mvnh.feature.applications.data.query

import com.mvnh.feature.applications.domain.model.LoanApplicationFilter
import com.mvnh.feature.applications.domain.model.LoanApplicationStatus
import com.mvnh.feature.applications.domain.model.SortOrder
import com.mvnh.feature.loans.api.model.LoanType
import org.junit.Assert.assertTrue
import org.junit.Test

class ApplicationQueryBuilderTest {

    @Test
    fun `given empty filter, when built, then selects all ordered by default`() {
        val filter = LoanApplicationFilter()
        val query = ApplicationQueryBuilder.build(filter)
        val sql = query.sql

        assertTrue(sql.contains("SELECT * FROM loan_application_drafts"))
        assertTrue(sql.contains("ORDER BY lastModifiedAt DESC"))
        // No WHERE conditions other than 1=1
        assertTrue(!sql.contains("AND status"))
    }

    @Test
    fun `given status filter, when built, then includes status IN clause`() {
        val filter = LoanApplicationFilter(
            statuses = listOf(LoanApplicationStatus.DRAFT, LoanApplicationStatus.SUBMITTED)
        )
        val query = ApplicationQueryBuilder.build(filter)
        val sql = query.sql

        assertTrue(sql.contains("AND status IN (?,?)"))
    }

    @Test
    fun `given single loan type filter, when built, then includes loanType IN clause`() {
        val filter = LoanApplicationFilter(loanTypes = listOf(LoanType.MORTGAGE))
        val query = ApplicationQueryBuilder.build(filter)

        assertTrue(query.sql.contains("AND loanType IN (?)"))
    }

    @Test
    fun `given amount range, when built, then includes both CAST comparisons`() {
        val filter = LoanApplicationFilter(amountMin = 100_000, amountMax = 500_000)
        val query = ApplicationQueryBuilder.build(filter)
        val sql = query.sql

        assertTrue(sql.contains("CAST(REPLACE(amount, ' ', '') AS INTEGER) >= ?"))
        assertTrue(sql.contains("CAST(REPLACE(amount, ' ', '') AS INTEGER) <= ?"))
    }

    @Test
    fun `given term range, when built, then includes termInMonths comparisons`() {
        val filter = LoanApplicationFilter(termMin = 6, termMax = 36)
        val query = ApplicationQueryBuilder.build(filter)

        assertTrue(query.sql.contains("AND termInMonths >= ?"))
        assertTrue(query.sql.contains("AND termInMonths <= ?"))
    }

    @Test
    fun `given showImported false, when built, then excludes imported`() {
        val filter = LoanApplicationFilter(showImported = false)
        val query = ApplicationQueryBuilder.build(filter)

        assertTrue(query.sql.contains("AND isImported = 0"))
    }

    @Test
    fun `given showImported true, when built, then does not filter imported`() {
        val filter = LoanApplicationFilter(showImported = true)
        val query = ApplicationQueryBuilder.build(filter)

        assertTrue(!query.sql.contains("isImported"))
    }

    @Test
    fun `given custom sort order, when built, then uses specified order`() {
        val filter = LoanApplicationFilter(sortBy = SortOrder.AMOUNT_ASC)
        val query = ApplicationQueryBuilder.build(filter)

        assertTrue(query.sql.contains("ORDER BY amount ASC"))
    }

    @Test
    fun `given all filters combined, when built, then SQL contains all clauses`() {
        val filter = LoanApplicationFilter(
            statuses = listOf(LoanApplicationStatus.SUBMITTED),
            loanTypes = listOf(LoanType.CASH, LoanType.CAR),
            amountMin = 50_000,
            amountMax = 1_000_000,
            termMin = 12,
            termMax = 60,
            showImported = false,
            sortBy = SortOrder.CREATED_DESC
        )
        val query = ApplicationQueryBuilder.build(filter)
        val sql = query.sql

        assertTrue(sql.contains("AND status IN (?)"))
        assertTrue(sql.contains("AND loanType IN (?,?)"))
        assertTrue(sql.contains("CAST(REPLACE(amount"))
        assertTrue(sql.contains("AND termInMonths >="))
        assertTrue(sql.contains("AND termInMonths <="))
        assertTrue(sql.contains("AND isImported = 0"))
        assertTrue(sql.contains("ORDER BY createdAt DESC"))
    }
}
