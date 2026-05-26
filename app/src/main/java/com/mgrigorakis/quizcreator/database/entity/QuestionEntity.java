package com.mgrigorakis.quizcreator.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions")
public class QuestionEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "quiz_id")
    public long quizId;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "answers")
    public String answersJson;

    @ColumnInfo(name = "correct_answer_index")
    public int correctAnswerIndex;
}
