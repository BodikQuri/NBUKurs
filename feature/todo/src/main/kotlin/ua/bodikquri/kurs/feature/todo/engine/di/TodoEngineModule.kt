package ua.bodikquri.kurs.feature.todo.engine.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import ua.bodikquri.kurs.feature.todo.engine.TodoEngine
import ua.bodikquri.kurs.feature.todo.engine.TodoFlutterEngine

@Module
@InstallIn(SingletonComponent::class)
internal object TodoEngineModule {

    /** Adapts the process-wide [TodoFlutterEngine] object to the injectable interface. */
    @Provides
    fun provideTodoEngine(@ApplicationContext context: Context): TodoEngine = object : TodoEngine {
        override suspend fun warmUp() = TodoFlutterEngine.warmUp(context)

        override fun flutterUiDisplayed(): Flow<Boolean> = TodoFlutterEngine.flutterUiDisplayed()
    }
}
