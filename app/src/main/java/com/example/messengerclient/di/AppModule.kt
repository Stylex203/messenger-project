package com.example.messengerclient.di

import com.example.messengerclient.data.local.TokenManager
import com.example.messengerclient.data.remote.api.AuthApi
import com.example.messengerclient.data.remote.api.ChatApi
import com.example.messengerclient.data.remote.api.UserApi
import com.example.messengerclient.data.remote.interceptor.AuthInterceptor
import com.example.messengerclient.data.repository.AuthRepositoryImpl
import com.example.messengerclient.data.repository.ChatRepositoryImpl
import com.example.messengerclient.data.repository.UserRepositoryImpl
import com.example.messengerclient.domain.repository.AuthRepository
import com.example.messengerclient.domain.repository.ChatRepository
import com.example.messengerclient.domain.repository.UserRepository
import com.example.messengerclient.domain.usecase.CreateChatUseCase
import com.example.messengerclient.domain.usecase.GetChatsUseCase
import com.example.messengerclient.domain.usecase.GetMessagesUseCase
import com.example.messengerclient.domain.usecase.GetUsersUseCase
import com.example.messengerclient.domain.usecase.LoginUseCase
import com.example.messengerclient.domain.usecase.RegisterUseCase
import com.example.messengerclient.domain.usecase.SendMessageUseCase
import com.example.messengerclient.presentation.auth.LoginViewModel
import com.example.messengerclient.presentation.auth.RegisterViewModel
import com.example.messengerclient.presentation.chat.ChatListViewModel
import com.example.messengerclient.presentation.chat.ChatViewModel
import com.example.messengerclient.presentation.users.UsersViewModel
import com.example.messengerclient.utils.Constants
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {

    single { TokenManager(androidContext()) }
    single { AuthInterceptor(get()) }

    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .addInterceptor(get<AuthInterceptor>())
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<AuthApi> { get<Retrofit>().create(AuthApi::class.java) }
    single<UserApi> { get<Retrofit>().create(UserApi::class.java) }
    single<ChatApi> { get<Retrofit>().create(ChatApi::class.java) }

    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
    single<ChatRepository> { ChatRepositoryImpl(get()) }

    single { LoginUseCase(get()) }
    single { RegisterUseCase(get()) }
    single { GetChatsUseCase(get()) }
    single { GetUsersUseCase(get()) }
    single { GetMessagesUseCase(get()) }
    single { SendMessageUseCase(get()) }
    single { CreateChatUseCase(get()) }

    viewModel { LoginViewModel(get()) }
    viewModel { RegisterViewModel(get()) }
    viewModel { ChatListViewModel(get()) }
    viewModel { ChatViewModel(get(), get()) }
    viewModel { UsersViewModel(get(), get(), get()) }
}
