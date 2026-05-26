package com.mgrigorakis.quizcreator.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.mgrigorakis.quizcreator.database.entity.QuestionEntity;

import java.util.List;

@Dao
public interface QuestionDao {
    @Insert
    void insertQuestion(QuestionEntity question);

    @Query("SELECT * FROM questions WHERE quiz_id = :quizId")
    List<QuestionEntity> getQuestionByQuizId(long quizId);

    @Delete
    void deleteQuestion(QuestionEntity question);
}
