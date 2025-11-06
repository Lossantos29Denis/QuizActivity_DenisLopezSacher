package com.example.quizactivity_denislopezsacher;

public class Question {

    private int mTextResId;
    private boolean mAnswerTrue;
    private int mImageResId; // nuevo: drawable resource id para la pregunta

    public Question(int textResId, boolean answerTrue, int imageResId) {
        mTextResId = textResId;
        mAnswerTrue = answerTrue;
        mImageResId = imageResId;
    }

    public int getTextResId() {
        return mTextResId;
    }

    public void setTextResId(int textResId) {
        mTextResId = textResId;
    }

    public boolean isAnswerTrue() {
        return mAnswerTrue;
    }

    public void setAnswerTrue(boolean answerTrue) {
        mAnswerTrue = answerTrue;
    }

    // getters/setters para la imagen
    public int getImageResId() {
        return mImageResId;
    }

    public void setImageResId(int imageResId) {
        mImageResId = imageResId;
    }
}
