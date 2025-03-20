package com.devapp.xgame.di

import com.devapp.xgame.BuildConfig
import com.devapp.xgame.common.Constants
import com.devapp.xgame.network.service.AppService
import com.devapp.xgame.network.service.VoiceChangerService
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.Collections
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RetrofitServiceModule {

    private fun getHttpClient(): OkHttpClient {
        return OkHttpClient.Builder().also { client ->
            client.retryOnConnectionFailure(true)
            if (BuildConfig.DEBUG) {
                val loggingInterceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
                client.addInterceptor(loggingInterceptor)
            }
            client.connectTimeout(120, TimeUnit.SECONDS)
            client.readTimeout(120, TimeUnit.SECONDS)
            client.protocols(Collections.singletonList(Protocol.HTTP_1_1))
        }.build()
    }

    private fun getHttpClientVoiceChanger(): OkHttpClient {
        return OkHttpClient.Builder().also { client ->
            client.retryOnConnectionFailure(true)
            client.addInterceptor {
                val newRequest = it.request().newBuilder().apply {
                    addHeader(
                        "User-Agent",
                        PreferenceHelper.getInstance().get(Constants.RetrofitHeader.USER_AGENT, "")
                    )
                    addHeader(
                        "Device-ID",
                        PreferenceHelper.getInstance().get(Constants.RetrofitHeader.DEVICE_ID, "")
                    )
                    addHeader(
                        "Device-Session-ID",
                        PreferenceHelper.getInstance()
                            .get(Constants.RetrofitHeader.DEVICE_SESSION_ID, "")
                    )
                    addHeader(
                        "X-App-Version",
                        PreferenceHelper.getInstance().get(Constants.RetrofitHeader.APP_VERSION, "")
                    )
                    addHeader(
                        "X-Lang",
                        PreferenceHelper.getInstance().get(Constants.RetrofitHeader.X_LANG, "")
                    )
                    addHeader("Tenant-ID", "X_GAME")
                }.build()
                it.proceed(newRequest)
            }
            if (BuildConfig.DEBUG) {
                val loggingInterceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
                client.addInterceptor(loggingInterceptor)
            }
            client.connectTimeout(120, TimeUnit.SECONDS)
            client.readTimeout(120, TimeUnit.SECONDS)
            client.protocols(Collections.singletonList(Protocol.HTTP_1_1))
        }.build()
    }

    @Provides
    @Singleton
    @Named(Constants.Inject.API)
    fun provideAppRetrofit(
        gson: Gson,
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(getHttpClient())
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideAppService(@Named(Constants.Inject.API) retrofit: Retrofit): AppService =
        retrofit.create(AppService::class.java)

    @Provides
    @Singleton
    @Named(Constants.Inject.VOICE_CHANGER)
    fun provideVoiceChangerRetrofit(
        gson: Gson,
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.Inject.VOICE_CHANGER_URL)
            .client(getHttpClientVoiceChanger())
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideVoiceChangerService(@Named(Constants.Inject.VOICE_CHANGER) retrofit: Retrofit): VoiceChangerService =
        retrofit.create(VoiceChangerService::class.java)

}


