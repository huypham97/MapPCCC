package com.example.mappccc.data.network.common

import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

/**
 * A Retrofit `CallAdapter` that adapts a `Call<R>` to `Call<Result<R>>`.
 * This allows Retrofit service methods to return `Call<Result<T>>`,
 * making it easier to handle success and error states in a structured way.
 *
 * @param R The success type of the network response.
 * @property successType The actual type of the success data.
 */
class ResultCallAdapter<R>(private val successType: Type) : CallAdapter<R, Call<Result<R>>> {

    /**
     * Returns the type of the success data.
     */
    override fun responseType(): Type = successType

    /**
     * Adapts the given Retrofit `Call` to a `ResultCall`.
     * @param call The original Retrofit `Call`.
     * @return A `ResultCall` that wraps the original call.
     */
    override fun adapt(call: Call<R>): Call<Result<R>> {
        return ResultCall(call)
    }
}

class ResultCall<R>(private val delegate: Call<R>) : Call<Result<R>> {

    override fun enqueue(callback: Callback<Result<R>>) {
        delegate.enqueue(object : Callback<R> {
            override fun onResponse(call: Call<R>, response: Response<R>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        callback.onResponse(
                            this@ResultCall,
                            Response.success(Result.success(body))
                        )
                    } else {
                        // Handle cases where the response is successful (2xx) but the body is null (e.g., HTTP 204 No Content).
                        // Whether this is considered a success or an error depends on the specific API contract.
                        // Here, we treat it as an error because a body is generally expected.
                        val e =
                            NetworkResponseError.UnknownError(NullPointerException("Response body is null for successful response code ${response.code()}"))
                        callback.onFailure(this@ResultCall, e)
                    }
                } else {
                    val errorBodyString = response.errorBody()?.string() // Đọc một lần
                    val httpError = NetworkResponseError.HttpError(
                        code = response.code(),
                        message = response.message(),
                        errorBody = errorBodyString
                    )
                    callback.onFailure(this@ResultCall, httpError)
                }
            }

            override fun onFailure(call: Call<R>, t: Throwable) {
                val networkError = when (t) {
                    is IOException -> NetworkResponseError.NetworkError(t)
                    else -> NetworkResponseError.UnknownError(t)
                }
                callback.onFailure(this@ResultCall, networkError)
            }
        })
    }

    /**
     * Returns true if this call has been executed.
     * It is an error to execute a call more than once.
     */
    override fun isExecuted(): Boolean = delegate.isExecuted

    /**
     * Creates a new, identical call to this one which can be enqueued or executed even if this call
     * has already been.
     */
    override fun clone(): Call<Result<R>> = ResultCall(delegate.clone())

    /**
     * Returns true if this call has been canceled.
     */
    override fun isCanceled(): Boolean = delegate.isCanceled

    /**
     * Cancels the request, if possible. Requests that are already complete cannot be canceled.
     */
    override fun cancel() = delegate.cancel()

    /**
     * Synchronously send the request and return its response.
     *
     * @throws IOException if a problem occurred talking to the server.
     * @throws RuntimeException (and subclasses) if an unexpected error occurs creating the request or
     * decoding the response.
     * @throws UnsupportedOperationException as this implementation focuses on `enqueue` for suspend functions.
     */
    override fun execute(): Response<Result<R>> {
        // Be cautious when implementing execute() if you need to support blocking calls.
        // This example focuses on enqueue for suspend functions.
        throw UnsupportedOperationException("ResultCall doesn't support execute(). Use enqueue().")
    }

    /**
     * Returns the original {@link okhttp3.Request} which initiated this call.
     */
    override fun request(): okhttp3.Request = delegate.request()

    /**
     * Returns a timeout that spans the entire call: resolving DNS, connecting, writing the request
     * body, server processing, and reading the response body. If the call requires redirects or
     * retries all must complete within one timeout period.
     */
    override fun timeout() = delegate.timeout()
}

class ResultCallAdapterFactory : CallAdapter.Factory() {
    override fun get(
        returnType: Type,
        annotations: Array<Annotation>,
        retrofit: Retrofit
    ): CallAdapter<*, *>? {
        // Check if the return type is Call<Result<T>>
        if (getRawType(returnType) != Call::class.java) {
            return null
        }
        // Ensure the return type is parameterized, e.g., Call<Result<Foo>>
        check(returnType is ParameterizedType) {
            "Return type must be parameterized as Call<Result<Foo>> or Call<Result<out Foo>>"
        }

        // Get the inner type of Call, which should be Result<T>
        val callInnerType = getParameterUpperBound(0, returnType)
        if (getRawType(callInnerType) != Result::class.java) {
            return null
        }

        // Ensure Result<T> is parameterized
        check(callInnerType is ParameterizedType) {
            "Result type must be parameterized as Result<Foo> or Result<out Foo>"
        }
        // Get the success type T from Result<T>
        val successType = getParameterUpperBound(0, callInnerType)
        // Use <Any> because the actual type will be determined by successType
        return ResultCallAdapter<Any>(successType)
    }
}