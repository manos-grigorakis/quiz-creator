package com.mgrigorakis.quizcreator.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.mgrigorakis.quizcreator.database.entity.QuizEntity;

import java.util.List;

@Dao
public interface QuizDao {
    @Insert
    long insertQuiz(QuizEntity quiz);

    @Query("SELECT * FROM quizzes")
    List<QuizEntity> getAllQuizzes();

    @Query("SELECT * FROM quizzes WHERE id = :id")
    QuizEntity getQuizById(long id);

    @Delete
    void deleteQuiz(QuizEntity quiz);
}
