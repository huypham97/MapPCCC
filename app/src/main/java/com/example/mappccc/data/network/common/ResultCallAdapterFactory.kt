package com.example.mappccc.data.network.common

import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

class ResultCallAdapter<R>(private val successType: Type) : CallAdapter<R, Call<Result<R>>> {

    override fun responseType(): Type = successType

    override fun adapt(call: Call<R>): Call<Result<R>> {
        return ResultCall(call)
    }
}

// Lớp Call tùy chỉnh để bọc lời gọi gốc và xử lý kết quả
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
                        // Trường hợp 200 OK nhưng body là null (ví dụ HTTP 204)
                        // Quyết định xem đây là success hay error tùy theo yêu cầu
                        // Ở đây, ta coi là lỗi vì mong đợi có body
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

    // Các phương thức khác của Call được ủy quyền cho delegate
    override fun isExecuted(): Boolean = delegate.isExecuted
    override fun clone(): Call<Result<R>> = ResultCall(delegate.clone())
    override fun isCanceled(): Boolean = delegate.isCanceled
    override fun cancel() = delegate.cancel()
    override fun execute(): Response<Result<R>> {
        // Nên cẩn thận khi triển khai execute() nếu bạn muốn hỗ trợ cả blocking calls
        // Ví dụ này tập trung vào enqueue cho suspend functions
        throw UnsupportedOperationException("ResultCall doesn't support execute(). Use enqueue().")
    }

    override fun request(): okhttp3.Request = delegate.request()
    override fun timeout() = delegate.timeout()
}


// Factory cho ResultCallAdapter
class ResultCallAdapterFactory : CallAdapter.Factory() {
    override fun get(
        returnType: Type,
        annotations: Array<Annotation>,
        retrofit: Retrofit
    ): CallAdapter<*, *>? {
        // Kiểm tra xem kiểu trả về có phải là Call<Result<T>> không
        if (getRawType(returnType) != Call::class.java) {
            return null
        }
        check(returnType is ParameterizedType) {
            "Return type must be parameterized as Call<Result<Foo>> or Call<Result<out Foo>>"
        }

        val callInnerType = getParameterUpperBound(0, returnType)
        if (getRawType(callInnerType) != Result::class.java) {
            return null
        }

        check(callInnerType is ParameterizedType) {
            "Result type must be parameterized as Result<Foo> or Result<out Foo>"
        }
        val successType = getParameterUpperBound(0, callInnerType)
        return ResultCallAdapter<Any>(successType) // <Any> vì kiểu thực tế sẽ được xác định bởi successType
    }
}