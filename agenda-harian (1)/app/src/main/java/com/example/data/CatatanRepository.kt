package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

data class CatatanRequest(
  val judul: String,
  val isi: String,
)

data class CatatanFullRequest(
  val judul: String,
  val isi: String,
  val kategori: String,
  val tanggal: String,
  val prioritas: String,
  val selesai: Boolean,
)

data class CatatanStatusRequest(
  val selesai: Boolean,
)

data class AgendaSyncResult(
  val items: List<Catatan>,
  val usedFallbackBasicColumns: Boolean = false,
)

interface SupabaseAgendaApi {
  @GET("rest/v1/agenda")
  suspend fun ambilAgenda(
    @Query("select") select: String = "*",
    @Query("order") order: String = "created_at.desc",
  ): List<Catatan>

  @Headers("Prefer: return=representation")
  @POST("rest/v1/agenda")
  suspend fun tambahAgenda(
    @Body body: CatatanRequest,
  ): List<Catatan>

  @Headers("Prefer: return=representation")
  @POST("rest/v1/agenda")
  suspend fun tambahAgendaLengkap(
    @Body body: CatatanFullRequest,
  ): List<Catatan>

  @Headers("Prefer: return=representation")
  @PATCH("rest/v1/agenda")
  suspend fun perbaruiAgenda(
    @Query("id") idFilter: String,
    @Body body: CatatanRequest,
  ): List<Catatan>

  @Headers("Prefer: return=representation")
  @PATCH("rest/v1/agenda")
  suspend fun perbaruiAgendaLengkap(
    @Query("id") idFilter: String,
    @Body body: CatatanFullRequest,
  ): List<Catatan>

  @Headers("Prefer: return=representation")
  @PATCH("rest/v1/agenda")
  suspend fun ubahStatusAgenda(
    @Query("id") idFilter: String,
    @Body body: CatatanStatusRequest,
  ): List<Catatan>

  @DELETE("rest/v1/agenda")
  suspend fun hapusAgenda(
    @Query("id") idFilter: String,
  ): Response<Unit>
}

class CatatanRepository(
  private val supabaseUrl: String = BuildConfig.SUPABASE_URL,
  private val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY,
) {
  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val api: SupabaseAgendaApi by lazy {
    val normalizedBaseUrl = supabaseUrl.trim().trimEnd('/') + "/"
    val anonKey = supabaseAnonKey.trim()

    val isLegacyJwt = anonKey.startsWith("eyJ") && anonKey.count { it == '.' } == 2

    val authInterceptor = Interceptor { chain ->
      val requestBuilder =
        chain.request().newBuilder()
          .addHeader("apikey", anonKey)
          .addHeader("Accept", "application/json")
          .addHeader("Content-Type", "application/json")

      // Supabase sb_publishable_ keys must only be sent in the apikey header,
      // while legacy JWT anon keys can also be passed as Bearer token.
      if (isLegacyJwt) {
        requestBuilder.addHeader("Authorization", "Bearer $anonKey")
      }

      chain.proceed(requestBuilder.build())
    }

    val loggingInterceptor =
      HttpLoggingInterceptor().apply {
        redactHeader("apikey")
        redactHeader("Authorization")
        level =
          if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
          } else {
            HttpLoggingInterceptor.Level.NONE
          }
      }

    val okHttpClient =
      OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    Retrofit.Builder()
      .baseUrl(normalizedBaseUrl)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(SupabaseAgendaApi::class.java)
  }

  private fun pastikanKonfigurasiValid() {
    val url = supabaseUrl.trim()
    val key = supabaseAnonKey.trim()
    if (
      !url.startsWith("https://") ||
      url.contains("YOUR_PROJECT_ID", ignoreCase = true) ||
      key.isBlank() ||
      key.contains("YOUR_SUPABASE_ANON_KEY", ignoreCase = true)
    ) {
      throw IllegalStateException(
        "SUPABASE_URL atau SUPABASE_ANON_KEY belum diisi. Atur melalui panel Secrets di AI Studio.",
      )
    }
  }

  private fun isMissingColumnError(error: HttpException): Boolean {
    if (error.code() != 400) return false
    val raw = try {
      error.response()?.errorBody()?.string().orEmpty()
    } catch (_: Exception) {
      ""
    }
    return raw.contains("PGRST204") ||
      raw.contains("42703") ||
      raw.contains("Could not find", ignoreCase = true) ||
      raw.contains("column", ignoreCase = true)
  }

  private fun formatError(throwable: Throwable): IllegalStateException {
    val message =
      when (throwable) {
        is IllegalStateException -> throwable.message ?: "Konfigurasi Supabase belum valid."
        is HttpException ->
          when (throwable.code()) {
            401, 403 -> "Akses ditolak (${throwable.code()}). Periksa GRANT & policy RLS (SELECT/INSERT/UPDATE/DELETE) tabel agenda."
            404 -> "Tabel agenda tidak ditemukan (404). Pastikan tabel public.agenda sudah dibuat di Supabase."
            400 -> "Permintaan ditolak (400). Pastikan kolom tambahan sudah ditambahkan di Supabase."
            else -> "Gagal menghubungi Supabase (HTTP ${throwable.code()})."
          }
        is IOException -> "Koneksi ke server Supabase gagal. Periksa jaringan internet Anda."
        else -> throwable.localizedMessage ?: "Terjadi kesalahan saat memproses data."
      }
    return IllegalStateException(message, throwable)
  }

  suspend fun ambilSemuaCatatan(): List<Catatan> = withContext(Dispatchers.IO) {
    pastikanKonfigurasiValid()
    try {
      api.ambilAgenda()
    } catch (e: Exception) {
      throw formatError(e)
    }
  }

  suspend fun tambahCatatanLengkap(
    judul: String,
    isi: String,
    kategori: String,
    tanggal: String,
    prioritas: String,
    selesai: Boolean = false,
  ): AgendaSyncResult = withContext(Dispatchers.IO) {
    pastikanKonfigurasiValid()
    val fullBody =
      CatatanFullRequest(
        judul = judul.trim(),
        isi = isi.trim(),
        kategori = kategori.trim().ifBlank { "Umum" },
        tanggal = tanggal.trim(),
        prioritas = prioritas.trim().ifBlank { "Sedang" },
        selesai = selesai,
      )
    try {
      api.tambahAgendaLengkap(fullBody)
      AgendaSyncResult(items = api.ambilAgenda(), usedFallbackBasicColumns = false)
    } catch (e: HttpException) {
      if (isMissingColumnError(e)) {
        try {
          api.tambahAgenda(CatatanRequest(judul = fullBody.judul, isi = fullBody.isi))
          AgendaSyncResult(items = api.ambilAgenda(), usedFallbackBasicColumns = true)
        } catch (fallbackError: Exception) {
          throw formatError(fallbackError)
        }
      } else {
        throw formatError(e)
      }
    } catch (e: Exception) {
      throw formatError(e)
    }
  }

  suspend fun perbaruiCatatan(
    id: String,
    judul: String,
    isi: String,
    kategori: String,
    tanggal: String,
    prioritas: String,
    selesai: Boolean,
  ): AgendaSyncResult = withContext(Dispatchers.IO) {
    pastikanKonfigurasiValid()
    val fullBody =
      CatatanFullRequest(
        judul = judul.trim(),
        isi = isi.trim(),
        kategori = kategori.trim().ifBlank { "Umum" },
        tanggal = tanggal.trim(),
        prioritas = prioritas.trim().ifBlank { "Sedang" },
        selesai = selesai,
      )
    try {
      api.perbaruiAgendaLengkap(idFilter = "eq.$id", body = fullBody)
      AgendaSyncResult(items = api.ambilAgenda(), usedFallbackBasicColumns = false)
    } catch (e: HttpException) {
      if (isMissingColumnError(e)) {
        try {
          api.perbaruiAgenda(
            idFilter = "eq.$id",
            body = CatatanRequest(judul = fullBody.judul, isi = fullBody.isi),
          )
          AgendaSyncResult(items = api.ambilAgenda(), usedFallbackBasicColumns = true)
        } catch (fallbackError: Exception) {
          throw formatError(fallbackError)
        }
      } else {
        throw formatError(e)
      }
    } catch (e: Exception) {
      throw formatError(e)
    }
  }

  suspend fun ubahStatusSelesai(id: String, selesai: Boolean): List<Catatan> = withContext(Dispatchers.IO) {
    pastikanKonfigurasiValid()
    try {
      api.ubahStatusAgenda(idFilter = "eq.$id", body = CatatanStatusRequest(selesai = selesai))
      api.ambilAgenda()
    } catch (e: HttpException) {
      if (isMissingColumnError(e)) {
        throw IllegalStateException(
          "Kolom 'selesai' belum tersedia di Supabase. Jalankan SQL ALTER TABLE untuk mengaktifkan centang selesai.",
          e,
        )
      }
      throw formatError(e)
    } catch (e: Exception) {
      throw formatError(e)
    }
  }

  suspend fun hapusCatatan(id: String): List<Catatan> = withContext(Dispatchers.IO) {
    pastikanKonfigurasiValid()
    try {
      val response = api.hapusAgenda(idFilter = "eq.$id")
      if (!response.isSuccessful) {
        throw HttpException(response)
      }
      api.ambilAgenda()
    } catch (e: Exception) {
      throw formatError(e)
    }
  }
}
