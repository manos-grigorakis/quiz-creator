package com.mgrigorakis.quizcreator.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.mgrigorakis.quizcreator.database.dao.QuestionDao;
import com.mgrigorakis.quizcreator.database.dao.QuizDao;
import com.mgrigorakis.quizcreator.database.entity.QuestionEntity;
import com.mgrigorakis.quizcreator.database.entity.QuizEntity;

@Database(entities = {QuizEntity.class, QuestionEntity.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    public abstract QuizDao quizDao();
    public abstract QuestionDao questionDao();
    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "quizcreator_db"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
