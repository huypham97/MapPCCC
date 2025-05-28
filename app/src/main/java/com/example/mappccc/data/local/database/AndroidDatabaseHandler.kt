package com.example.mappccc.data.local.database

import com.squareup.sqldelight.Query
import com.squareup.sqldelight.db.SqlDriver
import com.squareup.sqldelight.runtime.coroutines.asFlow
import com.squareup.sqldelight.runtime.coroutines.mapToList
import com.squareup.sqldelight.runtime.coroutines.mapToOne
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

//class AndroidDatabaseHandler(
//    val db: Database,
//    private val driver: SqlDriver,
//    val queryDispatcher: CoroutineDispatcher = Dispatchers.IO,
//    val transactionDispatcher: CoroutineDispatcher = queryDispatcher,
//) : DatabaseHandler {
//
//    val suspendingTransactionId = ThreadLocal<Int>()
//
//    override suspend fun <T> await(inTransaction: Boolean, block: suspend Database.() -> T): T {
//        return dispatch(inTransaction, block)
//    }
//
//    override suspend fun <T : Any> awaitOne(
//        inTransaction: Boolean,
//        block: suspend Database.() -> Query<T>
//    ): T {
//        return dispatch(inTransaction) { block(db).executeAsOne() }
//    }
//
//    override suspend fun <T : Any> awaitOneOrNull(
//        inTransaction: Boolean,
//        block: suspend Database.() -> Query<T>
//    ): T? {
//        return dispatch(inTransaction) { block(db).executeAsOneOrNull() }
//    }
//
//    override suspend fun <T : Any> awaitList(
//        inTransaction: Boolean,
//        block: suspend Database.() -> Query<T>
//    ): List<T> {
//        return dispatch(inTransaction) { block(db).executeAsList() }
//    }
//
//    override fun <T : Any> subscribeToOne(block: Database.() -> Query<T>): Flow<T> {
//        return block(db).asFlow().mapToOne(queryDispatcher)
//    }
//
//    override fun <T : Any> subscribeToList(block: Database.() -> Query<T>): Flow<List<T>> {
//        return block(db).asFlow().mapToList(queryDispatcher)
//    }
//
//    private suspend fun <T> dispatch(inTransaction: Boolean, block: suspend Database.() -> T): T {
//        // Create a transaction if needed and run the calling block inside it.
//        if (inTransaction) {
//            return withTransaction { block(db) }
//        }
//
//        // If we're currently in the transaction thread, there's no need to dispatch our query.
//        if (driver.currentTransaction() != null) {
//            return block(db)
//        }
//
//        // Get the current database context and run the calling block.
//        val context = getCurrentDatabaseContext()
//        return withContext(context) { block(db) }
//    }
//}